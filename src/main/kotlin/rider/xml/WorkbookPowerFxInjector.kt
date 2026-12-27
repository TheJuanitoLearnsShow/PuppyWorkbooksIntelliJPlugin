package com.puppyworkbooks.rider.xml;

import com.intellij.lang.injection.MultiHostInjector;
import com.intellij.lang.injection.MultiHostRegistrar;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.ElementManipulators;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiLanguageInjectionHost;
import com.intellij.psi.xml.XmlTag;
import com.intellij.psi.xml.XmlText;
import com.puppyworkbooks.rider.powerfx.PowerFxLanguage;
import com.puppyworkbooks.rider.powerfx.PowerFxLexer;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class WorkbookPowerFxInjector implements MultiHostInjector {
    @Override
    public void getLanguagesToInject(@NotNull MultiHostRegistrar registrar, @NotNull PsiElement context) {
        if (!(context instanceof XmlText text)) {
            return;
        }
        XmlTag tag = text.getParent() instanceof XmlTag parent ? parent : null;
        if (!WorkbookXmlSupport.isPowerFxContentTag(tag)) {
            return;
        }
        TextRange range = ElementManipulators.getValueTextRange(text);
        String content = text.getText();
        boolean cdata = content.startsWith("<![CDATA[") && content.endsWith("]]>") && content.length() >= 12;
        if (cdata) {
            range = new TextRange(9, content.length() - 3);
        }
        if (range.isEmpty()) {
            return;
        }
        registrar.startInjecting(PowerFxLanguage.INSTANCE)
                .addPlace(cdata ? null : PowerFxLexer.XML_TEXT_PREFIX, null, (PsiLanguageInjectionHost) text, range)
                .doneInjecting();
    }

    @Override
    public @NotNull List<? extends Class<? extends PsiElement>> elementsToInjectIn() {
        return List.of(XmlText.class);
    }
}
