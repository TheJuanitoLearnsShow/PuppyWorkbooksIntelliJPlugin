package rider.powerfx

import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

object PowerFxCatalog {
    private val FUNCTIONS: MutableList<PowerFxFunction?> = loadFunctions()

    @JvmStatic
    fun all(): MutableList<PowerFxFunction?> {
        return FUNCTIONS
    }

    @JvmStatic
    fun find(name: String?): PowerFxFunction? {
        if (name == null) {
            return null
        }
        val normalized = name.lowercase()
        return FUNCTIONS.stream()
            .filter { function: PowerFxFunction? -> function!!.name.lowercase() == normalized }
            .findFirst()
            .orElse(null)
    }

    private fun loadFunctions(): MutableList<PowerFxFunction?> {
        val resource = PowerFxCatalog::class.java.getResourceAsStream("/powerfx/functions.tsv")
        checkNotNull(resource) { "Power Fx function catalog is missing" }

        try {
            BufferedReader(InputStreamReader(resource, StandardCharsets.UTF_8)).use { reader ->
                return reader.lines()
                    .filter { line: String? -> !line!!.isBlank() && !line.startsWith("#") }
                    .map<PowerFxFunction?> { obj: String? -> PowerFxCatalog.parseFunction() }
                    .toList()
            }
        } catch (exception: IOException) {
            throw IllegalStateException("Could not read the Power Fx function catalog", exception)
        }
    }

    private fun parseFunction(line: String): PowerFxFunction {
        val parts: Array<String?> = line.split("\\|".toRegex(), limit = 3).toTypedArray()
        check(!(parts.size != 3 || parts[0]!!.isBlank())) { "Invalid Power Fx function catalog row: " + line }
        return PowerFxFunction(parts[0], parts[1], parts[2])
    }
}
