package com.payangar.epicfightcompat.compat.hearthandharvest;

import com.payangar.epicfightcompat.compat.CompatModule;

public final class HearthAndHarvestModule implements CompatModule {
    private static final String MOD_ID = "hearthandharvest";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }
}
