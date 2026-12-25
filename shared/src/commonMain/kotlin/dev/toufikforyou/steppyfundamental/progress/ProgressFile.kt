package dev.toufikforyou.steppyfundamental.progress

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal object ProgressFile {
    private val json = Json { ignoreUnknownKeys = true }

    fun write(progress: Progress): String = json.encodeToString(Progress.serializer(), progress)

    fun read(text: String?): Progress = try {
        text?.let { json.decodeFromString(Progress.serializer(), it) } ?: Progress()
    } catch (_: IllegalArgumentException) {
        Progress()
    }

    fun acceptedCodes(reply: String): Set<String>? = try {
        val root = json.parseToJsonElement(reply).jsonObject
        if (root.text("status") != "OK") null
        else root.getValue("result").jsonArray.map { it.jsonObject }
            .filter { it.text("verdict") == "OK" }
            .mapNotNull { it["problem"]?.jsonObject }
            .mapTo(mutableSetOf()) { "${it.text("contestId")}${it.text("index")}" }
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: NoSuchElementException) {
        null
    }

    private fun Map<String, JsonElement>.text(key: String): String = this[key]?.jsonPrimitive?.content.orEmpty()
}
