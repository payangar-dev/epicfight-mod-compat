package com.payangar.epicfightcompat.compat.rearm;

import com.payangar.epicfightcompat.compat.CompatModule;

public final class ReArmModule implements CompatModule {
    private static final String MOD_ID = "rearm";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }
}
