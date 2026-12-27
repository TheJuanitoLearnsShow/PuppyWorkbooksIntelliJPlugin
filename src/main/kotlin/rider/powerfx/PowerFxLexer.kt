package rider.powerfx

import com.intellij.lexer.LexerBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import kotlin.math.min

class PowerFxLexer : LexerBase() {
    private var buffer: CharSequence = ""
    private var sourceBuffer: CharSequence = ""
    private var sourceEndOffset = 0
    private var sourceOffsets = IntArray(0)
    private var endOffset = 0
    private var tokenStart = 0
    private var tokenEnd = 0
    private var tokenType: IElementType? = null

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        sourceBuffer = buffer
        sourceEndOffset = endOffset
        val decodeXml = buffer.length >= XML_TEXT_PREFIX.length
                && buffer.subSequence(0, XML_TEXT_PREFIX.length).toString() == XML_TEXT_PREFIX
        val decoded = StringBuilder()
        val offsets = IntArray(endOffset - startOffset + 1)
        var sourceOffset = startOffset
        offsets[0] = sourceOffset
        while (sourceOffset < endOffset) {
            val entityEnd = if (decodeXml) entityEnd(buffer, sourceOffset, endOffset) else -1
            val entity = if (entityEnd < 0) -1 else entityValue(buffer.subSequence(sourceOffset, entityEnd).toString())
            if (entity >= 0) {
                decoded.append(entity.toChar())
                sourceOffset = entityEnd
            } else {
                decoded.append(buffer.get(sourceOffset++))
            }
            offsets[decoded.length] = sourceOffset
        }
        this.buffer = decoded
        sourceOffsets = offsets
        this.endOffset = decoded.length
        tokenStart = 0
        locateToken()
    }

    override fun getState(): Int {
        return 0
    }

    override fun getTokenStart(): Int {
        return sourceOffsets[tokenStart]
    }

    override fun getTokenEnd(): Int {
        return sourceOffsets[tokenEnd]
    }

    override fun getTokenType(): IElementType? {
        return tokenType
    }

    override fun advance() {
        tokenStart = tokenEnd
        locateToken()
    }

    override fun getBufferSequence(): CharSequence {
        return sourceBuffer
    }

    override fun getBufferEnd(): Int {
        return sourceEndOffset
    }

    private fun locateToken() {
        if (tokenStart >= endOffset) {
            tokenType = null
            tokenEnd = endOffset
            return
        }

        val current = buffer.get(tokenStart)
        if (Character.isWhitespace(current)) {
            tokenEnd = tokenStart + 1
            while (tokenEnd < endOffset && Character.isWhitespace(buffer.get(tokenEnd))) {
                tokenEnd++
            }
            tokenType = TokenType.WHITE_SPACE
        } else if (current == '/' && tokenStart + 1 < endOffset && buffer.get(tokenStart + 1) == '/') {
            tokenEnd = tokenStart + 2
            while (tokenEnd < endOffset && buffer.get(tokenEnd) != '\n' && buffer.get(tokenEnd) != '\r') {
                tokenEnd++
            }
            tokenType = PowerFxTokenTypes.LINE_COMMENT
        } else if (current == '/' && tokenStart + 1 < endOffset && buffer.get(tokenStart + 1) == '*') {
            tokenEnd = tokenStart + 2
            while (tokenEnd + 1 < endOffset && !(buffer.get(tokenEnd) == '*' && buffer.get(tokenEnd + 1) == '/')) {
                tokenEnd++
            }
            tokenEnd = min(endOffset, tokenEnd + 2)
            tokenType = PowerFxTokenTypes.BLOCK_COMMENT
        } else if (current == '"') {
            lexString()
        } else if (current == '\'') {
            lexQuotedIdentifier()
        } else if (Character.isDigit(current)
            || current == '.' && tokenStart + 1 < endOffset && Character.isDigit(buffer.get(tokenStart + 1))
        ) {
            lexNumber()
        } else if (isIdentifierStart(current)) {
            lexIdentifier()
        } else if (isOperator(current)) {
            lexOperator()
        } else if (isPunctuation(current)) {
            tokenEnd = tokenStart + 1
            tokenType = PowerFxTokenTypes.PUNCTUATION
        } else {
            tokenEnd = tokenStart + 1
            tokenType = TokenType.BAD_CHARACTER
        }
    }

    private fun lexString() {
        tokenEnd = tokenStart + 1
        var terminated = false
        while (tokenEnd < endOffset) {
            if (buffer.get(tokenEnd++) == '"') {
                if (tokenEnd < endOffset && buffer.get(tokenEnd) == '"') {
                    tokenEnd++
                } else {
                    terminated = true
                    break
                }
            }
        }
        tokenType = if (terminated) PowerFxTokenTypes.STRING else PowerFxTokenTypes.UNTERMINATED_STRING
    }

    private fun lexQuotedIdentifier() {
        tokenEnd = tokenStart + 1
        var terminated = false
        while (tokenEnd < endOffset) {
            if (buffer.get(tokenEnd++) == '\'') {
                if (tokenEnd < endOffset && buffer.get(tokenEnd) == '\'') {
                    tokenEnd++
                } else {
                    terminated = true
                    break
                }
            }
        }
        tokenType = if (terminated) PowerFxTokenTypes.QUOTED_IDENTIFIER else PowerFxTokenTypes.UNTERMINATED_IDENTIFIER
    }

    private fun lexNumber() {
        tokenEnd = tokenStart
        while (tokenEnd < endOffset && Character.isDigit(buffer.get(tokenEnd))) {
            tokenEnd++
        }
        if (tokenEnd < endOffset && buffer.get(tokenEnd) == '.') {
            tokenEnd++
            while (tokenEnd < endOffset && Character.isDigit(buffer.get(tokenEnd))) {
                tokenEnd++
            }
        }
        if (tokenEnd < endOffset && (buffer.get(tokenEnd) == 'e' || buffer.get(tokenEnd) == 'E')) {
            var exponentEnd = tokenEnd + 1
            if (exponentEnd < endOffset && (buffer.get(exponentEnd) == '+' || buffer.get(exponentEnd) == '-')) {
                exponentEnd++
            }
            val digitsStart = exponentEnd
            while (exponentEnd < endOffset && Character.isDigit(buffer.get(exponentEnd))) {
                exponentEnd++
            }
            if (exponentEnd > digitsStart) {
                tokenEnd = exponentEnd
            }
        }
        tokenType = PowerFxTokenTypes.NUMBER
    }

    private fun lexIdentifier() {
        tokenEnd = tokenStart + 1
        while (tokenEnd < endOffset && isIdentifierPart(buffer.get(tokenEnd))) {
            tokenEnd++
        }
        val word = buffer.subSequence(tokenStart, tokenEnd).toString()
        if (PowerFxCatalog.find(word) != null && isFunctionCall(tokenEnd)) {
            tokenType = PowerFxTokenTypes.FUNCTION
        } else if (isKeyword(word)) {
            tokenType = PowerFxTokenTypes.KEYWORD
        } else {
            tokenType = PowerFxTokenTypes.IDENTIFIER
        }
    }

    private fun lexOperator() {
        tokenEnd = tokenStart + 1
        if (tokenEnd < endOffset) {
            val next = buffer.get(tokenEnd)
            if ((buffer.get(tokenStart) == '<' && (next == '=' || next == '>'))
                || (buffer.get(tokenStart) == '>' && next == '=')
                || (buffer.get(tokenStart) == '&' && next == '&')
                || (buffer.get(tokenStart) == '|' && next == '|')
                || (buffer.get(tokenStart) == ':' && next == '=')
            ) {
                tokenEnd++
            }
        }
        tokenType = PowerFxTokenTypes.OPERATOR
    }

    private fun isFunctionCall(offset: Int): Boolean {
        var offset = offset
        while (offset < endOffset && Character.isWhitespace(buffer.get(offset))) {
            offset++
        }
        return offset < endOffset && buffer.get(offset) == '('
    }

    companion object {
        const val XML_TEXT_PREFIX: String = "/* PowerFx XML text */"
        private val KEYWORDS = arrayOf<String?>(
            "As", "false", "in", "exactin", "Not", "Or", "Self", "Parent", "ThisItem", "ThisRecord", "true", "And"
        )

        fun decodeEntities(text: String): String {
            val decoded = StringBuilder()
            var offset = 0
            while (offset < text.length) {
                val end: Int = entityEnd(text, offset, text.length)
                val value = if (end < 0) -1 else entityValue(text.substring(offset, end))
                if (value >= 0) {
                    decoded.append(value.toChar())
                    offset = end
                } else {
                    decoded.append(text.get(offset++))
                }
            }
            return decoded.toString()
        }

        private fun entityEnd(text: CharSequence, start: Int, end: Int): Int {
            if (text.get(start) != '&') return -1
            var i = start + 1
            while (i < end && i - start <= 12) {
                if (text.get(i) == ';') return i + 1
                if (!Character.isLetterOrDigit(text.get(i)) && text.get(i) != '#') return -1
                i++
            }
            return -1
        }

        private fun entityValue(entity: String): Int {
            when (entity) {
                "&lt;" -> return '<'.code
                "&gt;" -> return '>'.code
                "&amp;" -> return '&'.code
                "&quot;" -> return '"'.code
                "&apos;" -> return '\''.code
                else -> {
                    if (!entity.startsWith("&#")) return -1
                    try {
                        val hex = entity.startsWith("&#x") || entity.startsWith("&#X")
                        val value = entity.substring(if (hex) 3 else 2, entity.length - 1).toInt(if (hex) 16 else 10)
                        return if (value > 0 && value <= Character.MAX_VALUE.code && !Character.isSurrogate(value.toChar())) value else -1
                    } catch (ignored: NumberFormatException) {
                        return -1
                    }
                }
            }
        }

        private fun isKeyword(word: String): Boolean {
            for (keyword in KEYWORDS) {
                if (keyword.equals(word, ignoreCase = true)) {
                    return true
                }
            }
            return false
        }

        private fun isIdentifierStart(value: Char): Boolean {
            return Character.isLetter(value) || value == '_'
        }

        private fun isIdentifierPart(value: Char): Boolean {
            val type = Character.getType(value)
            return Character.isLetterOrDigit(value) || value == '_' || type == Character.NON_SPACING_MARK.toInt() || type == Character.COMBINING_SPACING_MARK.toInt() || type == Character.CONNECTOR_PUNCTUATION.toInt() || type == Character.FORMAT.toInt()
        }

        private fun isOperator(value: Char): Boolean {
            return "+-*/^=&|<>!%".indexOf(value) >= 0
        }

        private fun isPunctuation(value: Char): Boolean {
            return "()[]{},.;:@".indexOf(value) >= 0
        }
    }
}
