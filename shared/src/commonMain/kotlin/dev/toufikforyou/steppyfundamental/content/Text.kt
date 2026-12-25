package dev.toufikforyou.steppyfundamental.content

import kotlinx.serialization.Serializable

@Serializable
enum class Speech { ENGLISH, BANGLA }

data class Txt(val en: String, val bn: String) {
    fun of(speech: Speech): String = if (speech == Speech.BANGLA) bn else en
}

object Digits {
    fun of(text: String, speech: Speech): String =
        if (speech == Speech.BANGLA) text.map { if (it in '0'..'9') '০' + (it - '0') else it }.joinToString("") else text
}
