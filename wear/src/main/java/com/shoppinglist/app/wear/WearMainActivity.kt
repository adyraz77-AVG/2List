package com.shoppinglist.app.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.shoppinglist.app.wear.ui.WearApp
import com.shoppinglist.app.wear.ui.WearViewModel

class WearMainActivity : ComponentActivity() {

    private val viewModel: WearViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WearApp(viewModel = viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.requestSync()
    }
}
