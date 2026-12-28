package com.shoppinglist.app.data

import android.content.Context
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

/**
 * Strictly local JSON repository stored in app-private internal storage.
 * No network calls, no account sync, no cloud backup.
 */
class LocalStorageRepository(context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val storageFile = File(context.applicationContext.filesDir, "shopping_list_data.json")
    private val tempFile = File(context.applicationContext.filesDir, "shopping_list_data.json.tmp")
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
        persist(updated)
    }

    private suspend fun persist(snapshot: PersistedState) {
        withContext(Dispatchers.IO) {
            writeMutex.withLock {
                try {
                    val encoded = json.encodeToString(snapshot)
                    tempFile.writeText(encoded, Charsets.UTF_8)
                    if (!tempFile.renameTo(storageFile)) {
                        storageFile.writeText(encoded, Charsets.UTF_8)
                        tempFile.delete()
                    }
                } catch (_: Exception) {
                    // Best-effort local persistence; keep in-memory state responsive.
                }
            }
        }
    }
}
