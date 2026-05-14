package com.payangar.epicfightcompat.compat.farmersdelight;

import com.payangar.epicfightcompat.compat.CompatModule;

public final class FarmersDelightModule implements CompatModule {
    private static final String MOD_ID = "farmersdelight";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }
}
