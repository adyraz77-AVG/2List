package com.shoppinglist.app.data

import android.content.Context
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Pushes the current serialized [PersistedState] JSON to paired Wear OS watches
 * via the Wearable Data Layer API (works over local Bluetooth without internet).
 */
class WearSyncManager(context: Context) {

    private val appContext = context.applicationContext

    suspend fun pushState(stateJson: String) {
        withContext(Dispatchers.IO) {
            runCatching {
                val request = PutDataMapRequest.create(PATH_STATE).apply {
                    dataMap.putString(KEY_STATE_JSON, stateJson)
                    dataMap.putString(KEY_SENDER, SENDER_PHONE)
                    dataMap.putLong(KEY_UPDATED_AT, System.currentTimeMillis())
                }.asPutDataRequest().setUrgent()
                Wearable.getDataClient(appContext).putDataItem(request)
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
    }
}
