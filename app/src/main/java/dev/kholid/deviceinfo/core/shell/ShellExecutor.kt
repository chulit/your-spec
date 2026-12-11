package dev.kholid.deviceinfo.core.shell

data class ShellResult(
    val exitCode: Int,
    val output: String,
)

interface ShellExecutor {
    fun run(command: String): ShellResult
}

class ProcessShellExecutor : ShellExecutor {
    override fun run(command: String): ShellResult = runCatching {
        val process = ProcessBuilder("sh", "-c", command)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
        ShellResult(exitCode = process.waitFor(), output = output)
    }.getOrElse { error ->
        ShellResult(exitCode = -1, output = error.message.orEmpty())
    }
}
