package com.puppyworkbooks.rider.powerfx;

import com.intellij.openapi.fileTypes.LanguageFileType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Icon;

public final class PowerFxFileType extends LanguageFileType {
    public static final PowerFxFileType INSTANCE = new PowerFxFileType();

    private PowerFxFileType() {
        super(PowerFxLanguage.INSTANCE);
    }

    @Override
    public @NotNull String getName() {
        return "Power Fx";
    }

    @Override
    public @NotNull String getDescription() {
        return "Power Fx expression";
    }

    @Override
    public @NotNull String getDefaultExtension() {
        return "powerfx";
    }

    @Override
    public @Nullable Icon getIcon() {
        return null;
    }
}
