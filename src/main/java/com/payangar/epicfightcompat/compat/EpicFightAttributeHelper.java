package com.payangar.epicfightcompat.compat;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.registry.entries.EpicFightAttributes;

public final class EpicFightAttributeHelper {
    private EpicFightAttributeHelper() {}

    public static void common(EntityType<? extends LivingEntity> entityType, EntityAttributeModificationEvent event) {
        event.add(entityType, EpicFightAttributes.WEIGHT);
        event.add(entityType, EpicFightAttributes.ARMOR_NEGATION);
        event.add(entityType, EpicFightAttributes.IMPACT);
        event.add(entityType, EpicFightAttributes.MAX_STRIKES);
        event.add(entityType, EpicFightAttributes.STUN_ARMOR);
    }

    public static void humanoid(EntityType<? extends LivingEntity> entityType, EntityAttributeModificationEvent event) {
        common(entityType, event);
        event.add(entityType, EpicFightAttributes.OFFHAND_ATTACK_SPEED);
        event.add(entityType, EpicFightAttributes.OFFHAND_MAX_STRIKES);
        event.add(entityType, EpicFightAttributes.OFFHAND_ARMOR_NEGATION);
        event.add(entityType, EpicFightAttributes.OFFHAND_IMPACT);
    }
}
