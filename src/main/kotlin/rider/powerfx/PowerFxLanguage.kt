package com.puppyworkbooks.rider.powerfx;

import com.intellij.lang.Language;

public final class PowerFxLanguage extends Language {
    public static final PowerFxLanguage INSTANCE = new PowerFxLanguage();

    private PowerFxLanguage() {
        super("PowerFx");
    }
}
