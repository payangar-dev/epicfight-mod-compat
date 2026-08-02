package com.payangar.epicfightcompat.compat.guardvillagers;

import com.payangar.epicfightcompat.EpicFightCompat;
import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightPatchHelper;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.guardvillagers.client.PGuardRenderer;
import com.payangar.epicfightcompat.compat.guardvillagers.patch.GuardPatch;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.entities.Guard;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;
import yesman.epicfight.gameasset.Armatures;

public final class GuardVillagersModule implements CompatModule {
    private static final String MOD_ID = "guardvillagers";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        EntityType<Guard> type = guardType();
        if (type == null) {
            return;
        }
        EpicFightAttributeHelper.humanoid(type, event);
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        EntityType<Guard> type = guardType();
        if (type == null) {
            return;
        }
        EpicFightPatchHelper.registerEntityPatch(event, type, GuardPatch::new);
    }

    @Override
    public void registerArmatures() {
        EntityType<Guard> type = guardType();
        if (type == null) {
            return;
        }
        Armatures.registerEntityTypeArmature(type, Armatures.BIPED);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(PatchedRenderersEvent.Add event) {
        EntityType<Guard> type = guardType();
        if (type == null) {
            return;
        }
        event.addPatchedEntityRenderer(type, entityType -> new PGuardRenderer(event.getContext(), entityType));
    }

    private static EntityType<Guard> guardType() {
        EntityType<Guard> type = GuardEntityType.GUARD.get();
        if (type == null) {
            EpicFightCompat.LOGGER.warn("Guard Villagers entity type missing despite mod being loaded; skipping patch hookup");
        }
        return type;
    }
}
