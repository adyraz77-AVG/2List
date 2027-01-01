package com.shoppinglist.app.wear.data

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.shoppinglist.app.wear.complication.ListComplicationService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class WearRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val storageFile = File(appContext.filesDir, "wear_shopping_list_data.json")
    private val tempFile = File(appContext.filesDir, "wear_shopping_list_data.json.tmp")
    private val writeMutex = Mutex()

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<PersistedState> = _state.asStateFlow()

    private fun loadInitialState(): PersistedState {
        return try {
            if (!storageFile.exists()) {
                PersistedState()
            } else {
                val raw = storageFile.readText(Charsets.UTF_8)
                if (raw.isBlank()) PersistedState()
                else json.decodeFromString<PersistedState>(raw)
            }
        } catch (_: Exception) {
            PersistedState()
        }
    }

    suspend fun update(transform: (PersistedState) -> PersistedState) {
        val updated = transform(_state.value)
        _state.value = updated
        val encoded = persist(updated)
        if (encoded != null) {
            pushToPhone(encoded)
        }
    }

    suspend fun applyRemoteJson(rawJson: String) {
        val decoded = runCatching { json.decodeFromString<PersistedState>(rawJson) }.getOrNull()
            ?: return
        _state.value = decoded
        persist(decoded)
    }

    suspend fun pullOrRequestSync() {
        withContext(Dispatchers.IO) {
            // 1. Read any latest DataItem already cached in Wearable Data Layer.
            runCatching {
                val items = Tasks.await(
                    Wearable.getDataClient(appContext).getDataItems(Uri.parse("wear://*$PATH_STATE"))
                )
                try {
                    for (item in items) {
                        val dataMap = DataMapItem.fromDataItem(item).dataMap
                        val rawJson = dataMap.getString(KEY_STATE_JSON)
                        if (!rawJson.isNullOrBlank()) {
                            applyRemoteJson(rawJson)
                        }
                    }
                } finally {
                    items.release()
                }
            }

            // 2. Ask connected phone nodes to push their latest state.
            runCatching {
                val nodes = Tasks.await(Wearable.getNodeClient(appContext).connectedNodes)
                val messageClient = Wearable.getMessageClient(appContext)
                for (node in nodes) {
                    Tasks.await(messageClient.sendMessage(node.id, PATH_REQUEST_SYNC, ByteArray(0)))
                }
            }
        }
    }

    private suspend fun pushToPhone(stateJson: String) {
        withContext(Dispatchers.IO) {
            runCatching {
                val request = PutDataMapRequest.create(PATH_STATE).apply {
                    dataMap.putString(KEY_STATE_JSON, stateJson)
                    dataMap.putString(KEY_SENDER, SENDER_WEAR)
                    dataMap.putLong(KEY_UPDATED_AT, System.currentTimeMillis())
                }.asPutDataRequest().setUrgent()
                Wearable.getDataClient(appContext).putDataItem(request)
            }
        }
    }

    private suspend fun persist(snapshot: PersistedState): String? {
        return withContext(Dispatchers.IO) {
            writeMutex.withLock {
                try {
                    val encoded = json.encodeToString(snapshot)
                    tempFile.writeText(encoded, Charsets.UTF_8)
                    if (!tempFile.renameTo(storageFile)) {
                        storageFile.writeText(encoded, Charsets.UTF_8)
                        tempFile.delete()
                    }
                    runCatching {
                        ComplicationDataSourceUpdateRequester.create(
                            appContext,
                            ComponentName(appContext, ListComplicationService::class.java)
                        ).requestUpdateAll()
                    }
                    encoded
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    companion object {
        const val PATH_STATE = "/2list/state"
        const val PATH_REQUEST_SYNC = "/2list/request_sync"
        const val KEY_STATE_JSON = "state_json"
        const val KEY_SENDER = "sender"
        const val KEY_UPDATED_AT = "updated_at"
        const val SENDER_PHONE = "phone"
        const val SENDER_WEAR = "wear"

        @Volatile
        private var instance: WearRepository? = null

        fun getInstance(context: Context): WearRepository {
            return instance ?: synchronized(this) {
                instance ?: WearRepository(context).also { instance = it }
            }
        }
    }
}
