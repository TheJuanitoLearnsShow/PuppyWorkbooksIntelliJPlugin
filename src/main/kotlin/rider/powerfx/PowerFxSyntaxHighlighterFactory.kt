package rider.powerfx

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.tree.IElementType

class PowerFxSyntaxHighlighterFactory : SyntaxHighlighterFactory() {
    override fun getSyntaxHighlighter(project: Project?, virtualFile: VirtualFile?): SyntaxHighlighter {
        return HIGHLIGHTER
    }

    companion object {
        private val KEYWORD = TextAttributesKey.createTextAttributesKey(
            "POWERFX_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD
        )
        @JvmField
        val FUNCTION = TextAttributesKey.createTextAttributesKey(
            "POWERFX_FUNCTION", DefaultLanguageHighlighterColors.FUNCTION_CALL
        )
        @JvmField
        val RECORD_FIELD = TextAttributesKey.createTextAttributesKey(
            "POWERFX_RECORD_FIELD", DefaultLanguageHighlighterColors.INSTANCE_FIELD
        )
        private val IDENTIFIER = TextAttributesKey.createTextAttributesKey(
            "POWERFX_IDENTIFIER", DefaultLanguageHighlighterColors.IDENTIFIER
        )
        private val NUMBER = TextAttributesKey.createTextAttributesKey(
            "POWERFX_NUMBER", DefaultLanguageHighlighterColors.NUMBER
        )
        private val STRING = TextAttributesKey.createTextAttributesKey(
            "POWERFX_STRING", DefaultLanguageHighlighterColors.STRING
        )
        private val LINE_COMMENT = TextAttributesKey.createTextAttributesKey(
            "POWERFX_LINE_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT
        )
        private val BLOCK_COMMENT = TextAttributesKey.createTextAttributesKey(
            "POWERFX_BLOCK_COMMENT", DefaultLanguageHighlighterColors.BLOCK_COMMENT
        )
        private val OPERATOR = TextAttributesKey.createTextAttributesKey(
            "POWERFX_OPERATOR", DefaultLanguageHighlighterColors.OPERATION_SIGN
        )
        private val PUNCTUATION = TextAttributesKey.createTextAttributesKey(
            "POWERFX_PUNCTUATION", DefaultLanguageHighlighterColors.PARENTHESES
        )

        private val HIGHLIGHTER: SyntaxHighlighter = object : SyntaxHighlighterBase() {
            override fun getHighlightingLexer(): Lexer {
                return PowerFxLexer()
            }

            override fun getTokenHighlights(tokenType: IElementType?): Array<TextAttributesKey?> {
                if (tokenType === PowerFxTokenTypes.KEYWORD) return pack(KEYWORD)
                if (tokenType === PowerFxTokenTypes.FUNCTION) return pack(FUNCTION)
                if (tokenType === PowerFxTokenTypes.IDENTIFIER || tokenType === PowerFxTokenTypes.QUOTED_IDENTIFIER || tokenType === PowerFxTokenTypes.UNTERMINATED_IDENTIFIER) {
                    return pack(IDENTIFIER)
                }
                if (tokenType === PowerFxTokenTypes.NUMBER) return pack(NUMBER)
                if (tokenType === PowerFxTokenTypes.STRING || tokenType === PowerFxTokenTypes.UNTERMINATED_STRING) return pack(
                    STRING
                )
                if (tokenType === PowerFxTokenTypes.LINE_COMMENT) return pack(LINE_COMMENT)
                if (tokenType === PowerFxTokenTypes.BLOCK_COMMENT) return pack(BLOCK_COMMENT)
                if (tokenType === PowerFxTokenTypes.OPERATOR) return pack(OPERATOR)
                if (tokenType === PowerFxTokenTypes.PUNCTUATION) return pack(PUNCTUATION)
                return EMPTY
            }
        }
    }
}
