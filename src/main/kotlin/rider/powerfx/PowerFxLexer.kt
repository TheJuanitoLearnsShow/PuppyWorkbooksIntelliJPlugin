package com.puppyworkbooks.rider.powerfx;

import com.intellij.lexer.LexerBase;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.Nullable;

import static com.puppyworkbooks.rider.powerfx.PowerFxTokenTypes.BLOCK_COMMENT;
import static com.puppyworkbooks.rider.powerfx.PowerFxTokenTypes.FUNCTION;
import static com.puppyworkbooks.rider.powerfx.PowerFxTokenTypes.IDENTIFIER;
import static com.puppyworkbooks.rider.powerfx.PowerFxTokenTypes.KEYWORD;
import static com.puppyworkbooks.rider.powerfx.PowerFxTokenTypes.LINE_COMMENT;
import static com.puppyworkbooks.rider.powerfx.PowerFxTokenTypes.NUMBER;
import static com.puppyworkbooks.rider.powerfx.PowerFxTokenTypes.OPERATOR;
import static com.puppyworkbooks.rider.powerfx.PowerFxTokenTypes.PUNCTUATION;
import static com.puppyworkbooks.rider.powerfx.PowerFxTokenTypes.STRING;

public final class PowerFxLexer extends LexerBase {
    public static final String XML_TEXT_PREFIX = "/* PowerFx XML text */";
    private static final String[] KEYWORDS = {
            "As", "false", "in", "exactin", "Not", "Or", "Self", "Parent", "ThisItem", "ThisRecord", "true", "And"
    };

    private CharSequence buffer = "";
    private CharSequence sourceBuffer = "";
    private int sourceEndOffset;
    private int[] sourceOffsets = new int[0];
    private int endOffset;
    private int tokenStart;
    private int tokenEnd;
    private IElementType tokenType;

    @Override
    public void start(CharSequence buffer, int startOffset, int endOffset, int initialState) {
        sourceBuffer = buffer;
        sourceEndOffset = endOffset;
        boolean decodeXml = buffer.length() >= XML_TEXT_PREFIX.length()
                && buffer.subSequence(0, XML_TEXT_PREFIX.length()).toString().equals(XML_TEXT_PREFIX);
        StringBuilder decoded = new StringBuilder();
        int[] offsets = new int[endOffset - startOffset + 1];
        int sourceOffset = startOffset;
        offsets[0] = sourceOffset;
        while (sourceOffset < endOffset) {
            int entityEnd = decodeXml ? entityEnd(buffer, sourceOffset, endOffset) : -1;
            int entity = entityEnd < 0 ? -1 : entityValue(buffer.subSequence(sourceOffset, entityEnd).toString());
            if (entity >= 0) {
                decoded.append((char) entity);
                sourceOffset = entityEnd;
            } else {
                decoded.append(buffer.charAt(sourceOffset++));
            }
            offsets[decoded.length()] = sourceOffset;
        }
        this.buffer = decoded;
        sourceOffsets = offsets;
        this.endOffset = decoded.length();
        tokenStart = 0;
        locateToken();
    }

    @Override
    public int getState() {
        return 0;
    }

    @Override
    public int getTokenStart() {
        return sourceOffsets[tokenStart];
    }

    @Override
    public int getTokenEnd() {
        return sourceOffsets[tokenEnd];
    }

    @Override
    public @Nullable IElementType getTokenType() {
        return tokenType;
    }

    @Override
    public void advance() {
        tokenStart = tokenEnd;
        locateToken();
    }

    @Override
    public CharSequence getBufferSequence() {
        return sourceBuffer;
    }

    @Override
    public int getBufferEnd() {
        return sourceEndOffset;
    }

    static String decodeEntities(String text) {
        StringBuilder decoded = new StringBuilder();
        for (int offset = 0; offset < text.length();) {
            int end = entityEnd(text, offset, text.length());
            int value = end < 0 ? -1 : entityValue(text.substring(offset, end));
            if (value >= 0) {
                decoded.append((char) value);
                offset = end;
            } else {
                decoded.append(text.charAt(offset++));
            }
        }
        return decoded.toString();
    }

    private static int entityEnd(CharSequence text, int start, int end) {
        if (text.charAt(start) != '&') return -1;
        for (int i = start + 1; i < end && i - start <= 12; i++) {
            if (text.charAt(i) == ';') return i + 1;
            if (!Character.isLetterOrDigit(text.charAt(i)) && text.charAt(i) != '#') return -1;
        }
        return -1;
    }

    private static int entityValue(String entity) {
        switch (entity) {
            case "&lt;": return '<';
            case "&gt;": return '>';
            case "&amp;": return '&';
            case "&quot;": return '"';
            case "&apos;": return '\'';
            default:
                if (!entity.startsWith("&#")) return -1;
                try {
                    boolean hex = entity.startsWith("&#x") || entity.startsWith("&#X");
                    int value = Integer.parseInt(entity.substring(hex ? 3 : 2, entity.length() - 1), hex ? 16 : 10);
                    return value > 0 && value <= Character.MAX_VALUE && !Character.isSurrogate((char) value) ? value : -1;
                } catch (NumberFormatException ignored) {
                    return -1;
                }
        }
    }

    private void locateToken() {
        if (tokenStart >= endOffset) {
            tokenType = null;
            tokenEnd = endOffset;
            return;
        }

        char current = buffer.charAt(tokenStart);
        if (Character.isWhitespace(current)) {
            tokenEnd = tokenStart + 1;
            while (tokenEnd < endOffset && Character.isWhitespace(buffer.charAt(tokenEnd))) {
                tokenEnd++;
            }
            tokenType = TokenType.WHITE_SPACE;
        } else if (current == '/' && tokenStart + 1 < endOffset && buffer.charAt(tokenStart + 1) == '/') {
            tokenEnd = tokenStart + 2;
            while (tokenEnd < endOffset && buffer.charAt(tokenEnd) != '\n' && buffer.charAt(tokenEnd) != '\r') {
                tokenEnd++;
            }
            tokenType = LINE_COMMENT;
        } else if (current == '/' && tokenStart + 1 < endOffset && buffer.charAt(tokenStart + 1) == '*') {
            tokenEnd = tokenStart + 2;
            while (tokenEnd + 1 < endOffset && !(buffer.charAt(tokenEnd) == '*' && buffer.charAt(tokenEnd + 1) == '/')) {
                tokenEnd++;
            }
            tokenEnd = Math.min(endOffset, tokenEnd + 2);
            tokenType = BLOCK_COMMENT;
        } else if (current == '"') {
            lexString();
        } else if (current == '\'') {
            lexQuotedIdentifier();
        } else if (Character.isDigit(current)
                || current == '.' && tokenStart + 1 < endOffset && Character.isDigit(buffer.charAt(tokenStart + 1))) {
            lexNumber();
        } else if (isIdentifierStart(current)) {
            lexIdentifier();
        } else if (isOperator(current)) {
            lexOperator();
        } else if (isPunctuation(current)) {
            tokenEnd = tokenStart + 1;
            tokenType = PUNCTUATION;
        } else {
            tokenEnd = tokenStart + 1;
            tokenType = TokenType.BAD_CHARACTER;
        }
    }

    private void lexString() {
        tokenEnd = tokenStart + 1;
        boolean terminated = false;
        while (tokenEnd < endOffset) {
            if (buffer.charAt(tokenEnd++) == '"') {
                if (tokenEnd < endOffset && buffer.charAt(tokenEnd) == '"') {
                    tokenEnd++;
                } else {
                    terminated = true;
                    break;
                }
            }
        }
        tokenType = terminated ? STRING : PowerFxTokenTypes.UNTERMINATED_STRING;
    }

    private void lexQuotedIdentifier() {
        tokenEnd = tokenStart + 1;
        boolean terminated = false;
        while (tokenEnd < endOffset) {
            if (buffer.charAt(tokenEnd++) == '\'') {
                if (tokenEnd < endOffset && buffer.charAt(tokenEnd) == '\'') {
                    tokenEnd++;
                } else {
                    terminated = true;
                    break;
                }
            }
        }
        tokenType = terminated ? PowerFxTokenTypes.QUOTED_IDENTIFIER : PowerFxTokenTypes.UNTERMINATED_IDENTIFIER;
    }

    private void lexNumber() {
        tokenEnd = tokenStart;
        while (tokenEnd < endOffset && Character.isDigit(buffer.charAt(tokenEnd))) {
            tokenEnd++;
        }
        if (tokenEnd < endOffset && buffer.charAt(tokenEnd) == '.') {
            tokenEnd++;
            while (tokenEnd < endOffset && Character.isDigit(buffer.charAt(tokenEnd))) {
                tokenEnd++;
            }
        }
        if (tokenEnd < endOffset && (buffer.charAt(tokenEnd) == 'e' || buffer.charAt(tokenEnd) == 'E')) {
            int exponentEnd = tokenEnd + 1;
            if (exponentEnd < endOffset && (buffer.charAt(exponentEnd) == '+' || buffer.charAt(exponentEnd) == '-')) {
                exponentEnd++;
            }
            int digitsStart = exponentEnd;
            while (exponentEnd < endOffset && Character.isDigit(buffer.charAt(exponentEnd))) {
                exponentEnd++;
            }
            if (exponentEnd > digitsStart) {
                tokenEnd = exponentEnd;
            }
        }
        tokenType = NUMBER;
    }

    private void lexIdentifier() {
        tokenEnd = tokenStart + 1;
        while (tokenEnd < endOffset && isIdentifierPart(buffer.charAt(tokenEnd))) {
            tokenEnd++;
        }
        String word = buffer.subSequence(tokenStart, tokenEnd).toString();
        if (PowerFxCatalog.find(word) != null && isFunctionCall(tokenEnd)) {
            tokenType = FUNCTION;
        } else if (isKeyword(word)) {
            tokenType = KEYWORD;
        } else {
            tokenType = IDENTIFIER;
        }
    }

    private void lexOperator() {
        tokenEnd = tokenStart + 1;
        if (tokenEnd < endOffset) {
            char next = buffer.charAt(tokenEnd);
            if ((buffer.charAt(tokenStart) == '<' && (next == '=' || next == '>'))
                    || (buffer.charAt(tokenStart) == '>' && next == '=')
                    || (buffer.charAt(tokenStart) == '&' && next == '&')
                    || (buffer.charAt(tokenStart) == '|' && next == '|')
                    || (buffer.charAt(tokenStart) == ':' && next == '=')) {
                tokenEnd++;
            }
        }
        tokenType = OPERATOR;
    }

    private boolean isFunctionCall(int offset) {
        while (offset < endOffset && Character.isWhitespace(buffer.charAt(offset))) {
            offset++;
        }
        return offset < endOffset && buffer.charAt(offset) == '(';
    }

    private static boolean isKeyword(String word) {
        for (String keyword : KEYWORDS) {
            if (keyword.equalsIgnoreCase(word)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isIdentifierStart(char value) {
        return Character.isLetter(value) || value == '_';
    }

    private static boolean isIdentifierPart(char value) {
        int type = Character.getType(value);
        return Character.isLetterOrDigit(value) || value == '_' || type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK || type == Character.CONNECTOR_PUNCTUATION
                || type == Character.FORMAT;
    }

    private static boolean isOperator(char value) {
        return "+-*/^=&|<>!%".indexOf(value) >= 0;
    }

    private static boolean isPunctuation(char value) {
        return "()[]{},.;:@".indexOf(value) >= 0;
    }
}
