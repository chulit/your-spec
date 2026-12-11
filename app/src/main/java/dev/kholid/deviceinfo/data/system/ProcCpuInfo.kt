package dev.kholid.deviceinfo.data.system

data class ProcCpuInfo(
    val coreCount: Int?,
    val hardware: String?,
    val architecture: String?,
    val bogomips: String?,
    val features: List<String>,
)

fun parseProcCpuInfo(text: String): ProcCpuInfo {
    val blocks = text.split(Regex("\n\\s*\n")).filter { it.isNotBlank() }
    val fields = blocks.map { block ->
        block.lineSequence()
            .mapNotNull { line ->
                val key = line.substringBefore(':', "").trim()
                val value = line.substringAfter(':', "").trim()
                if (key.isEmpty()) null else key to value
            }
            .toMap()
    }

    val processors = fields.mapNotNull { it["processor"]?.toIntOrNull() }
    val first = fields.firstOrNull { it.isNotEmpty() }
    val features = fields.asSequence()
        .mapNotNull { it["Features"] ?: it["flags"] }
        .firstOrNull()
        ?.split(Regex("\\s+"))
        ?.filter { it.isNotBlank() }
        .orEmpty()

    return ProcCpuInfo(
        coreCount = processors.size.takeIf { it > 0 }
            ?: fields.count { it.containsKey("processor") }.takeIf { it > 0 },
        hardware = fields.asSequence()
            .mapNotNull { it["Hardware"] ?: it["model name"] }
            .firstOrNull { it.isNotBlank() },
        architecture = first?.get("CPU architecture")?.takeIf { it.isNotBlank() },
        bogomips = fields.mapNotNull { it["BogoMIPS"] }.firstOrNull()?.takeIf { it.isNotBlank() },
        features = features,
    )
}
