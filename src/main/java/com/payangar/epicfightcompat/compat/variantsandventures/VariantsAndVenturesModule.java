package com.payangar.epicfightcompat.compat.variantsandventures;

import com.faboslav.variantsandventures.common.entity.mob.GelidEntity;
import com.faboslav.variantsandventures.common.entity.mob.MurkEntity;
import com.faboslav.variantsandventures.common.entity.mob.ThicketEntity;
import com.faboslav.variantsandventures.common.entity.mob.VerdantEntity;
import com.faboslav.variantsandventures.common.init.VariantsAndVenturesEntityTypes;
import com.payangar.epicfightcompat.EpicFightCompat;
import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightPatchHelper;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.variantsandventures.client.PGelidRenderer;
import com.payangar.epicfightcompat.compat.variantsandventures.client.PMurkRenderer;
import com.payangar.epicfightcompat.compat.variantsandventures.client.PThicketRenderer;
import com.payangar.epicfightcompat.compat.variantsandventures.client.PVerdantRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.world.capabilities.entitypatch.mob.SkeletonPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.ZombiePatch;

/**
 * V&V compat module. Drives everything from Java -- no datapack JSON -- because
 * declaring a {@code "preset": "minecraft:zombie"} datapack triggers
 * {@code RenderEngine.registerCustomEntityRenderer(...)} which overwrites our
 * patched renderers (PGelidRenderer / PThicketRenderer / PMurkRenderer /
 * PVerdantRenderer) with a fresh PHumanoidRenderer rebuilt from the zombie
 * provider. That stripped out our overlay layers.
 *
 * <p>The Java pipeline -- entity patch + armature + patched renderer -- gives
 * us deterministic control end to end.
 */
public final class VariantsAndVenturesModule implements CompatModule {
    private static final String MOD_ID = "variantsandventures";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        EntityType<GelidEntity> gelid = type(VariantsAndVenturesEntityTypes.GELID.get(), "gelid");
        EntityType<ThicketEntity> thicket = type(VariantsAndVenturesEntityTypes.THICKET.get(), "thicket");
        EntityType<MurkEntity> murk = type(VariantsAndVenturesEntityTypes.MURK.get(), "murk");
        EntityType<VerdantEntity> verdant = type(VariantsAndVenturesEntityTypes.VERDANT.get(), "verdant");

        if (gelid != null) EpicFightAttributeHelper.humanoid(gelid, event);
        if (thicket != null) EpicFightAttributeHelper.humanoid(thicket, event);
        if (murk != null) EpicFightAttributeHelper.humanoid(murk, event);
        if (verdant != null) EpicFightAttributeHelper.humanoid(verdant, event);
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        EntityType<GelidEntity> gelid = type(VariantsAndVenturesEntityTypes.GELID.get(), "gelid");
        EntityType<ThicketEntity> thicket = type(VariantsAndVenturesEntityTypes.THICKET.get(), "thicket");
        EntityType<MurkEntity> murk = type(VariantsAndVenturesEntityTypes.MURK.get(), "murk");
        EntityType<VerdantEntity> verdant = type(VariantsAndVenturesEntityTypes.VERDANT.get(), "verdant");

        // GelidEntity / ThicketEntity extend Zombie -> ZombiePatch works because
        // its type parameter is bounded as <T extends PathfinderMob>.
        if (gelid != null) EpicFightPatchHelper.registerEntityPatch(event, gelid, ZombiePatch::new);
        if (thicket != null) EpicFightPatchHelper.registerEntityPatch(event, thicket, ZombiePatch::new);
        // MurkEntity / VerdantEntity extend Skeleton -> SkeletonPatch on the same logic.
        if (murk != null) EpicFightPatchHelper.registerEntityPatch(event, murk, SkeletonPatch::new);
        if (verdant != null) EpicFightPatchHelper.registerEntityPatch(event, verdant, SkeletonPatch::new);
    }

    @Override
    public void registerArmatures() {
        EntityType<GelidEntity> gelid = type(VariantsAndVenturesEntityTypes.GELID.get(), "gelid");
        EntityType<ThicketEntity> thicket = type(VariantsAndVenturesEntityTypes.THICKET.get(), "thicket");
        EntityType<MurkEntity> murk = type(VariantsAndVenturesEntityTypes.MURK.get(), "murk");
        EntityType<VerdantEntity> verdant = type(VariantsAndVenturesEntityTypes.VERDANT.get(), "verdant");

        if (gelid != null) Armatures.registerEntityTypeArmature(gelid, Armatures.BIPED);
        if (thicket != null) Armatures.registerEntityTypeArmature(thicket, Armatures.BIPED);
        if (murk != null) Armatures.registerEntityTypeArmature(murk, Armatures.SKELETON);
        if (verdant != null) Armatures.registerEntityTypeArmature(verdant, Armatures.SKELETON);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(PatchedRenderersEvent.Add event) {
        EntityType<GelidEntity> gelid = VariantsAndVenturesEntityTypes.GELID.get();
        EntityType<ThicketEntity> thicket = VariantsAndVenturesEntityTypes.THICKET.get();
        EntityType<MurkEntity> murk = VariantsAndVenturesEntityTypes.MURK.get();
        EntityType<VerdantEntity> verdant = VariantsAndVenturesEntityTypes.VERDANT.get();

        if (gelid != null) {
            event.addPatchedEntityRenderer(gelid, entityType -> new PGelidRenderer(event.getContext(), entityType));
        }
        if (thicket != null) {
            event.addPatchedEntityRenderer(thicket, entityType -> new PThicketRenderer(event.getContext(), entityType));
        }
        if (murk != null) {
            event.addPatchedEntityRenderer(murk, entityType -> new PMurkRenderer(event.getContext(), entityType));
        }
        if (verdant != null) {
            event.addPatchedEntityRenderer(verdant, entityType -> new PVerdantRenderer(event.getContext(), entityType));
        }
    }

    private static <T> T type(T value, String name) {
        if (value == null) {
            EpicFightCompat.LOGGER.warn("Variants & Ventures entity '{}' missing despite mod being loaded", name);
        }
        return value;
    }
}
