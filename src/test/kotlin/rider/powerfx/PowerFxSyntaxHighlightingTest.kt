package rider.powerfx

import com.intellij.codeInsight.daemon.impl.HighlightInfo
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class PowerFxSyntaxHighlightingTest : BasePlatformTestCase() {
    fun testHighlightsFunctionCallsAndRecordFieldsButNotReferences() {
        val source = "CustomFn(Target) + { Field: { Nested: FieldValue } } + Target + " +
                "\"CustomFn({ Bogus: Value })\" // GhostFn({ GhostField: GhostValue })"
        myFixture.configureByText(PowerFxFileType.INSTANCE, source)

        val highlights = myFixture.doHighlighting()
        assertAttributeKeyAt(highlights, source.indexOf("CustomFn"), "POWERFX_FUNCTION")
        assertAttributeKeyAt(highlights, source.indexOf("Field:"), "POWERFX_RECORD_FIELD")
        assertAttributeKeyAt(highlights, source.indexOf("Nested:"), "POWERFX_RECORD_FIELD")
        assertNoForcedAttributeKeyAt(highlights, source.indexOf("Target"))
        assertNoForcedAttributeKeyAt(highlights, source.indexOf("FieldValue"))
        assertNoForcedAttributeKeyAt(highlights, source.lastIndexOf("Target"))
        assertNoForcedAttributeKeyAt(highlights, source.indexOf("CustomFn", source.indexOf("\"CustomFn")))
        assertNoForcedAttributeKeyAt(highlights, source.indexOf("Bogus"))
        assertNoForcedAttributeKeyAt(highlights, source.indexOf("GhostFn"))
        assertNoForcedAttributeKeyAt(highlights, source.indexOf("GhostField"))
    }

    fun testHighlightsQualifiedQuotedAndIncompleteNames() {
        val source = "'Screen'.'Custom Fn' /* gap */ () + { 'Quoted Field' /* gap */ : Value } + BrokenFn("
        myFixture.configureByText(PowerFxFileType.INSTANCE, source)

        val highlights = myFixture.doHighlighting()
        assertAttributeKeyAt(highlights, source.indexOf("'Custom Fn'"), "POWERFX_FUNCTION")
        assertAttributeKeyAt(highlights, source.indexOf("'Quoted Field'"), "POWERFX_RECORD_FIELD")
        assertAttributeKeyAt(highlights, source.indexOf("BrokenFn"), "POWERFX_FUNCTION")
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
        assertTrue("Did not expect a forced text attribute key at offset $offset, got $keysAtOffset", keysAtOffset.isEmpty())
    }
}