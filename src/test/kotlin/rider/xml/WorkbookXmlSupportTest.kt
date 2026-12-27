package com.puppyworkbooks.rider.xml;

import com.intellij.ide.highlighter.XmlFileType;
import com.intellij.lang.injection.InjectedLanguageManager;
import com.intellij.openapi.vfs.newvfs.impl.VfsRootAccess;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiErrorElement;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import com.intellij.xml.XmlElementDescriptor;
import com.puppyworkbooks.rider.powerfx.PowerFxLanguage;
import com.puppyworkbooks.rider.powerfx.PowerFxTokenTypes;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;

public class WorkbookXmlSupportTest extends BasePlatformTestCase {
    @Override
    protected void setUp() throws Exception {
        super.setUp();
        VfsRootAccess.allowRootAccess(getTestRootDisposable(), Path.of("").toAbsolutePath().normalize().toString());
    }

    public void testSelectsSchemasByRootElement() {
        assertEquals("/Schemas/Integration.xsd", WorkbookXmlSupport.schemaForRoot("Integration"));
        assertEquals("/Schemas/WorkSheet.xsd", WorkbookXmlSupport.schemaForRoot("WorkSheet"));
        assertNull(WorkbookXmlSupport.schemaForRoot("Unrelated"));
    }

    public void testPackagedSchemasAreResolvedForWorkbookRoots() {
        assertNotNull(WorkbookXmlSchemaProvider.class.getResource("/Schemas/Integration.xsd"));
        assertNotNull(WorkbookXmlSchemaProvider.class.getResource("/Schemas/WorkSheet.xsd"));

        XmlFile integration = configureXml("<Integration/>");
        WorkbookXmlSchemaProvider provider = new WorkbookXmlSchemaProvider();
        assertEquals("Integration.xsd", provider.getSchema("", null, integration).getName());
        XmlFile worksheet = configureXml("<WorkSheet/>");
        assertEquals("WorkSheet.xsd", provider.getSchema("", null, worksheet).getName());
    }

    public void testWorksheetSchemaIsAppliedWithoutAnExplicitSchemaLocation() {
        XmlFile worksheet = configureXml("<WorkSheet/>");
        XmlTag root = worksheet.getRootTag();
        assertNotNull(root);
        XmlElementDescriptor descriptor = root.getDescriptor();
        assertNotNull(descriptor);
        assertTrue(Arrays.stream(descriptor.getElementsDescriptors(root))
                .anyMatch(child -> "Cells".equals(child.getName())));
    }

    public void testIntegrationSchemaIsAppliedWithoutAnExplicitSchemaLocation() {
        XmlFile integration = configureXml("<Integration/>");
        XmlTag root = integration.getRootTag();
        assertNotNull(root);
        XmlElementDescriptor descriptor = root.getDescriptor();
        assertNotNull(descriptor);
        assertTrue(Arrays.stream(descriptor.getElementsDescriptors(root))
                .anyMatch(child -> "Steps".equals(child.getName())));
    }

    public void testCompletionInsideEmptyVariableValue() {
        myFixture.configureByText(XmlFileType.INSTANCE,
                "<WorkSheet><Variables><Variable><Value><caret></Value></Variable></Variables></WorkSheet>");
        com.intellij.codeInsight.lookup.LookupElement[] items = myFixture.completeBasic();
        assertNotNull(items);
        assertTrue(Arrays.stream(items).anyMatch(item -> "Filter".equals(item.getLookupString())));
    }

    public void testVariableValueParsesXmlEntitiesAsPowerFxSyntax() {
        XmlFile worksheet = configureXml("<WorkSheet><Variables><Variable><Value>1 &lt; 2 &amp;&amp; &quot;yes&quot; = &quot;yes&quot;</Value></Variable>"
                + "</Variables></WorkSheet>");
        int offset = worksheet.getText().indexOf("1 &lt;");
        PsiElement injected = InjectedLanguageManager.getInstance(getProject()).findInjectedElementAt(worksheet, offset);
        assertNotNull(injected);
        assertNull(PsiTreeUtil.findChildOfType(injected.getContainingFile(), PsiErrorElement.class));
    }

    public void testCDataDoesNotDecodeXmlEntities() {
        XmlFile worksheet = configureXml("<WorkSheet><Cells><WorkCell><Formula><![CDATA[1 &lt; 2]]></Formula>"
                + "</WorkCell></Cells></WorkSheet>");
        int offset = worksheet.getText().indexOf("1 &lt;");
        PsiElement injected = InjectedLanguageManager.getInstance(getProject()).findInjectedElementAt(worksheet, offset);
        assertNotNull(injected);
        int entityOffset = injected.getContainingFile().getText().indexOf("&lt;");
        assertEquals(PowerFxTokenTypes.OPERATOR,
                injected.getContainingFile().findElementAt(entityOffset).getNode().getElementType());
        assertEquals(PowerFxTokenTypes.IDENTIFIER,
                injected.getContainingFile().findElementAt(entityOffset + 1).getNode().getElementType());
    }

    public void testFormulaTextIsInjectedAsPowerFxIncludingCData() {
        XmlFile worksheet = configureXml("<WorkSheet><Cells><WorkCell><Formula><![CDATA[If(Amount > 0, \"yes\", \"no\")]]></Formula>"
                + "</WorkCell></Cells></WorkSheet>");
        int formulaOffset = worksheet.getText().indexOf("If(Amount");
        PsiElement injectedElement = InjectedLanguageManager.getInstance(getProject())
                .findInjectedElementAt(worksheet, formulaOffset);
        assertNotNull(injectedElement);
        assertEquals(PowerFxLanguage.INSTANCE, injectedElement.getLanguage());
        assertTrue(injectedElement.getContainingFile().getText().contains("If(Amount > 0"));
    }

    public void testCompletionOffersFunctionNamesAndParameterSignaturesInWorksheetXml() {
        myFixture.configureByText(XmlFileType.INSTANCE,
                "<WorkSheet><Cells><WorkCell><Formula>F<caret></Formula></WorkCell></Cells></WorkSheet>");
        com.intellij.codeInsight.lookup.LookupElement[] items = myFixture.completeBasic();
        assertNotNull(items);
        com.intellij.codeInsight.lookup.LookupElement filter = java.util.Arrays.stream(items)
                .filter(item -> "Filter".equals(item.getLookupString()))
                .findFirst()
                .orElse(null);
        assertNotNull(filter);
        com.intellij.codeInsight.lookup.LookupElementPresentation presentation =
                new com.intellij.codeInsight.lookup.LookupElementPresentation();
        filter.renderElement(presentation);
        assertEquals("Filter(table, condition, ...)", presentation.getTypeText());
    }

    public void testPowerFxInStandaloneWorksheetAndInlineWorksheet() {
        XmlFile worksheet = configureXml("<WorkSheet><Cells><WorkCell><Formula>Sum(1, 2)</Formula></WorkCell></Cells>"
                + "<Variables><Variable><Value>1 + 2</Value></Variable></Variables></WorkSheet>");
        assertTrue(isPowerFx(worksheet, "Formula"));
        assertTrue(isPowerFx(worksheet, "Value"));

        XmlFile integration = configureXml("<Integration><Steps><Map><WorkSheet><Cells><WorkCell>"
                + "<Formula>Sum(1, 2)</Formula></WorkCell></Cells><Variables><Variable>"
                + "<Value>1 + 2</Value></Variable></Variables><TestScenarios><TestScenario>"
                + "<ExpectedCells><Cell><Value>expected</Value></Cell></ExpectedCells>"
                + "</TestScenario></TestScenarios></WorkSheet></Map></Steps></Integration>");
        assertTrue(isPowerFx(integration, "Formula"));
        assertTrue(isPowerFx(integration, "Value", 0));
        assertFalse(isPowerFx(integration, "Value", 1));
    }

    public void testDoesNotInjectIntoUnrelatedXmlOrOtherValueElements() {
        XmlFile unrelated = configureXml("<Other><Formula>Sum(1, 2)</Formula><Variable>"
                + "<Value>1 + 2</Value></Variable></Other>");
        assertFalse(WorkbookXmlSupport.hasWorkbookRoot(unrelated));
        assertFalse(isPowerFx(unrelated, "Formula"));
        assertFalse(isPowerFx(unrelated, "Value"));

        XmlFile integration = configureXml("<Integration><Metadata><Formula>Sum(1, 2)</Formula></Metadata></Integration>");
        assertFalse(isPowerFx(integration, "Formula"));

        XmlFile worksheet = configureXml("<WorkSheet><TestScenarios><TestScenario>"
                + "<ExpectedCells><Cell><Value>expected</Value></Cell></ExpectedCells>"
                + "</TestScenario></TestScenarios></WorkSheet>");
        assertFalse(isPowerFx(worksheet, "Value"));
    }

    private XmlFile configureXml(String xml) {
        return (XmlFile) myFixture.configureByText(XmlFileType.INSTANCE, xml);
    }

    private boolean isPowerFx(XmlFile file, String name) {
        return isPowerFx(file, name, 0);
    }

    private boolean isPowerFx(XmlFile file, String name, int index) {
        Collection<XmlTag> tags = PsiTreeUtil.findChildrenOfType(file, XmlTag.class);
        return tags.stream()
                .filter(tag -> name.equals(tag.getLocalName()))
                .skip(index)
                .findFirst()
                .map(WorkbookXmlSupport::isPowerFxContentTag)
                .orElse(false);
    }
}
