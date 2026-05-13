package com.payangar.epicfightcompat;

import com.mojang.logging.LogUtils;
import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.CompatRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import org.slf4j.Logger;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.client.event.types.registry.RegisterPatchedRenderersEvent;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.event.types.registry.EntityPatchRegistryEvent;

@Mod(EpicFightCompat.MOD_ID)
public class EpicFightCompat {
    public static final String MOD_ID = "epicfightcompat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EpicFightCompat(IEventBus modEventBus) {
        LOGGER.info("Epic Fight Compat initializing");

        modEventBus.addListener(this::onAttributeModification);
        modEventBus.addListener(this::onCommonSetup);

        EpicFightEventHooks.Registry.ENTITY_PATCH.registerEvent(this::onEntityPatchRegistry);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(this::onClientSetup);
            EpicFightClientEventHooks.Registry.ADD_PATCHED_ENTITY.registerEvent(this::onClientAddPatchedEntity);
        }
    }

    private void onAttributeModification(EntityAttributeModificationEvent event) {
        CompatRegistry.forEachActive(module -> module.registerAttributes(event));
    }

    private void onEntityPatchRegistry(EntityPatchRegistryEvent event) {
        CompatRegistry.forEachActive(module -> module.registerEntityPatches(event));
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> CompatRegistry.forEachActive(CompatModule::registerArmatures));
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        // Reserved for future client-only setup that must run on the render thread.
    }

    private void onClientAddPatchedEntity(RegisterPatchedRenderersEvent.AddEntity event) {
        CompatRegistry.forEachActive(module -> module.registerPatchedRenderers(event));
    }
}
