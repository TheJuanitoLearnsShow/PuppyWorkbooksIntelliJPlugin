package com.puppyworkbooks.rider.powerfx;

import com.intellij.psi.PsiErrorElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

public class PowerFxParserTest extends BasePlatformTestCase {
    public void testParsesCommonPowerFxExpressions() {
        assertNoSyntaxErrors("If(Amount > 0 And Flag, Text(Amount), \"none\")");
        assertNoSyntaxErrors("With({total: Sum(Orders, Amount)}, total / 2)");
        assertNoSyntaxErrors("Filter(Orders, Status = \"Open\").Name");
        assertNoSyntaxErrors("Sum([1, 2, 3], Value) + .5e2");
        assertNoSyntaxErrors("[@Amount] + Orders[@Amount] + ThisItem.Price + 1.");
        assertNoSyntaxErrors("Math.Round(12.5)");
    }

    public void testReportsMalformedOperatorAndExpressionSyntax() {
        assertHasSyntaxErrors("1 + * 2");
        assertHasSyntaxErrors("If(Amount >, \"yes\", \"no\")");
        assertHasSyntaxErrors("1 +");
        assertHasSyntaxErrors("If(Amount");
        assertHasSyntaxErrors("\"unterminated");
        assertHasSyntaxErrors("'unterminated");
    }

    private void assertNoSyntaxErrors(String expression) {
        assertNull(PsiTreeUtil.findChildOfType(parse(expression), PsiErrorElement.class));
    }

    private void assertHasSyntaxErrors(String expression) {
        assertNotNull(PsiTreeUtil.findChildOfType(parse(expression), PsiErrorElement.class));
    }

    private PsiFile parse(String expression) {
        return myFixture.configureByText(PowerFxFileType.INSTANCE, expression);
    }
}