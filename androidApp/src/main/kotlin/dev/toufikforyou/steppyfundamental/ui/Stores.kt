package dev.toufikforyou.steppyfundamental.ui

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.toufikforyou.steppyfundamental.AndroidPlatform
import dev.toufikforyou.steppyfundamental.store.AppStore
import dev.toufikforyou.steppyfundamental.store.Store

class AppModel(application: Application) : AndroidViewModel(application) {
    val store = AppStore(AndroidPlatform(application))
}

class Keeper<T : Any>(val value: T) : ViewModel()

@Composable
fun <T : Any> keep(name: String, create: () -> T): T = viewModel(key = name) { Keeper(create()) }.value

@Composable
fun <S : Any> Store<S>.observe(): S {
    var current by remember(this) { mutableStateOf(state) }
    DisposableEffect(this) {
        val subscription = watch { current = it }
        onDispose(subscription::cancel)
    }
    return current
}
