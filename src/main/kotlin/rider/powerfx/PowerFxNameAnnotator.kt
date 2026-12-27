package rider.powerfx

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.psi.PsiElement

class PowerFxNameAnnotator : Annotator {
    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        val attributes = when (element.node.elementType) {
            PowerFxTokenTypes.FUNCTION_NAME -> PowerFxSyntaxHighlighterFactory.FUNCTION
            PowerFxTokenTypes.RECORD_FIELD_NAME -> PowerFxSyntaxHighlighterFactory.RECORD_FIELD
            else -> return
        }

        holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
            .range(element.textRange)
            .textAttributes(attributes)
            .create()
    }
}