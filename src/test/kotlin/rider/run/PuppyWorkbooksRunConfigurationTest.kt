package rider.run

import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.PsiLocation
import com.intellij.ide.highlighter.XmlFileType
import com.intellij.psi.PsiFile
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.jdom.Element
import java.nio.file.Path

class PuppyWorkbooksRunConfigurationTest : BasePlatformTestCase() {
    fun testCreatesConfigurationsForWorksheetAndIntegrationContextsOnly() {
        val producer = PuppyWorkbooksRunConfigurationProducer()
        val type = PuppyWorkbooksConfigurationType()

        val worksheet = configureXml("<WorkSheet/>")
        val worksheetContext = contextFor(worksheet)
        val worksheetConfiguration = producer.createLightConfiguration(worksheetContext) as? PuppyWorkbooksRunConfiguration
        assertNotNull(worksheetConfiguration)
        assertEquals(worksheet.virtualFile.path, worksheetConfiguration!!.workbookPath)
        assertTrue(producer.isConfigurationFromContext(worksheetConfiguration, worksheetContext))

        val integration = configureXml("<Integration/>")
        val integrationContext = contextFor(integration)
        val integrationConfiguration = producer.createLightConfiguration(integrationContext) as? PuppyWorkbooksRunConfiguration
        assertNotNull(integrationConfiguration)
        assertEquals(integration.virtualFile.path, integrationConfiguration!!.workbookPath)
        assertTrue(producer.isConfigurationFromContext(integrationConfiguration, integrationContext))

        val unrelated = configureXml("<SomethingElse/>")
        assertNull(producer.createLightConfiguration(contextFor(unrelated)))
        assertEquals(1, type.configurationFactories.size)
    }

    fun testCommandLineUsesNamedArgumentAndPreservesSpacesInPath() {
        val worksheetPath = Path.of("C:\\Workbook Files\\My Worksheet.xml")
        val worksheetCommand = PuppyWorkbooksCommandLine.create(worksheetPath, WorkbookKind.WORKSHEET)
        assertEquals(PuppyWorkbooksCommandLine.EXECUTABLE, worksheetCommand.exePath)
        assertEquals(
            listOf("--WorkbookPaths:0=${worksheetPath.toAbsolutePath().normalize()}"),
            worksheetCommand.parametersList.parameters
        )
        assertEquals(worksheetPath.toAbsolutePath().normalize().parent.toString(), worksheetCommand.workDirectory.path)

        val integrationPath = Path.of("C:\\Workbook Files\\My Integration.xml")
        val integrationCommand = PuppyWorkbooksCommandLine.create(integrationPath, WorkbookKind.INTEGRATION)
        assertEquals(
            listOf("--IntegrationPath=${integrationPath.toAbsolutePath().normalize()}"),
            integrationCommand.parametersList.parameters
        )
    }

    fun testPersistsWorkbookPath() {
        val configuration = newConfiguration()
        configuration.workbookPath = "C:\\Workbook Files\\My Worksheet.xml"
        val element = Element("configuration")

        configuration.writeExternal(element)
        val restored = newConfiguration()
        restored.readExternal(element)

        assertEquals(configuration.workbookPath, restored.workbookPath)
    }

    fun testRejectsMissingAndUnrelatedFiles() {
        val configuration = newConfiguration()
        configuration.workbookPath = "C:\\missing\\worksheet.xml"
        try {
            configuration.checkConfiguration()
            fail("Expected a missing workbook to be rejected")
        } catch (_: com.intellij.execution.configurations.RuntimeConfigurationError) {
        }

        val unrelated = configureXml("<SomethingElse/>")
        configuration.workbookPath = unrelated.virtualFile.path
        try {
            configuration.checkConfiguration()
            fail("Expected an unrelated XML root to be rejected")
        } catch (_: com.intellij.execution.configurations.RuntimeConfigurationError) {
        }
    }

    private fun configureXml(source: String): PsiFile = myFixture.configureByText(XmlFileType.INSTANCE, source)

    private fun contextFor(file: PsiFile): ConfigurationContext =
        ConfigurationContext.createEmptyContextForLocation(PsiLocation.fromPsiElement(file)!!)

    private fun newConfiguration(): PuppyWorkbooksRunConfiguration =
        PuppyWorkbooksRunConfiguration(project, PuppyWorkbooksConfigurationType().configurationFactory, "Test")
}
