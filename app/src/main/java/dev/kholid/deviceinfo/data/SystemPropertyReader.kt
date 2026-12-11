package dev.kholid.deviceinfo.data

import dev.kholid.deviceinfo.core.shell.ProcessShellExecutor
import dev.kholid.deviceinfo.core.shell.ShellExecutor
import java.util.concurrent.ConcurrentHashMap

class SystemPropertyReader(
    private val shell: ShellExecutor = ProcessShellExecutor(),
) {
    private val cache = ConcurrentHashMap<String, String>()

    fun get(name: String): String? = cache
        .getOrPut(name) { shell.run("getprop $name").output }
        .ifEmpty { null }
}
