package io.fruggr.epicfightcompat.compat.variantsandventures;

import io.fruggr.epicfightcompat.EpicFightCompat;
import io.fruggr.epicfightcompat.compat.CompatModule;
import io.fruggr.epicfightcompat.compat.EpicFightAttributeHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

public final class VariantsAndVenturesModule implements CompatModule {
    private static final String MOD_ID = "variantsandventures";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        applyHumanoid("gelid", event);
        applyHumanoid("thicket", event);
        applyHumanoid("murk", event);
        applyHumanoid("verdant", event);
    }

    private static void applyHumanoid(String path, EntityAttributeModificationEvent event) {
        EntityType<? extends LivingEntity> type = resolve(path);
        if (type == null) {
            EpicFightCompat.LOGGER.warn("Variants & Ventures entity '{}' not found in registry, skipping attribute hookup", path);
            return;
        }
        EpicFightAttributeHelper.humanoid(type, event);
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends LivingEntity> resolve(String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            return null;
        }
        return (EntityType<? extends LivingEntity>) BuiltInRegistries.ENTITY_TYPE.get(id);
    }
}
