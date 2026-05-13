package io.fruggr.epicfightcompat.compat.simplymore;

import io.fruggr.epicfightcompat.compat.CompatModule;

public final class SimplyMoreModule implements CompatModule {
    private static final String MOD_ID = "simplymore";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }
}
