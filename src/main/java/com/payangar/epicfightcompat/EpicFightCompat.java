package com.payangar.epicfightcompat;

import com.mojang.logging.LogUtils;
import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.CompatRegistry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;

@Mod(EpicFightCompat.MOD_ID)
public class EpicFightCompat {
    public static final String MOD_ID = "epicfightcompat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EpicFightCompat(FMLJavaModLoadingContext context) {
        LOGGER.info("Epic Fight Compat initializing");

        IEventBus modEventBus = context.getModEventBus();

        modEventBus.addListener(this::onAttributeModification);
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::onEntityPatchRegistry);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(this::onClientSetup);
            modEventBus.addListener(this::onClientAddPatchedEntity);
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

    private void onClientAddPatchedEntity(PatchedRenderersEvent.Add event) {
        CompatRegistry.forEachActive(module -> module.registerPatchedRenderers(event));
    }
}
