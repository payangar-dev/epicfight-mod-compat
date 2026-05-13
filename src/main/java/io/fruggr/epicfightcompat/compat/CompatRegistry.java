package io.fruggr.epicfightcompat.compat;

import io.fruggr.epicfightcompat.EpicFightCompat;
import io.fruggr.epicfightcompat.compat.eternalnether.EternalNetherModule;
import io.fruggr.epicfightcompat.compat.guardvillagers.GuardVillagersModule;
import io.fruggr.epicfightcompat.compat.variantsandventures.VariantsAndVenturesModule;
import net.neoforged.fml.ModList;

import java.util.List;
import java.util.function.Consumer;

public final class CompatRegistry {
    private static final List<CompatModule> MODULES = List.of(
            new VariantsAndVenturesModule(),
            new GuardVillagersModule(),
            new EternalNetherModule()
    );

    private CompatRegistry() {}

    public static void forEachActive(Consumer<CompatModule> action) {
        ModList modList = ModList.get();
        for (CompatModule module : MODULES) {
            if (!modList.isLoaded(module.requiredModId())) {
                continue;
            }
            try {
                action.accept(module);
            } catch (Exception e) {
                EpicFightCompat.LOGGER.error("Compat module '{}' failed", module.requiredModId(), e);
            }
        }
    }
}
