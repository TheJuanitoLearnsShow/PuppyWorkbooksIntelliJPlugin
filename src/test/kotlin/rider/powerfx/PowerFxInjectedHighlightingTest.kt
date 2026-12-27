package rider.powerfx

import com.intellij.codeInsight.daemon.impl.HighlightInfo
import com.intellij.ide.highlighter.XmlFileType
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class PowerFxInjectedHighlightingTest : BasePlatformTestCase() {
    fun testHighlightsFunctionCallsAndRecordFieldsInsideWorkbookFormula() {
        val source =
            "<WorkSheet><Cells><WorkCell><Formula>CustomFn({ Field: Value })</Formula></WorkCell></Cells></WorkSheet>"
        myFixture.configureByText(XmlFileType.INSTANCE, source)

        val highlights = myFixture.doHighlighting()
        assertAttributeKeyAt(highlights, source.indexOf("CustomFn"), "POWERFX_FUNCTION")
        assertAttributeKeyAt(highlights, source.indexOf("Field:"), "POWERFX_RECORD_FIELD")
        assertNoForcedAttributeKeyAt(highlights, source.indexOf("Value"))
    }

    private fun assertAttributeKeyAt(highlights: List<HighlightInfo>, offset: Int, expected: String) {
        val keysAtOffset = highlights
            .filter { it.startOffset == offset }
            .mapNotNull { it.forcedTextAttributesKey?.externalName }
        assertTrue("Expected $expected at offset $offset, got $keysAtOffset", keysAtOffset.contains(expected))
    }

    private fun assertNoForcedAttributeKeyAt(highlights: List<HighlightInfo>, offset: Int) {
        val keysAtOffset = highlights
            .filter { it.startOffset == offset }
            .mapNotNull { it.forcedTextAttributesKey?.externalName }
        assertTrue(
            "Did not expect a forced text attribute key at offset $offset, got $keysAtOffset",
            keysAtOffset.isEmpty()
        )
    }
}