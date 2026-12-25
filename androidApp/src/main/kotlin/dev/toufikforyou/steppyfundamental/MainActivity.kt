package dev.toufikforyou.steppyfundamental

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dev.toufikforyou.steppyfundamental.ui.AppModel
import dev.toufikforyou.steppyfundamental.ui.SteppyApp

class MainActivity : ComponentActivity() {
    private val model: AppModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SteppyApp(model.store) }
    }

    override fun onResume() {
        super.onResume()
        model.store.refresh()
    }
}
