package rider.powerfx

import com.intellij.psi.tree.IElementType

object PowerFxTokenTypes {
    @JvmField
    val IDENTIFIER: IElementType = IElementType("POWERFX_IDENTIFIER", PowerFxLanguage)
    @JvmField
    val QUOTED_IDENTIFIER: IElementType = IElementType("POWERFX_QUOTED_IDENTIFIER", PowerFxLanguage)
    val UNTERMINATED_IDENTIFIER: IElementType =
        IElementType("POWERFX_UNTERMINATED_IDENTIFIER", PowerFxLanguage)
    @JvmField
    val FUNCTION: IElementType = IElementType("POWERFX_FUNCTION", PowerFxLanguage)
    val FUNCTION_NAME: IElementType = IElementType("POWERFX_FUNCTION_NAME", PowerFxLanguage)
    val RECORD_FIELD_NAME: IElementType = IElementType("POWERFX_RECORD_FIELD_NAME", PowerFxLanguage)
    @JvmField
    val KEYWORD: IElementType = IElementType("POWERFX_KEYWORD", PowerFxLanguage)
    val NUMBER: IElementType = IElementType("POWERFX_NUMBER", PowerFxLanguage)
    @JvmField
    val STRING: IElementType = IElementType("POWERFX_STRING", PowerFxLanguage)
    @JvmField
    val UNTERMINATED_STRING: IElementType = IElementType("POWERFX_UNTERMINATED_STRING", PowerFxLanguage)
    @JvmField
    val LINE_COMMENT: IElementType = IElementType("POWERFX_LINE_COMMENT", PowerFxLanguage)
    val BLOCK_COMMENT: IElementType = IElementType("POWERFX_BLOCK_COMMENT", PowerFxLanguage)
    @JvmField
    val OPERATOR: IElementType = IElementType("POWERFX_OPERATOR", PowerFxLanguage)
    val PUNCTUATION: IElementType = IElementType("POWERFX_PUNCTUATION", PowerFxLanguage)
}
