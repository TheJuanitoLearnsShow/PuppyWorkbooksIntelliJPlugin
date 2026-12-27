package rider.powerfx

import com.intellij.psi.tree.IElementType

object PowerFxTokenTypes {
    @JvmField
    val IDENTIFIER: IElementType = IElementType("POWERFX_IDENTIFIER", PowerFxLanguage.INSTANCE)
    @JvmField
    val QUOTED_IDENTIFIER: IElementType = IElementType("POWERFX_QUOTED_IDENTIFIER", PowerFxLanguage.INSTANCE)
    val UNTERMINATED_IDENTIFIER: IElementType =
        IElementType("POWERFX_UNTERMINATED_IDENTIFIER", PowerFxLanguage.INSTANCE)
    @JvmField
    val FUNCTION: IElementType = IElementType("POWERFX_FUNCTION", PowerFxLanguage.INSTANCE)
    @JvmField
    val KEYWORD: IElementType = IElementType("POWERFX_KEYWORD", PowerFxLanguage.INSTANCE)
    val NUMBER: IElementType = IElementType("POWERFX_NUMBER", PowerFxLanguage.INSTANCE)
    @JvmField
    val STRING: IElementType = IElementType("POWERFX_STRING", PowerFxLanguage.INSTANCE)
    @JvmField
    val UNTERMINATED_STRING: IElementType = IElementType("POWERFX_UNTERMINATED_STRING", PowerFxLanguage.INSTANCE)
    @JvmField
    val LINE_COMMENT: IElementType = IElementType("POWERFX_LINE_COMMENT", PowerFxLanguage.INSTANCE)
    val BLOCK_COMMENT: IElementType = IElementType("POWERFX_BLOCK_COMMENT", PowerFxLanguage.INSTANCE)
    @JvmField
    val OPERATOR: IElementType = IElementType("POWERFX_OPERATOR", PowerFxLanguage.INSTANCE)
    val PUNCTUATION: IElementType = IElementType("POWERFX_PUNCTUATION", PowerFxLanguage.INSTANCE)
}
