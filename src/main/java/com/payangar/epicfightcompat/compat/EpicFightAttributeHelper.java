package com.payangar.epicfightcompat.compat;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.world.entity.ai.attribute.EpicFightAttributes;

public final class EpicFightAttributeHelper {
    private EpicFightAttributeHelper() {}

    public static void common(EntityType<? extends LivingEntity> entityType, EntityAttributeModificationEvent event) {
        event.add(entityType, EpicFightAttributes.WEIGHT.get());
        event.add(entityType, EpicFightAttributes.ARMOR_NEGATION.get());
        event.add(entityType, EpicFightAttributes.IMPACT.get());
        event.add(entityType, EpicFightAttributes.MAX_STRIKES.get());
        event.add(entityType, EpicFightAttributes.STUN_ARMOR.get());
    }

    public static void humanoid(EntityType<? extends LivingEntity> entityType, EntityAttributeModificationEvent event) {
        common(entityType, event);
        event.add(entityType, EpicFightAttributes.OFFHAND_ATTACK_SPEED.get());
        event.add(entityType, EpicFightAttributes.OFFHAND_MAX_STRIKES.get());
        event.add(entityType, EpicFightAttributes.OFFHAND_ARMOR_NEGATION.get());
        event.add(entityType, EpicFightAttributes.OFFHAND_IMPACT.get());
    }
}
