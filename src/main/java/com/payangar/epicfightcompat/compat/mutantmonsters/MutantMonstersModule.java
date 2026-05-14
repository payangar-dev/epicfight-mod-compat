package com.payangar.epicfightcompat.compat.mutantmonsters;

import com.payangar.epicfightcompat.compat.CompatModule;

public final class MutantMonstersModule implements CompatModule {
    private static final String MOD_ID = "mutantmonsters";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }
}
