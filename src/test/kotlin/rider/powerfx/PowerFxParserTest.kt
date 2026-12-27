package rider.powerfx

import com.intellij.psi.PsiErrorElement
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import rider.powerfx.PowerFxFileType

class PowerFxParserTest : BasePlatformTestCase() {
    fun testParsesCommonPowerFxExpressions() {
        assertNoSyntaxErrors("If(Amount > 0 And Flag, Text(Amount), \"none\")")
        assertNoSyntaxErrors("With({total: Sum(Orders, Amount)}, total / 2)")
        assertNoSyntaxErrors("Filter(Orders, Status = \"Open\").Name")
        assertNoSyntaxErrors("Sum([1, 2, 3], Value) + .5e2")
        assertNoSyntaxErrors("[@Amount] + Orders[@Amount] + ThisItem.Price + 1.")
        assertNoSyntaxErrors("Math.Round(12.5)")
    }

    fun testParsesFunctionCallsInRecordValues() {
        assertNoSyntaxErrors(
            """
            {
                Min: If(InputRecord.Temperature < State.Min, InputRecord.Temperature, State.Min),
                Sum: InputRecord.Temperature + State.Sum,
                Cnt: 1 + State.Cnt,
                Max: If(InputRecord.Temperature > State.Max, InputRecord.Temperature, State.Max)
            }
            """.trimIndent()
        )
        assertNoSyntaxErrors("{ Result: If /* comment */ (Value, Math.Round(Other), Fallback) }")
        assertNoSyntaxErrors("{ Result: Math.If(Value, { Nested: If(Other, 1, 0) }, Fallback) }")
    }

    fun testReportsMalformedOperatorAndExpressionSyntax() {
        assertHasSyntaxErrors("1 + * 2")
        assertHasSyntaxErrors("If(Amount >, \"yes\", \"no\")")
        assertHasSyntaxErrors("{ Result: If(Value, Fallback }")
        assertHasSyntaxErrors("1 +")
        assertHasSyntaxErrors("If(Amount")
        assertHasSyntaxErrors("\"unterminated")
        assertHasSyntaxErrors("'unterminated")
    }

    private fun assertNoSyntaxErrors(expression: String) {
        assertNull(PsiTreeUtil.findChildOfType<PsiErrorElement?>(parse(expression), PsiErrorElement::class.java))
    }

    private fun assertHasSyntaxErrors(expression: String) {
        assertNotNull(PsiTreeUtil.findChildOfType<PsiErrorElement?>(parse(expression), PsiErrorElement::class.java))
    }

    private fun parse(expression: String): PsiFile? {
        return myFixture.configureByText(PowerFxFileType.INSTANCE, expression)
    }
}