package dev.kholid.deviceinfo.data

import java.util.concurrent.ConcurrentHashMap

class AndroidProps {
    private val cache = ConcurrentHashMap<String, String>()

    fun get(name: String): String? =
        cache.getOrPut(name) { readProperty(name).orEmpty() }.ifEmpty { null }

    private fun readProperty(name: String): String? = runCatching {
        val process = ProcessBuilder("getprop", name).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
        process.waitFor()
        output
    }.getOrNull()
}
