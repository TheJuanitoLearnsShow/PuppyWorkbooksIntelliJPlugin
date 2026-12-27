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

    fun testReportsMalformedOperatorAndExpressionSyntax() {
        assertHasSyntaxErrors("1 + * 2")
        assertHasSyntaxErrors("If(Amount >, \"yes\", \"no\")")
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