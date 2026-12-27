package rider.powerfx

import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.Locale

object PowerFxCatalog {
    private val FUNCTIONS: List<PowerFxFunction> = loadFunctions()

    @JvmStatic
    fun all(): List<PowerFxFunction> {
        return FUNCTIONS
    }

    @JvmStatic
    fun find(name: String?): PowerFxFunction? {
        if (name == null) {
            return null
        }
        val normalized = name.lowercase(Locale.ROOT)
        return FUNCTIONS.firstOrNull { function -> function.name.lowercase(Locale.ROOT) == normalized }
    }

    private fun loadFunctions(): List<PowerFxFunction> {
        val resource = PowerFxCatalog::class.java.getResourceAsStream("/powerfx/functions.tsv")
        checkNotNull(resource) { "Power Fx function catalog is missing" }

        try {
            BufferedReader(InputStreamReader(resource, StandardCharsets.UTF_8)).use { reader ->
                return reader.lines()
                    .filter { line -> line.isNotBlank() && !line.startsWith("#") }
                    .map(::parseFunction)
                    .toList()
            }
        } catch (exception: IOException) {
            throw IllegalStateException("Could not read the Power Fx function catalog", exception)
        }
    }

    private fun parseFunction(line: String): PowerFxFunction {
        val parts = line.split("\\|".toRegex(), limit = 3)
        check(parts.size == 3 && parts[0].isNotBlank()) { "Invalid Power Fx function catalog row: $line" }
        return PowerFxFunction(parts[0], parts[1], parts[2])
    }
}
