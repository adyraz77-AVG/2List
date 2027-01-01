package com.shoppinglist.app.data

import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Receives list updates and sync requests from the Wear OS companion app.
 */
class PhoneWearListenerService : WearableListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        val repository = LocalStorageRepository.getInstance(applicationContext)
        for (event in dataEvents) {
            if (event.type == DataEvent.TYPE_CHANGED &&
                event.dataItem.uri.path == WearSyncManager.PATH_STATE
            ) {
                val dataMap = DataMapItem.fromDataItem(event.dataItem).dataMap
                val sender = dataMap.getString(WearSyncManager.KEY_SENDER)
                val stateJson = dataMap.getString(WearSyncManager.KEY_STATE_JSON)
                if (sender == WearSyncManager.SENDER_WEAR && !stateJson.isNullOrBlank()) {
                    serviceScope.launch {
                        repository.applyRemoteJson(stateJson)
                    }
                }
            }
        }
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path == WearSyncManager.PATH_REQUEST_SYNC) {
            val repository = LocalStorageRepository.getInstance(applicationContext)
            serviceScope.launch {
                repository.pushCurrentToWear()
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
