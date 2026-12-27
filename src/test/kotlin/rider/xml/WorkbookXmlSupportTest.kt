package rider.xml

import com.intellij.codeInsight.intention.impl.QuickEditAction
import com.intellij.codeInsight.lookup.LookupElement
import com.intellij.codeInsight.lookup.LookupElementPresentation
import com.intellij.ide.highlighter.XmlFileType
import com.intellij.lang.injection.InjectedLanguageManager
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.vfs.newvfs.impl.VfsRootAccess
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.xml.XmlFile
import com.intellij.psi.xml.XmlTag
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.xml.XmlElementDescriptor
import junit.framework.TestCase
import rider.powerfx.PowerFxFileType
import rider.powerfx.PowerFxLanguage
import rider.powerfx.PowerFxTokenTypes
import rider.xml.WorkbookXmlSchemaProvider
import rider.xml.WorkbookXmlSupport.hasWorkbookRoot
import rider.xml.WorkbookXmlSupport.schemaForRoot
import java.nio.file.Path
import java.util.*

class WorkbookXmlSupportTest : BasePlatformTestCase() {
    @Throws(Exception::class)
    override fun setUp() {
        super.setUp()
        VfsRootAccess.allowRootAccess(getTestRootDisposable(), Path.of("").toAbsolutePath().normalize().toString())
    }

    fun testSelectsSchemasByRootElement() {
        TestCase.assertEquals("/Schemas/Integration.xsd", schemaForRoot("Integration"))
        TestCase.assertEquals("/Schemas/WorkSheet.xsd", schemaForRoot("WorkSheet"))
        assertNull(schemaForRoot("Unrelated"))
    }

    fun testPackagedSchemasAreResolvedForWorkbookRoots() {
        assertNotNull(WorkbookXmlSchemaProvider::class.java.getResource("/Schemas/Integration.xsd"))
        assertNotNull(WorkbookXmlSchemaProvider::class.java.getResource("/Schemas/WorkSheet.xsd"))

        val integration = configureXml("<Integration/>")
        val provider = WorkbookXmlSchemaProvider()
        TestCase.assertEquals("Integration.xsd", provider.getSchema("", null, integration)!!.getName())
        val worksheet = configureXml("<WorkSheet/>")
        TestCase.assertEquals("WorkSheet.xsd", provider.getSchema("", null, worksheet)!!.getName())
    }

    fun testWorksheetSchemaIsAppliedWithoutAnExplicitSchemaLocation() {
        val worksheet = configureXml("<WorkSheet/>")
        val root = worksheet.getRootTag()
        assertNotNull(root)
        val descriptor = root!!.getDescriptor()
        assertNotNull(descriptor)
        assertTrue(
            Arrays.stream<XmlElementDescriptor?>(descriptor!!.getElementsDescriptors(root))
                .anyMatch { child: XmlElementDescriptor? -> "Cells" == child!!.getName() })
    }

    fun testIntegrationSchemaIsAppliedWithoutAnExplicitSchemaLocation() {
        val integration = configureXml("<Integration/>")
        val root = integration.getRootTag()
        assertNotNull(root)
        val descriptor = root!!.getDescriptor()
        assertNotNull(descriptor)
        assertTrue(
            Arrays.stream<XmlElementDescriptor?>(descriptor!!.getElementsDescriptors(root))
                .anyMatch { child: XmlElementDescriptor? -> "Steps" == child!!.getName() })
    }

    fun testCompletionInsideEmptyVariableValue() {
        myFixture.configureByText(
            XmlFileType.INSTANCE,
            "<WorkSheet><Variables><Variable><Value><caret></Value></Variable></Variables></WorkSheet>"
        )
        val items = myFixture.completeBasic()
        assertNotNull(items)
        assertTrue(
            Arrays.stream<LookupElement?>(items)
                .anyMatch { item: LookupElement? -> "Filter" == item!!.getLookupString() })
    }

    fun testVariableValueParsesXmlEntitiesAsPowerFxSyntax() {
        val worksheet = configureXml(
            "<WorkSheet><Variables><Variable><Value>1 &lt; 2 &amp;&amp; &quot;yes&quot; = &quot;yes&quot;</Value></Variable>"
                    + "</Variables></WorkSheet>"
        )
        val offset = worksheet.getText().indexOf("1 &lt;")
        val injected = InjectedLanguageManager.getInstance(getProject()).findInjectedElementAt(worksheet, offset)
        assertNotNull(injected)
        assertNull(
            PsiTreeUtil.findChildOfType<PsiErrorElement?>(
                injected!!.getContainingFile(),
                PsiErrorElement::class.java
            )
        )
    }

    fun testCDataDoesNotDecodeXmlEntities() {
        val worksheet = configureXml(
            "<WorkSheet><Cells><WorkCell><Formula><![CDATA[1 &lt; 2]]></Formula>"
                    + "</WorkCell></Cells></WorkSheet>"
        )
        val offset = worksheet.getText().indexOf("1 &lt;")
        val injected = InjectedLanguageManager.getInstance(getProject()).findInjectedElementAt(worksheet, offset)
        assertNotNull(injected)
        val entityOffset = injected!!.getContainingFile().getText().indexOf("&lt;")
        assertEquals(
            PowerFxTokenTypes.OPERATOR,
            injected.getContainingFile().findElementAt(entityOffset)!!.getNode().getElementType()
        )
        assertEquals(
            PowerFxTokenTypes.IDENTIFIER,
            injected.getContainingFile().findElementAt(entityOffset + 1)!!.getNode().getElementType()
        )
    }

    fun testFormulaTextIsInjectedAsPowerFxIncludingCData() {
        val worksheet = configureXml(
            "<WorkSheet><Cells><WorkCell><Formula><![CDATA[If(Amount > 0, \"yes\", \"no\")]]></Formula>"
                    + "</WorkCell></Cells></WorkSheet>"
        )
        val formulaOffset = worksheet.getText().indexOf("If(Amount")
        val injectedElement = InjectedLanguageManager.getInstance(getProject())
            .findInjectedElementAt(worksheet, formulaOffset)
        assertNotNull(injectedElement)
        assertEquals(PowerFxLanguage, injectedElement!!.getLanguage())
        assertTrue(injectedElement.getContainingFile().getText().contains("If(Amount > 0"))
    }

    fun testQuickEditOpensPowerFxFragmentsFromTextAndCData() {
        assertSame(PowerFxFileType.INSTANCE, FileTypeManager.getInstance().getFileTypeByFileName("fragment.powerfx"))

        val worksheet = configureXml(
            "<WorkSheet><Cells><WorkCell><Formula>Sum(1, 2)</Formula></WorkCell></Cells></WorkSheet>"
        )
        invokeQuickEdit(worksheet, "Sum(1, 2)")

        val cdataWorksheet = configureXml(
            "<WorkSheet><Cells><WorkCell><Formula><![CDATA[Sum(1, 2)]]></Formula></WorkCell></Cells></WorkSheet>"
        )
        invokeQuickEdit(cdataWorksheet, "Sum(1, 2)")
    }

    fun testCompletionOffersFunctionNamesAndParameterSignaturesInWorksheetXml() {
        myFixture.configureByText(
            XmlFileType.INSTANCE,
            "<WorkSheet><Cells><WorkCell><Formula>F<caret></Formula></WorkCell></Cells></WorkSheet>"
        )
        val items = myFixture.completeBasic()
        assertNotNull(items)
        val filter = Arrays.stream<LookupElement?>(items)
            .filter { item: LookupElement? -> "Filter" == item!!.getLookupString() }
            .findFirst()
            .orElse(null)
        assertNotNull(filter)
        val presentation =
            LookupElementPresentation()
        filter!!.renderElement(presentation)
        TestCase.assertEquals("Filter(table, condition, ...)", presentation.getTypeText())
    }

    fun testPowerFxInStandaloneWorksheetAndInlineWorksheet() {
        val worksheet = configureXml(
            "<WorkSheet><Cells><WorkCell><Formula>Sum(1, 2)</Formula></WorkCell></Cells>"
                    + "<Variables><Variable><Value>1 + 2</Value></Variable></Variables></WorkSheet>"
        )
        assertTrue(isPowerFx(worksheet, "Formula"))
        assertTrue(isPowerFx(worksheet, "Value"))

        val integration = configureXml(
            ("<Integration><Steps><Map><WorkSheet><Cells><WorkCell>"
                    + "<Formula>Sum(1, 2)</Formula></WorkCell></Cells><Variables><Variable>"
                    + "<Value>1 + 2</Value></Variable></Variables><TestScenarios><TestScenario>"
                    + "<ExpectedCells><Cell><Value>expected</Value></Cell></ExpectedCells>"
                    + "</TestScenario></TestScenarios></WorkSheet></Map></Steps></Integration>")
        )
        assertTrue(isPowerFx(integration, "Formula"))
        assertTrue(isPowerFx(integration, "Value", 0))
        assertFalse(isPowerFx(integration, "Value", 1))
    }

    fun testDoesNotInjectIntoUnrelatedXmlOrOtherValueElements() {
        val unrelated = configureXml(
            "<Other><Formula>Sum(1, 2)</Formula><Variable>"
                    + "<Value>1 + 2</Value></Variable></Other>"
        )
        assertFalse(hasWorkbookRoot(unrelated))
        assertFalse(isPowerFx(unrelated, "Formula"))
        assertFalse(isPowerFx(unrelated, "Value"))

        val integration = configureXml("<Integration><Metadata><Formula>Sum(1, 2)</Formula></Metadata></Integration>")
        assertFalse(isPowerFx(integration, "Formula"))

        val worksheet = configureXml(
            ("<WorkSheet><TestScenarios><TestScenario>"
                    + "<ExpectedCells><Cell><Value>expected</Value></Cell></ExpectedCells>"
                    + "</TestScenario></TestScenarios></WorkSheet>")
        )
        assertFalse(isPowerFx(worksheet, "Value"))
    }

    private fun configureXml(xml: String): XmlFile {
        return myFixture.configureByText(XmlFileType.INSTANCE, xml) as XmlFile
    }

    private fun invokeQuickEdit(file: XmlFile, expression: String) {
        val offset = file.text.indexOf(expression)
        assertTrue("Expression not found in XML fixture", offset >= 0)
        myFixture.editor.caretModel.moveToOffset(offset)
        assertNotNull(
            InjectedLanguageManager.getInstance(getProject()).findInjectedElementAt(file, offset)
        )
        val handler = QuickEditAction().invokeImpl(getProject(), myFixture.editor, file)
        try {
            val fragment = handler.newFile
            assertSame(PowerFxLanguage, fragment.language)
            assertSame(PowerFxFileType.INSTANCE, fragment.fileType)
            assertTrue(fragment.text.contains(expression))

            val document = PsiDocumentManager.getInstance(getProject()).getDocument(fragment)
            assertNotNull(document)
            WriteCommandAction.runWriteCommandAction(getProject()) {
                document!!.setText("Sum(3, 4)")
            }
            PsiDocumentManager.getInstance(getProject()).commitDocument(document!!)
            assertTrue(fragment.text.contains("Sum(3, 4)"))
        } finally {
            handler.closeEditorForTest()
        }
    }

    private fun isPowerFx(file: XmlFile, name: String): Boolean {
        return isPowerFx(file, name, 0)
    }

    private fun isPowerFx(file: XmlFile, name: String, index: Int): Boolean {
        val tags = PsiTreeUtil.findChildrenOfType<XmlTag>(file, XmlTag::class.java)
        return tags.asSequence()
            .filter { tag -> name == tag.getLocalName() }
            .drop(index)
            .firstOrNull()
            ?.let(WorkbookXmlSupport::isPowerFxContentTag)
            ?: false
    }
}
