package rider.powerfx

import com.intellij.lexer.Lexer
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import org.junit.Assert
import org.junit.Test
import rider.powerfx.PowerFxLexer
import rider.powerfx.PowerFxSyntaxHighlighterFactory
import rider.powerfx.PowerFxTokenTypes

class PowerFxLexerTest {
    @Test
    fun recognizesCallsStringsCommentsAndOperators() {
        val lexer: Lexer = PowerFxLexer()
        lexer.start("If(Amount > 0 And Flag, Text(Amount), \"none\") // note\n'Entity Name'.Name")
        val types: MutableList<IElementType?> = ArrayList<IElementType?>()
        while (lexer.getTokenType() != null) {
            types.add(lexer.getTokenType())
            lexer.advance()
        }

        Assert.assertTrue(types.contains(PowerFxTokenTypes.KEYWORD))
        Assert.assertTrue(types.contains(PowerFxTokenTypes.FUNCTION))
        Assert.assertTrue(types.contains(PowerFxTokenTypes.QUOTED_IDENTIFIER))
        Assert.assertTrue(types.contains(PowerFxTokenTypes.STRING))
        Assert.assertTrue(types.contains(PowerFxTokenTypes.OPERATOR))
        Assert.assertTrue(types.contains(PowerFxTokenTypes.LINE_COMMENT))
        Assert.assertTrue(types.contains(TokenType.WHITE_SPACE))
    }

    @Test
    fun providesDistinctHighlightsForPowerFxTokens() {
        val highlighter = PowerFxSyntaxHighlighterFactory().getSyntaxHighlighter(null, null)
        Assert.assertEquals(
            "POWERFX_FUNCTION",
            highlighter.getTokenHighlights(PowerFxTokenTypes.FUNCTION)[0].getExternalName()
        )
        Assert.assertEquals(
            "POWERFX_STRING",
            highlighter.getTokenHighlights(PowerFxTokenTypes.STRING)[0].getExternalName()
        )
        Assert.assertEquals(
            "POWERFX_STRING",
            highlighter.getTokenHighlights(PowerFxTokenTypes.UNTERMINATED_STRING)[0].getExternalName()
        )
        Assert.assertEquals(
            "POWERFX_OPERATOR",
            highlighter.getTokenHighlights(PowerFxTokenTypes.OPERATOR)[0].getExternalName()
        )
    }
}
