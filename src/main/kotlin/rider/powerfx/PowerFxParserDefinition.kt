package rider.powerfx

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiParser
import com.intellij.lexer.Lexer
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet

class PowerFxParserDefinition : ParserDefinition {
    override fun createLexer(project: Project?): Lexer {
        return PowerFxLexer()
    }

    override fun createParser(project: Project?): PsiParser {
        return PowerFxParser()
    }

    override fun getFileNodeType(): IFileElementType {
        return FILE
    }

    override fun getWhitespaceTokens(): TokenSet {
        return TokenSet.create(TokenType.WHITE_SPACE)
    }

    override fun getCommentTokens(): TokenSet {
        return COMMENTS
    }

    override fun getStringLiteralElements(): TokenSet {
        return STRINGS
    }

    override fun createElement(node: ASTNode): PsiElement {
        return ASTWrapperPsiElement(node)
    }

    override fun createFile(viewProvider: FileViewProvider): PsiFile {
        return PowerFxFile(viewProvider)
    }

    companion object {
        private val FILE = IFileElementType(PowerFxLanguage.INSTANCE)
        private val COMMENTS = TokenSet.create(
            PowerFxTokenTypes.LINE_COMMENT,
            PowerFxTokenTypes.BLOCK_COMMENT
        )
        private val STRINGS = TokenSet.create(PowerFxTokenTypes.STRING, PowerFxTokenTypes.UNTERMINATED_STRING)
    }
}
