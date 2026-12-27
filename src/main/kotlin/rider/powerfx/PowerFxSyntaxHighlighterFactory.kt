package com.puppyworkbooks.rider.powerfx;

import com.intellij.openapi.editor.DefaultLanguageHighlighterColors;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.SyntaxHighlighter;
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase;
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;

public final class PowerFxSyntaxHighlighterFactory extends SyntaxHighlighterFactory {
    private static final TextAttributesKey KEYWORD = TextAttributesKey.createTextAttributesKey(
            "POWERFX_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD);
    private static final TextAttributesKey FUNCTION = TextAttributesKey.createTextAttributesKey(
            "POWERFX_FUNCTION", DefaultLanguageHighlighterColors.FUNCTION_CALL);
    private static final TextAttributesKey IDENTIFIER = TextAttributesKey.createTextAttributesKey(
            "POWERFX_IDENTIFIER", DefaultLanguageHighlighterColors.IDENTIFIER);
    private static final TextAttributesKey NUMBER = TextAttributesKey.createTextAttributesKey(
            "POWERFX_NUMBER", DefaultLanguageHighlighterColors.NUMBER);
    private static final TextAttributesKey STRING = TextAttributesKey.createTextAttributesKey(
            "POWERFX_STRING", DefaultLanguageHighlighterColors.STRING);
    private static final TextAttributesKey LINE_COMMENT = TextAttributesKey.createTextAttributesKey(
            "POWERFX_LINE_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT);
    private static final TextAttributesKey BLOCK_COMMENT = TextAttributesKey.createTextAttributesKey(
            "POWERFX_BLOCK_COMMENT", DefaultLanguageHighlighterColors.BLOCK_COMMENT);
    private static final TextAttributesKey OPERATOR = TextAttributesKey.createTextAttributesKey(
            "POWERFX_OPERATOR", DefaultLanguageHighlighterColors.OPERATION_SIGN);
    private static final TextAttributesKey PUNCTUATION = TextAttributesKey.createTextAttributesKey(
            "POWERFX_PUNCTUATION", DefaultLanguageHighlighterColors.PARENTHESES);

    private static final SyntaxHighlighter HIGHLIGHTER = new SyntaxHighlighterBase() {
        @Override
        public @NotNull com.intellij.lexer.Lexer getHighlightingLexer() {
            return new PowerFxLexer();
        }

        @Override
        public TextAttributesKey @NotNull [] getTokenHighlights(IElementType tokenType) {
            if (tokenType == PowerFxTokenTypes.KEYWORD) return pack(KEYWORD);
            if (tokenType == PowerFxTokenTypes.FUNCTION) return pack(FUNCTION);
            if (tokenType == PowerFxTokenTypes.IDENTIFIER || tokenType == PowerFxTokenTypes.QUOTED_IDENTIFIER
                    || tokenType == PowerFxTokenTypes.UNTERMINATED_IDENTIFIER) {
                return pack(IDENTIFIER);
            }
            if (tokenType == PowerFxTokenTypes.NUMBER) return pack(NUMBER);
            if (tokenType == PowerFxTokenTypes.STRING || tokenType == PowerFxTokenTypes.UNTERMINATED_STRING) return pack(STRING);
            if (tokenType == PowerFxTokenTypes.LINE_COMMENT) return pack(LINE_COMMENT);
            if (tokenType == PowerFxTokenTypes.BLOCK_COMMENT) return pack(BLOCK_COMMENT);
            if (tokenType == PowerFxTokenTypes.OPERATOR) return pack(OPERATOR);
            if (tokenType == PowerFxTokenTypes.PUNCTUATION) return pack(PUNCTUATION);
            return EMPTY;
        }
    };

    @Override
    public @NotNull SyntaxHighlighter getSyntaxHighlighter(Project project, VirtualFile virtualFile) {
        return HIGHLIGHTER;
    }
}
