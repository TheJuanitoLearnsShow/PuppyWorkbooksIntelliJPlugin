package com.puppyworkbooks.rider.powerfx;

import com.intellij.lexer.Lexer;
import com.intellij.openapi.fileTypes.SyntaxHighlighter;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PowerFxLexerTest {
    @Test
    public void recognizesCallsStringsCommentsAndOperators() {
        Lexer lexer = new PowerFxLexer();
        lexer.start("If(Amount > 0 And Flag, Text(Amount), \"none\") // note\n'Entity Name'.Name");
        List<IElementType> types = new ArrayList<>();
        while (lexer.getTokenType() != null) {
            types.add(lexer.getTokenType());
            lexer.advance();
        }

        assertTrue(types.contains(PowerFxTokenTypes.KEYWORD));
        assertTrue(types.contains(PowerFxTokenTypes.FUNCTION));
        assertTrue(types.contains(PowerFxTokenTypes.QUOTED_IDENTIFIER));
        assertTrue(types.contains(PowerFxTokenTypes.STRING));
        assertTrue(types.contains(PowerFxTokenTypes.OPERATOR));
        assertTrue(types.contains(PowerFxTokenTypes.LINE_COMMENT));
        assertTrue(types.contains(TokenType.WHITE_SPACE));
    }

    @Test
    public void providesDistinctHighlightsForPowerFxTokens() {
        SyntaxHighlighter highlighter = new PowerFxSyntaxHighlighterFactory().getSyntaxHighlighter(null, null);
        assertEquals("POWERFX_FUNCTION", highlighter.getTokenHighlights(PowerFxTokenTypes.FUNCTION)[0].getExternalName());
        assertEquals("POWERFX_STRING", highlighter.getTokenHighlights(PowerFxTokenTypes.STRING)[0].getExternalName());
        assertEquals("POWERFX_STRING", highlighter.getTokenHighlights(PowerFxTokenTypes.UNTERMINATED_STRING)[0].getExternalName());
        assertEquals("POWERFX_OPERATOR", highlighter.getTokenHighlights(PowerFxTokenTypes.OPERATOR)[0].getExternalName());
    }
}
