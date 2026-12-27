package rider.powerfx

import com.intellij.lang.ASTNode
import com.intellij.lang.PsiBuilder
import com.intellij.lang.PsiParser
import com.intellij.psi.tree.IElementType

class PowerFxParser : PsiParser {
    override fun parse(root: IElementType, builder: PsiBuilder): ASTNode {
        val file = builder.mark()
        while (!builder.eof()) {
            if (isSymbol(builder, ";")) {
                builder.advanceLexer()
                continue
            }
            if (!parseExpression(builder, 0) && !builder.eof()) {
                builder.error("Expected a Power Fx expression")
                builder.advanceLexer()
            }
            if (!builder.eof() && !isSymbol(builder, ";")) {
                builder.error("Expected an operator or expression separator")
                builder.advanceLexer()
            }
        }
        file.done(root)
        return builder.getTreeBuilt()
    }

    companion object {
        private const val OPEN_PARENTHESIS = "("
        private const val CLOSE_PARENTHESIS = ")"
        private const val OPEN_BRACE = "{"
        private const val CLOSE_BRACE = "}"
        private const val OPEN_BRACKET = "["
        private const val CLOSE_BRACKET = "]"

        private fun parseExpression(builder: PsiBuilder, minimumPrecedence: Int): Boolean {
            if (!parseUnary(builder)) {
                return false
            }

            while (!builder.eof()) {
                if (isDisambiguatedIdentifier(builder)) {
                    parseDisambiguatedIdentifier(builder)
                    continue
                }
                if (isSymbol(builder, "%")) {
                    builder.advanceLexer()
                    continue
                }
                if (isSymbol(builder, ".") || isSymbol(builder, "!")) {
                    builder.advanceLexer()
                    if (isName(builder)) {
                        if (isSymbol(builder, OPEN_PARENTHESIS)) {
                            markCurrentToken(builder, PowerFxTokenTypes.FUNCTION_NAME)
                            parseDelimitedExpressions(builder, CLOSE_PARENTHESIS)
                        } else {
                            builder.advanceLexer()
                        }
                    } else if (!builder.eof()) {
                        builder.error("Expected a name after the reference operator")
                    }
                    continue
                }

                val precedence: Int = binaryPrecedence(builder)
                if (precedence < minimumPrecedence) {
                    break
                }
                val rightAssociative: Boolean = isSymbol(builder, "^")
                builder.advanceLexer()
                if (!parseExpression(builder, if (rightAssociative) precedence else precedence + 1)) {
                    builder.error("Expected an expression after the operator")
                    break
                }
            }
            return true
        }

        private fun parseUnary(builder: PsiBuilder): Boolean {
            if (isSymbol(builder, "!") || isSymbol(builder, "+") || isSymbol(builder, "-")
                || isWord(builder, "Not")
            ) {
                builder.advanceLexer()
                return parseUnary(builder)
            }
            return parsePrimary(builder)
        }

        private fun parsePrimary(builder: PsiBuilder): Boolean {
            val tokenType = builder.getTokenType()
            if (tokenType === PowerFxTokenTypes.UNTERMINATED_STRING || tokenType === PowerFxTokenTypes.UNTERMINATED_IDENTIFIER) {
                builder.error(
                    if (tokenType === PowerFxTokenTypes.UNTERMINATED_STRING)
                        "Unterminated text literal"
                    else
                        "Unterminated quoted identifier"
                )
                builder.advanceLexer()
                return true
            }
            if (tokenType === PowerFxTokenTypes.NUMBER || tokenType === PowerFxTokenTypes.STRING) {
                builder.advanceLexer()
                return true
            }
            if (isName(builder)) {
                val name = builder.getTokenText().toString()
                if (!isBooleanLiteral(name) && isSymbol(builder, OPEN_PARENTHESIS)) {
                    markCurrentToken(builder, PowerFxTokenTypes.FUNCTION_NAME)
                    parseDelimitedExpressions(builder, CLOSE_PARENTHESIS)
                } else {
                    builder.advanceLexer()
                }
                return true
            }
            if (isSymbol(builder, OPEN_PARENTHESIS)) {
                builder.advanceLexer()
                if (!isSymbol(builder, CLOSE_PARENTHESIS) && !builder.eof()) {
                    parseExpression(builder, 0)
                } else if (isSymbol(builder, CLOSE_PARENTHESIS)) {
                    builder.error("Expected an expression inside parentheses")
                }
                consumeClosingSymbol(builder, CLOSE_PARENTHESIS)
                return true
            }
            if (isSymbol(builder, OPEN_BRACE)) {
                parseInlineRecord(builder)
                return true
            }
            if (isSymbol(builder, OPEN_BRACKET)) {
                if (isDisambiguatedIdentifier(builder)) {
                    parseDisambiguatedIdentifier(builder)
                } else {
                    parseDelimitedExpressions(builder, CLOSE_BRACKET)
                }
                return true
            }
            if (isClosingSymbol(builder) || isSeparator(builder) || builder.eof()) {
                return false
            }

            builder.error("Expected a Power Fx expression")
            builder.advanceLexer()
            return false
        }

        private fun parseInlineRecord(builder: PsiBuilder) {
            builder.advanceLexer()
            while (!builder.eof() && !isSymbol(builder, CLOSE_BRACE)) {
                if (!isName(builder)) {
                    builder.error("Expected a field name in the record")
                    builder.advanceLexer()
                } else {
                    if (isSymbol(builder, ":")) {
                        markCurrentToken(builder, PowerFxTokenTypes.RECORD_FIELD_NAME)
                    } else {
                        builder.advanceLexer()
                    }
                }
                if (isSymbol(builder, ":")) {
                    builder.advanceLexer()
                    if (!parseExpression(builder, 0) && !builder.eof()) {
                        builder.error("Expected a field value in the record")
                        builder.advanceLexer()
                    }
                } else if (!builder.eof()) {
                    builder.error("Expected ':' after the record field name")
                    recoverToSeparator(builder, CLOSE_BRACE)
                }
                if (isSeparator(builder)) {
                    builder.advanceLexer()
                } else if (!builder.eof() && !isSymbol(builder, CLOSE_BRACE)) {
                    builder.error("Expected a record separator or '}'")
                    builder.advanceLexer()
                }
            }
            consumeClosingSymbol(builder, CLOSE_BRACE)
        }

        private fun parseDelimitedExpressions(builder: PsiBuilder, closingSymbol: String) {
            builder.advanceLexer()
            while (!builder.eof() && !isSymbol(builder, closingSymbol)) {
                if (!parseExpression(builder, 0)) {
                    if (builder.eof()) {
                        return
                    }
                    builder.error("Expected an expression in the list")
                    builder.advanceLexer()
                }
                if (isSeparator(builder)) {
                    builder.advanceLexer()
                } else if (!builder.eof() && !isSymbol(builder, closingSymbol)) {
                    builder.error("Expected a list separator or closing delimiter")
                    recoverToSeparator(builder, closingSymbol)
                    if (isSeparator(builder)) {
                        builder.advanceLexer()
                    }
                }
            }
            consumeClosingSymbol(builder, closingSymbol)
        }

        private fun consumeClosingSymbol(builder: PsiBuilder, closingSymbol: String) {
            if (isSymbol(builder, closingSymbol)) {
                builder.advanceLexer()
            } else {
                builder.error("Expected '" + closingSymbol + "'")
            }
        }

        private fun markCurrentToken(builder: PsiBuilder, elementType: IElementType) {
            val marker = builder.mark()
            builder.advanceLexer()
            marker.done(elementType)
        }

        private fun isDisambiguatedIdentifier(builder: PsiBuilder): Boolean {
            if (!isSymbol(builder, OPEN_BRACKET)) return false
            val marker = builder.mark()
            builder.advanceLexer()
            val result: Boolean = isSymbol(builder, "@")
            marker.rollbackTo()
            return result
        }

        private fun parseDisambiguatedIdentifier(builder: PsiBuilder) {
            builder.advanceLexer()
            builder.advanceLexer()
            if (isName(builder)) {
                builder.advanceLexer()
            } else {
                builder.error("Expected a disambiguated name")
            }
            consumeClosingSymbol(builder, CLOSE_BRACKET)
        }

        private fun recoverToSeparator(builder: PsiBuilder, closingSymbol: String) {
            while (!builder.eof() && !isSeparator(builder) && !isSymbol(builder, closingSymbol)) {
                builder.advanceLexer()
            }
        }

        private fun binaryPrecedence(builder: PsiBuilder): Int {
            if (isWord(builder, "Or") || isSymbol(builder, "||")) return 1
            if (isWord(builder, "And") || isSymbol(builder, "&&")) return 2
            if (isWord(builder, "in") || isWord(builder, "exactin") || isWord(builder, "As")
                || isSymbol(builder, "=") || isSymbol(builder, "<>") || isSymbol(builder, "<")
                || isSymbol(builder, "<=") || isSymbol(builder, ">") || isSymbol(builder, ">=")
            ) return 3
            if (isSymbol(builder, "&")) return 4
            if (isSymbol(builder, "+") || isSymbol(builder, "-")) return 5
            if (isSymbol(builder, "*") || isSymbol(builder, "/")) return 6
            if (isSymbol(builder, "^")) return 7
            return -1
        }

        private fun isName(builder: PsiBuilder): Boolean {
            val type = builder.getTokenType()
            if (type === PowerFxTokenTypes.IDENTIFIER || type === PowerFxTokenTypes.QUOTED_IDENTIFIER || type === PowerFxTokenTypes.FUNCTION) {
                return true
            }
            return type === PowerFxTokenTypes.KEYWORD
                    && (isWord(builder, "true") || isWord(builder, "false") || isWord(builder, "Self")
                    || isWord(builder, "Parent") || isWord(builder, "ThisItem") || isWord(builder, "ThisRecord"))
        }

        private fun isBooleanLiteral(name: String): Boolean {
            val normalized = name.lowercase()
            return normalized == "true" || normalized == "false"
        }

        private fun isWord(builder: PsiBuilder, word: String): Boolean {
            return builder.getTokenType() === PowerFxTokenTypes.KEYWORD
                    && word.equals(tokenText(builder), ignoreCase = true)
        }

        private fun isSymbol(builder: PsiBuilder, symbol: String): Boolean {
            val type = builder.getTokenType()
            return (type === PowerFxTokenTypes.OPERATOR || type === PowerFxTokenTypes.PUNCTUATION)
                    && symbol == tokenText(builder)
        }

        private fun isSeparator(builder: PsiBuilder): Boolean {
            return isSymbol(builder, ",") || isSymbol(builder, ";")
        }

        private fun isClosingSymbol(builder: PsiBuilder): Boolean {
            return isSymbol(builder, CLOSE_PARENTHESIS) || isSymbol(builder, CLOSE_BRACE)
                    || isSymbol(builder, CLOSE_BRACKET)
        }

        private fun tokenText(builder: PsiBuilder): String {
            return if (builder.getTokenText() == null) "" else PowerFxLexer.decodeEntities(
                builder.getTokenText().toString()
            )
        }
    }
}