package dev.toufikforyou.steppyfundamental.store

interface Platform {
    fun today(): Int
    fun read(key: String): String?
    fun write(key: String, value: String)
    fun fetch(url: String, onResult: (String?) -> Unit)
}
