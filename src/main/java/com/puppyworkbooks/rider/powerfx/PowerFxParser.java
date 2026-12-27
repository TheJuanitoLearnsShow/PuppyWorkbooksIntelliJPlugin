package com.puppyworkbooks.rider.powerfx;

import com.intellij.lang.ASTNode;
import com.intellij.lang.PsiBuilder;
import com.intellij.lang.PsiParser;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public final class PowerFxParser implements PsiParser {
    private static final String OPEN_PARENTHESIS = "(";
    private static final String CLOSE_PARENTHESIS = ")";
    private static final String OPEN_BRACE = "{";
    private static final String CLOSE_BRACE = "}";
    private static final String OPEN_BRACKET = "[";
    private static final String CLOSE_BRACKET = "]";

    @Override
    public @NotNull ASTNode parse(@NotNull IElementType root, @NotNull PsiBuilder builder) {
        PsiBuilder.Marker file = builder.mark();
        while (!builder.eof()) {
            if (isSymbol(builder, ";")) {
                builder.advanceLexer();
                continue;
            }
            if (!parseExpression(builder, 0) && !builder.eof()) {
                builder.error("Expected a Power Fx expression");
                builder.advanceLexer();
            }
            if (!builder.eof() && !isSymbol(builder, ";")) {
                builder.error("Expected an operator or expression separator");
                builder.advanceLexer();
            }
        }
        file.done(root);
        return builder.getTreeBuilt();
    }

    private static boolean parseExpression(PsiBuilder builder, int minimumPrecedence) {
        if (!parseUnary(builder)) {
            return false;
        }

        while (!builder.eof()) {
            if (isDisambiguatedIdentifier(builder)) {
                parseDisambiguatedIdentifier(builder);
                continue;
            }
            if (isSymbol(builder, "%")) {
                builder.advanceLexer();
                continue;
            }
            if (isSymbol(builder, ".") || isSymbol(builder, "!")) {
                builder.advanceLexer();
                if (isName(builder)) {
                    builder.advanceLexer();
                    if (isSymbol(builder, OPEN_PARENTHESIS)) {
                        parseDelimitedExpressions(builder, CLOSE_PARENTHESIS);
                    }
                } else if (!builder.eof()) {
                    builder.error("Expected a name after the reference operator");
                }
                continue;
            }

            int precedence = binaryPrecedence(builder);
            if (precedence < minimumPrecedence) {
                break;
            }
            boolean rightAssociative = isSymbol(builder, "^");
            builder.advanceLexer();
            if (!parseExpression(builder, rightAssociative ? precedence : precedence + 1)) {
                builder.error("Expected an expression after the operator");
                break;
            }
        }
        return true;
    }

    private static boolean parseUnary(PsiBuilder builder) {
        if (isSymbol(builder, "!") || isSymbol(builder, "+") || isSymbol(builder, "-")
                || isWord(builder, "Not")) {
            builder.advanceLexer();
            return parseUnary(builder);
        }
        return parsePrimary(builder);
    }

    private static boolean parsePrimary(PsiBuilder builder) {
        IElementType tokenType = builder.getTokenType();
        if (tokenType == PowerFxTokenTypes.UNTERMINATED_STRING || tokenType == PowerFxTokenTypes.UNTERMINATED_IDENTIFIER) {
            builder.error(tokenType == PowerFxTokenTypes.UNTERMINATED_STRING
                    ? "Unterminated text literal" : "Unterminated quoted identifier");
            builder.advanceLexer();
            return true;
        }
        if (tokenType == PowerFxTokenTypes.NUMBER || tokenType == PowerFxTokenTypes.STRING) {
            builder.advanceLexer();
            return true;
        }
        if (isName(builder)) {
            String name = builder.getTokenText().toString();
            builder.advanceLexer();
            if (!isBooleanLiteral(name) && isSymbol(builder, OPEN_PARENTHESIS)) {
                parseDelimitedExpressions(builder, CLOSE_PARENTHESIS);
            }
            return true;
        }
        if (isSymbol(builder, OPEN_PARENTHESIS)) {
            builder.advanceLexer();
            if (!isSymbol(builder, CLOSE_PARENTHESIS) && !builder.eof()) {
                parseExpression(builder, 0);
            } else if (isSymbol(builder, CLOSE_PARENTHESIS)) {
                builder.error("Expected an expression inside parentheses");
            }
            consumeClosingSymbol(builder, CLOSE_PARENTHESIS);
            return true;
        }
        if (isSymbol(builder, OPEN_BRACE)) {
            parseInlineRecord(builder);
            return true;
        }
        if (isSymbol(builder, OPEN_BRACKET)) {
            if (isDisambiguatedIdentifier(builder)) {
                parseDisambiguatedIdentifier(builder);
            } else {
                parseDelimitedExpressions(builder, CLOSE_BRACKET);
            }
            return true;
        }
        if (isClosingSymbol(builder) || isSeparator(builder) || builder.eof()) {
            return false;
        }

        builder.error("Expected a Power Fx expression");
        builder.advanceLexer();
        return false;
    }

    private static void parseInlineRecord(PsiBuilder builder) {
        builder.advanceLexer();
        while (!builder.eof() && !isSymbol(builder, CLOSE_BRACE)) {
            if (!isName(builder)) {
                builder.error("Expected a field name in the record");
                builder.advanceLexer();
            } else {
                builder.advanceLexer();
            }
            if (isSymbol(builder, ":")) {
                builder.advanceLexer();
                if (!parseExpression(builder, 0) && !builder.eof()) {
                    builder.error("Expected a field value in the record");
                    builder.advanceLexer();
                }
            } else if (!builder.eof()) {
                builder.error("Expected ':' after the record field name");
                recoverToSeparator(builder, CLOSE_BRACE);
            }
            if (isSeparator(builder)) {
                builder.advanceLexer();
            } else if (!builder.eof() && !isSymbol(builder, CLOSE_BRACE)) {
                builder.error("Expected a record separator or '}'");
                builder.advanceLexer();
            }
        }
        consumeClosingSymbol(builder, CLOSE_BRACE);
    }

    private static void parseDelimitedExpressions(PsiBuilder builder, String closingSymbol) {
        builder.advanceLexer();
        while (!builder.eof() && !isSymbol(builder, closingSymbol)) {
            if (!parseExpression(builder, 0)) {
                if (builder.eof()) {
                    return;
                }
                builder.error("Expected an expression in the list");
                builder.advanceLexer();
            }
            if (isSeparator(builder)) {
                builder.advanceLexer();
            } else if (!builder.eof() && !isSymbol(builder, closingSymbol)) {
                builder.error("Expected a list separator or closing delimiter");
                recoverToSeparator(builder, closingSymbol);
                if (isSeparator(builder)) {
                    builder.advanceLexer();
                }
            }
        }
        consumeClosingSymbol(builder, closingSymbol);
    }

    private static void consumeClosingSymbol(PsiBuilder builder, String closingSymbol) {
        if (isSymbol(builder, closingSymbol)) {
            builder.advanceLexer();
        } else {
            builder.error("Expected '" + closingSymbol + "'");
        }
    }

    private static boolean isDisambiguatedIdentifier(PsiBuilder builder) {
        if (!isSymbol(builder, OPEN_BRACKET)) return false;
        PsiBuilder.Marker marker = builder.mark();
        builder.advanceLexer();
        boolean result = isSymbol(builder, "@");
        marker.rollbackTo();
        return result;
    }

    private static void parseDisambiguatedIdentifier(PsiBuilder builder) {
        builder.advanceLexer();
        builder.advanceLexer();
        if (isName(builder)) {
            builder.advanceLexer();
        } else {
            builder.error("Expected a disambiguated name");
        }
        consumeClosingSymbol(builder, CLOSE_BRACKET);
    }

    private static void recoverToSeparator(PsiBuilder builder, String closingSymbol) {
        while (!builder.eof() && !isSeparator(builder) && !isSymbol(builder, closingSymbol)) {
            builder.advanceLexer();
        }
    }

    private static int binaryPrecedence(PsiBuilder builder) {
        if (isWord(builder, "Or") || isSymbol(builder, "||")) return 1;
        if (isWord(builder, "And") || isSymbol(builder, "&&")) return 2;
        if (isWord(builder, "in") || isWord(builder, "exactin") || isWord(builder, "As")
                || isSymbol(builder, "=") || isSymbol(builder, "<>") || isSymbol(builder, "<")
                || isSymbol(builder, "<=") || isSymbol(builder, ">") || isSymbol(builder, ">=")) return 3;
        if (isSymbol(builder, "&")) return 4;
        if (isSymbol(builder, "+") || isSymbol(builder, "-")) return 5;
        if (isSymbol(builder, "*") || isSymbol(builder, "/")) return 6;
        if (isSymbol(builder, "^")) return 7;
        return -1;
    }

    private static boolean isName(PsiBuilder builder) {
        IElementType type = builder.getTokenType();
        if (type == PowerFxTokenTypes.IDENTIFIER || type == PowerFxTokenTypes.QUOTED_IDENTIFIER
                || type == PowerFxTokenTypes.FUNCTION) {
            return true;
        }
        return type == PowerFxTokenTypes.KEYWORD
                && (isWord(builder, "true") || isWord(builder, "false") || isWord(builder, "Self")
                || isWord(builder, "Parent") || isWord(builder, "ThisItem") || isWord(builder, "ThisRecord"));
    }

    private static boolean isBooleanLiteral(String name) {
        String normalized = name.toLowerCase(Locale.ROOT);
        return normalized.equals("true") || normalized.equals("false");
    }

    private static boolean isWord(PsiBuilder builder, String word) {
        return builder.getTokenType() == PowerFxTokenTypes.KEYWORD
                && word.equalsIgnoreCase(tokenText(builder));
    }

    private static boolean isSymbol(PsiBuilder builder, String symbol) {
        IElementType type = builder.getTokenType();
        return (type == PowerFxTokenTypes.OPERATOR || type == PowerFxTokenTypes.PUNCTUATION)
                && symbol.equals(tokenText(builder));
    }

    private static boolean isSeparator(PsiBuilder builder) {
        return isSymbol(builder, ",") || isSymbol(builder, ";");
    }

    private static boolean isClosingSymbol(PsiBuilder builder) {
        return isSymbol(builder, CLOSE_PARENTHESIS) || isSymbol(builder, CLOSE_BRACE)
                || isSymbol(builder, CLOSE_BRACKET);
    }

    private static String tokenText(PsiBuilder builder) {
        return builder.getTokenText() == null ? "" : PowerFxLexer.decodeEntities(builder.getTokenText().toString());
    }
}