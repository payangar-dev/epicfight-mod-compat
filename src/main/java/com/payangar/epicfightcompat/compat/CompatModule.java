package com.payangar.epicfightcompat.compat;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;

public interface CompatModule {
    String requiredModId();

    default void registerAttributes(EntityAttributeModificationEvent event) {}

    default void registerEntityPatches(EntityPatchRegistryEvent event) {}

    default void registerArmatures() {}

    @OnlyIn(Dist.CLIENT)
    default void registerPatchedRenderers(PatchedRenderersEvent.Add event) {}
}
