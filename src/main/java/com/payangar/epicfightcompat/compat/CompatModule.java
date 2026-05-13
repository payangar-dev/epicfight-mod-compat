package com.payangar.epicfightcompat.compat;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.event.types.registry.RegisterPatchedRenderersEvent;
import yesman.epicfight.api.event.types.registry.EntityPatchRegistryEvent;

public interface CompatModule {
    String requiredModId();

    default void registerAttributes(EntityAttributeModificationEvent event) {}

    default void registerEntityPatches(EntityPatchRegistryEvent event) {}

    default void registerArmatures() {}

    @OnlyIn(Dist.CLIENT)
    default void registerPatchedRenderers(RegisterPatchedRenderersEvent.AddEntity event) {}
}
