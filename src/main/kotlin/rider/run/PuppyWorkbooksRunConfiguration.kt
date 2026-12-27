package rider.run

import com.intellij.execution.ExecutionException
import com.intellij.execution.Executor
import com.intellij.execution.configurations.CommandLineState
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.ConfigurationTypeBase
import com.intellij.execution.configurations.ConfigurationTypeUtil
import com.intellij.execution.configurations.RunConfiguration
import com.intellij.execution.configurations.RunConfigurationBase
import com.intellij.execution.configurations.RunProfileState
import com.intellij.execution.configurations.RuntimeConfigurationError
import com.intellij.execution.process.OSProcessHandler
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.icons.AllIcons
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiManager
import com.intellij.psi.xml.XmlFile
import org.jdom.Element
import rider.xml.WorkbookXmlSupport
import java.awt.BorderLayout
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel

class PuppyWorkbooksConfigurationType : ConfigurationTypeBase(
    ID,
    "PuppyWorkbooks",
    "Run a PuppyWorkbooks worksheet or integration",
    AllIcons.RunConfigurations.Application
) {
    val configurationFactory: ConfigurationFactory = object : ConfigurationFactory(this) {
        override fun createTemplateConfiguration(project: Project): RunConfiguration =
            PuppyWorkbooksRunConfiguration(project, this, "")

        override fun getId(): String = "PuppyWorkbooksConfiguration"
    }

    init {
        addFactory(configurationFactory)
    }

    companion object {
        const val ID = "PuppyWorkbooksRunConfiguration"

        @JvmStatic
        fun getInstance(): PuppyWorkbooksConfigurationType =
            ConfigurationTypeUtil.findConfigurationType(PuppyWorkbooksConfigurationType::class.java)
    }
}

class PuppyWorkbooksRunConfiguration(
    project: Project,
    factory: ConfigurationFactory,
    name: String
) : RunConfigurationBase<RunProfileState>(project, factory, name) {
    var workbookPath: String = ""

    override fun getConfigurationEditor(): SettingsEditor<out RunConfiguration> = PuppyWorkbooksSettingsEditor(project)

    override fun checkConfiguration() {
        val path = normalizedWorkbookPath(workbookPath)
            ?: throw RuntimeConfigurationError("Select a valid worksheet or integration XML file.")
        if (!Files.isRegularFile(path)) {
            throw RuntimeConfigurationError("Workbook file does not exist: $path")
        }
        if (workbookKindForPath(project, path) == null) {
            throw RuntimeConfigurationError("The XML root must be WorkSheet or Integration: $path")
        }
    }

    override fun getState(executor: Executor, environment: ExecutionEnvironment): RunProfileState =
        object : CommandLineState(environment) {
            override fun startProcess(): ProcessHandler {
                FileDocumentManager.getInstance().saveAllDocuments()
                val path = normalizedWorkbookPath(workbookPath)
                    ?: throw ExecutionException("Select a valid worksheet or integration XML file.")
                val kind = workbookKindForPath(project, path)
                    ?: throw ExecutionException("The selected file must have a WorkSheet or Integration XML root: $path")
                return OSProcessHandler(PuppyWorkbooksCommandLine.create(path, kind))
            }
        }

    override fun readExternal(element: Element) {
        super.readExternal(element)
        workbookPath = element.getAttributeValue(FILE_PATH_ATTRIBUTE).orEmpty()
    }

    override fun writeExternal(element: Element) {
        super.writeExternal(element)
        element.setAttribute(FILE_PATH_ATTRIBUTE, workbookPath)
    }

    companion object {
        private const val FILE_PATH_ATTRIBUTE = "workbookPath"
    }
}

private class PuppyWorkbooksSettingsEditor(private val project: Project) : SettingsEditor<PuppyWorkbooksRunConfiguration>() {
    private val workbookPathField = TextFieldWithBrowseButton()

    override fun createEditor(): JComponent {
        workbookPathField.addBrowseFolderListener(
            project,
            FileChooserDescriptorFactory.singleFile().withExtensionFilter("xml")
        )
        return JPanel(BorderLayout(8, 0)).apply {
            add(JLabel("Workbook XML file:"), BorderLayout.WEST)
            add(workbookPathField, BorderLayout.CENTER)
        }
    }

    override fun resetEditorFrom(configuration: PuppyWorkbooksRunConfiguration) {
        workbookPathField.text = configuration.workbookPath
    }

    override fun applyEditorTo(configuration: PuppyWorkbooksRunConfiguration) {
        configuration.workbookPath = workbookPathField.text.trim()
    }
}

internal fun workbookKindForFile(file: PsiFile?): WorkbookKind? {
    if (!WorkbookXmlSupport.hasWorkbookRoot(file)) return null
    val rootName = (file as? XmlFile)?.rootTag?.localName ?: return null
    return when (rootName) {
        "WorkSheet" -> WorkbookKind.WORKSHEET
        "Integration" -> WorkbookKind.INTEGRATION
        else -> null
    }
}

internal fun normalizedWorkbookPath(path: String): Path? =
    runCatching { Paths.get(path.trim()).toAbsolutePath().normalize() }.getOrNull()

internal fun workbookKindForPath(project: Project, path: Path): WorkbookKind? {
    if (!Files.isRegularFile(path)) return null
    val virtualFile = LocalFileSystem.getInstance().refreshAndFindFileByPath(path.toString()) ?: return null
    return workbookKindForFile(PsiManager.getInstance(project).findFile(virtualFile))
}
