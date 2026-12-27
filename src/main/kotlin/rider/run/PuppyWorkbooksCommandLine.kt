package rider.run

import com.intellij.execution.configurations.GeneralCommandLine
import java.nio.file.Path

internal enum class WorkbookKind(val argumentName: String) {
    WORKSHEET("WorkbookPaths:0"),
    INTEGRATION("IntegrationPath")
}

internal object PuppyWorkbooksCommandLine {
    const val EXECUTABLE = "PuppyWorkbooks.CLI"

    fun create(workbookPath: Path, kind: WorkbookKind): GeneralCommandLine {
        val absolutePath = workbookPath.toAbsolutePath().normalize()
        val parent = absolutePath.parent ?: absolutePath
        return GeneralCommandLine(EXECUTABLE)
            .withParameters("--${kind.argumentName}=$absolutePath")
            .withWorkDirectory(parent.toString())
    }
}
