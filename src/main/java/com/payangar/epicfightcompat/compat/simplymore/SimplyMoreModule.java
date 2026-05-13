package com.payangar.epicfightcompat.compat.simplymore;

import com.payangar.epicfightcompat.compat.CompatModule;

public final class SimplyMoreModule implements CompatModule {
    private static final String MOD_ID = "simplymore";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }
}
