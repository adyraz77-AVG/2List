package com.shoppinglist.app.wear.data

import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class WearDataListenerService : WearableListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        val repository = WearRepository.getInstance(applicationContext)
        for (event in dataEvents) {
            if (event.type == DataEvent.TYPE_CHANGED &&
                event.dataItem.uri.path == WearRepository.PATH_STATE
            ) {
                val dataMap = DataMapItem.fromDataItem(event.dataItem).dataMap
                val sender = dataMap.getString(WearRepository.KEY_SENDER)
                val stateJson = dataMap.getString(WearRepository.KEY_STATE_JSON)
                if (sender == WearRepository.SENDER_PHONE && !stateJson.isNullOrBlank()) {
                    serviceScope.launch {
                        repository.applyRemoteJson(stateJson)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
