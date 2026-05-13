package io.fruggr.epicfightcompat.compat;

import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

public interface CompatModule {
    String requiredModId();

    void registerAttributes(EntityAttributeModificationEvent event);
}
