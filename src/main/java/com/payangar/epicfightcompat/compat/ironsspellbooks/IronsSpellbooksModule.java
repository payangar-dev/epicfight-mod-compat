package com.payangar.epicfightcompat.compat.ironsspellbooks;

import com.payangar.epicfightcompat.compat.CompatModule;

public final class IronsSpellbooksModule implements CompatModule {
    private static final String MOD_ID = "irons_spellbooks";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }
}
