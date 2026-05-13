package com.payangar.epicfightcompat.compat.simplyswords;

import com.payangar.epicfightcompat.compat.CompatModule;

public final class SimplySwordsModule implements CompatModule {
    private static final String MOD_ID = "simplyswords";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }
}
