package rider.powerfx

import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElement
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.patterns.PlatformPatterns
import com.intellij.util.ProcessingContext

class PowerFxCompletionContributor : CompletionContributor() {
    init {
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement().withLanguage(PowerFxLanguage.INSTANCE),
            object : CompletionProvider<CompletionParameters?>() {
                override fun addCompletions(
                    parameters: CompletionParameters,
                    context: ProcessingContext,
                    result: CompletionResultSet
                ) {
                    for (function in PowerFxCatalog.all()) {
                        result.addElement(
                            LookupElementBuilder.create(function.name)
                                .withTypeText(function.signature(), true)
                                .withTailText("  " + function.description, true)
                                .withInsertHandler(FunctionInsertHandler())
                        )
                    }
                }
            })
    }

    private class FunctionInsertHandler : InsertHandler<LookupElement?> {
        override fun handleInsert(context: InsertionContext, item: LookupElement) {
            val offset = context.getTailOffset()
            val document = context.getDocument().getCharsSequence()
            if (offset < document.length && document.get(offset) == '(') {
                return
            }
            context.getDocument().insertString(offset, "()")
            context.getEditor().getCaretModel().moveToOffset(offset + 1)
        }
    }
}
