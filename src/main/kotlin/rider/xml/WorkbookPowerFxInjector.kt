package rider.xml

import com.intellij.lang.injection.MultiHostInjector
import com.intellij.lang.injection.MultiHostRegistrar
import com.intellij.openapi.util.TextRange
import com.intellij.psi.ElementManipulators
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiLanguageInjectionHost
import com.intellij.psi.xml.XmlTag
import com.intellij.psi.xml.XmlText
import rider.powerfx.PowerFxLanguage
import rider.powerfx.PowerFxLexer
import java.util.List

class WorkbookPowerFxInjector : MultiHostInjector {
    override fun getLanguagesToInject(registrar: MultiHostRegistrar, context: PsiElement) {
        if (context !is XmlText) {
            return
        }
        val tag: XmlTag? = (if (context.parent is XmlTag) context.parent else null) as XmlTag?
        if (!WorkbookXmlSupport.isPowerFxContentTag(tag)) {
            return
        }
        var range = ElementManipulators.getValueTextRange(context)
        val content = context.text
        val cdata = content.startsWith("<![CDATA[") && content.endsWith("]]>") && content.length >= 12
        if (cdata) {
            range = TextRange(9, content.length - 3)
        }
        if (range.isEmpty()) {
            return
        }
        registrar.startInjecting(PowerFxLanguage)
            .addPlace(
                if (cdata) null else PowerFxLexer.XML_TEXT_PREFIX,
                null,
                context as PsiLanguageInjectionHost,
                range
            )
            .doneInjecting()
    }

    override fun elementsToInjectIn(): MutableList<out Class<out PsiElement?>?> {
        return List.of<Class<XmlText?>?>(XmlText::class.java as Class<XmlText?>?)
    }
}
