package com.payangar.epicfightcompat.compat;

import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;
import yesman.epicfight.world.capabilities.entitypatch.EntityPatch;

import java.util.function.Supplier;

/**
 * Epic Fight's 1.20.1 {@link EntityPatchRegistryEvent} exposes the raw provider
 * map instead of a registration helper, and keys it on a
 * {@code Function<Entity, Supplier<EntityPatch<?>>>} rather than a plain patch
 * factory. This wrapper keeps the call sites in the compat modules readable.
 */
public final class EpicFightPatchHelper {
    private EpicFightPatchHelper() {}

    public static void registerEntityPatch(EntityPatchRegistryEvent event, EntityType<?> entityType,
                                           Supplier<EntityPatch<?>> factory) {
        event.getTypeEntry().put(entityType, entity -> factory);
    }
}
