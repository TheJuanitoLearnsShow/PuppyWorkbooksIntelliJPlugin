package com.puppyworkbooks.rider.powerfx;

import com.intellij.psi.tree.IElementType;

public final class PowerFxTokenTypes {
    public static final IElementType IDENTIFIER = new IElementType("POWERFX_IDENTIFIER", PowerFxLanguage.INSTANCE);
    public static final IElementType QUOTED_IDENTIFIER = new IElementType("POWERFX_QUOTED_IDENTIFIER", PowerFxLanguage.INSTANCE);
    public static final IElementType UNTERMINATED_IDENTIFIER = new IElementType("POWERFX_UNTERMINATED_IDENTIFIER", PowerFxLanguage.INSTANCE);
    public static final IElementType FUNCTION = new IElementType("POWERFX_FUNCTION", PowerFxLanguage.INSTANCE);
    public static final IElementType KEYWORD = new IElementType("POWERFX_KEYWORD", PowerFxLanguage.INSTANCE);
    public static final IElementType NUMBER = new IElementType("POWERFX_NUMBER", PowerFxLanguage.INSTANCE);
    public static final IElementType STRING = new IElementType("POWERFX_STRING", PowerFxLanguage.INSTANCE);
    public static final IElementType UNTERMINATED_STRING = new IElementType("POWERFX_UNTERMINATED_STRING", PowerFxLanguage.INSTANCE);
    public static final IElementType LINE_COMMENT = new IElementType("POWERFX_LINE_COMMENT", PowerFxLanguage.INSTANCE);
    public static final IElementType BLOCK_COMMENT = new IElementType("POWERFX_BLOCK_COMMENT", PowerFxLanguage.INSTANCE);
    public static final IElementType OPERATOR = new IElementType("POWERFX_OPERATOR", PowerFxLanguage.INSTANCE);
    public static final IElementType PUNCTUATION = new IElementType("POWERFX_PUNCTUATION", PowerFxLanguage.INSTANCE);

    private PowerFxTokenTypes() {
    }
}
