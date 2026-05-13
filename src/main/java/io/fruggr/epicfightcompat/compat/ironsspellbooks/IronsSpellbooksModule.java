package io.fruggr.epicfightcompat.compat.ironsspellbooks;

import io.fruggr.epicfightcompat.compat.CompatModule;

public final class IronsSpellbooksModule implements CompatModule {
    private static final String MOD_ID = "irons_spellbooks";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }
}
