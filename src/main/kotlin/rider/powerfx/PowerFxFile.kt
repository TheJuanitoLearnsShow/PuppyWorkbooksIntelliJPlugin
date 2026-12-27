package com.puppyworkbooks.rider.powerfx;

import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.psi.FileViewProvider;
import org.jetbrains.annotations.NotNull;

public final class PowerFxFile extends PsiFileBase {
    protected PowerFxFile(@NotNull FileViewProvider viewProvider) {
        super(viewProvider, PowerFxLanguage.INSTANCE);
    }

    @Override
    public @NotNull PowerFxFileType getFileType() {
        return PowerFxFileType.INSTANCE;
    }
}
