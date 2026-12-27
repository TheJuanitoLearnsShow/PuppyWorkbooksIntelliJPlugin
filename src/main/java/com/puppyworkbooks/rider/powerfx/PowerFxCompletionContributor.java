package com.puppyworkbooks.rider.powerfx;

import com.intellij.codeInsight.completion.CompletionParameters;
import com.intellij.codeInsight.completion.CompletionContributor;
import com.intellij.codeInsight.completion.CompletionProvider;
import com.intellij.codeInsight.completion.CompletionResultSet;
import com.intellij.codeInsight.completion.CompletionType;
import com.intellij.codeInsight.completion.InsertHandler;
import com.intellij.codeInsight.completion.InsertionContext;
import com.intellij.codeInsight.lookup.LookupElement;
import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.util.ProcessingContext;
import org.jetbrains.annotations.NotNull;

public final class PowerFxCompletionContributor extends CompletionContributor {
    public PowerFxCompletionContributor() {
        extend(CompletionType.BASIC,
                PlatformPatterns.psiElement().withLanguage(PowerFxLanguage.INSTANCE),
                new CompletionProvider<>() {
                    @Override
                    protected void addCompletions(@NotNull CompletionParameters parameters,
                                                  @NotNull ProcessingContext context,
                                                  @NotNull CompletionResultSet result) {
                        for (PowerFxFunction function : PowerFxCatalog.all()) {
                            result.addElement(LookupElementBuilder.create(function.name())
                                    .withTypeText(function.signature(), true)
                                    .withTailText("  " + function.description(), true)
                                    .withInsertHandler(new FunctionInsertHandler()));
                        }
                    }
                });
    }

    private static final class FunctionInsertHandler implements InsertHandler<LookupElement> {
        @Override
        public void handleInsert(@NotNull InsertionContext context, @NotNull LookupElement item) {
            int offset = context.getTailOffset();
            CharSequence document = context.getDocument().getCharsSequence();
            if (offset < document.length() && document.charAt(offset) == '(') {
                return;
            }
            context.getDocument().insertString(offset, "()");
            context.getEditor().getCaretModel().moveToOffset(offset + 1);
        }
    }
}
