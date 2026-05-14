package com.payangar.epicfightcompat.compat;

import com.payangar.epicfightcompat.EpicFightCompat;
import com.payangar.epicfightcompat.compat.blockfactorysbosses.BlockFactorysBossesModule;
import com.payangar.epicfightcompat.compat.darkerdepths.DarkerDepthsModule;
import com.payangar.epicfightcompat.compat.eternalnether.EternalNetherModule;
import com.payangar.epicfightcompat.compat.farmersdelight.FarmersDelightModule;
import com.payangar.epicfightcompat.compat.guardvillagers.GuardVillagersModule;
import com.payangar.epicfightcompat.compat.hearthandharvest.HearthAndHarvestModule;
import com.payangar.epicfightcompat.compat.illagerinvasion.IllagerInvasionModule;
import com.payangar.epicfightcompat.compat.ironsspellbooks.IronsSpellbooksModule;
import com.payangar.epicfightcompat.compat.ittakesapillage.ItTakesAPillageModule;
import com.payangar.epicfightcompat.compat.mowziesmobs.MowziesMobsModule;
import com.payangar.epicfightcompat.compat.mutantmonsters.MutantMonstersModule;
import com.payangar.epicfightcompat.compat.quark.QuarkModule;
import com.payangar.epicfightcompat.compat.rearm.ReArmModule;
import com.payangar.epicfightcompat.compat.simplymore.SimplyMoreModule;
import com.payangar.epicfightcompat.compat.simplyswords.SimplySwordsModule;
import com.payangar.epicfightcompat.compat.supplementaries.SupplementariesModule;
import com.payangar.epicfightcompat.compat.variantsandventures.VariantsAndVenturesModule;
import net.neoforged.fml.ModList;

import java.util.List;
import java.util.function.Consumer;

public final class CompatRegistry {
    private static final List<CompatModule> MODULES = List.of(
            new VariantsAndVenturesModule(),
            new GuardVillagersModule(),
            new EternalNetherModule(),
            new IllagerInvasionModule(),
            new ItTakesAPillageModule(),
            new IronsSpellbooksModule(),
            new SimplySwordsModule(),
            new SimplyMoreModule(),
            new MowziesMobsModule(),
            new DarkerDepthsModule(),
            new QuarkModule(),
            new BlockFactorysBossesModule(),
            new SupplementariesModule(),
            new ReArmModule(),
            new FarmersDelightModule(),
            new HearthAndHarvestModule(),
            new MutantMonstersModule()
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
