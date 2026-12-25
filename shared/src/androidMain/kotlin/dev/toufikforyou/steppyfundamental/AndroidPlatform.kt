package dev.toufikforyou.steppyfundamental

import android.content.Context
import android.os.Handler
import android.os.Looper
import dev.toufikforyou.steppyfundamental.store.Platform
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import kotlin.concurrent.thread

class AndroidPlatform(context: Context) : Platform {
    private val storage = context.applicationContext.getSharedPreferences("steppy", Context.MODE_PRIVATE)
    private val main = Handler(Looper.getMainLooper())

    override fun today(): Int = LocalDate.now().toEpochDay().toInt()

    override fun read(key: String): String? = storage.getString(key, null)

    override fun write(key: String, value: String) = storage.edit().putString(key, value).apply()

    override fun fetch(url: String, onResult: (String?) -> Unit) {
        thread(name = "steppy-fetch") {
            val reply = request(url)
            main.post { onResult(reply) }
        }
    }

    private fun request(url: String): String? = try {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT
        connection.readTimeout = TIMEOUT
        try {
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    } catch (_: IOException) {
        null
    }

    private companion object {
        const val TIMEOUT = 15_000
    }
}
