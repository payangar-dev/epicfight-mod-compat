package com.payangar.epicfightcompat.compat.illagerinvasion;

import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PAlchemistRenderer;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PArchivistRenderer;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PBasherRenderer;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PFirecallerRenderer;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PIllusionerRenderer;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PInquisitorRenderer;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PInvokerRenderer;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PMarauderRenderer;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PNecromancerRenderer;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PProvokerRenderer;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PSorcererRenderer;
import com.payangar.epicfightcompat.compat.illagerinvasion.client.PSurrenderedRenderer;
import fuzs.illagerinvasion.init.ModEntityTypes;
import fuzs.illagerinvasion.world.entity.monster.Alchemist;
import fuzs.illagerinvasion.world.entity.monster.Archivist;
import fuzs.illagerinvasion.world.entity.monster.Basher;
import fuzs.illagerinvasion.world.entity.monster.Firecaller;
import fuzs.illagerinvasion.world.entity.monster.Inquisitor;
import fuzs.illagerinvasion.world.entity.monster.Invoker;
import fuzs.illagerinvasion.world.entity.monster.Marauder;
import fuzs.illagerinvasion.world.entity.monster.Necromancer;
import fuzs.illagerinvasion.world.entity.monster.Provoker;
import fuzs.illagerinvasion.world.entity.monster.Sorcerer;
import fuzs.illagerinvasion.world.entity.monster.Surrendered;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.event.types.registry.RegisterPatchedRenderersEvent;
import yesman.epicfight.api.event.types.registry.EntityPatchRegistryEvent;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.world.capabilities.entitypatch.mob.EvokerPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.SkeletonPatch;

/**
 * Illager Invasion compat module. Drives the entity pipeline entirely from Java
 * -- no datapack mob patch JSON -- because the {@code "preset": ...} route
 * overwrites the patched renderers we register here, stripping the custom layers
 * (Necromancer swirl, Archivist book) and the baked meshes (Sorcerer hat,
 * Firecaller staff, Alchemist brim, Inquisitor armor, Invoker robe). Same
 * rationale as {@code VariantsAndVenturesModule} / {@code EternalNetherModule}.
 *
 * <p>Patch mapping:
 * <ul>
 *   <li>{@code basher} -> {@link VindicatorPatch}, BIPED armature.</li>
 *   <li>{@code marauder} -> {@link VindicatorPatch}, BIPED armature. (Vanilla
 *       {@code PillagerPatch} is locked to {@code Pillager}; the hatchet-throw
 *       goal survives goal stripping and keeps the ranged kit alive.)</li>
 *   <li>{@code provoker} / {@code archivist} / {@code necromancer} /
 *       {@code sorcerer} / {@code firecaller} / {@code invoker} ->
 *       {@link EvokerPatch} (all extend {@code SpellcasterIllager}).</li>
 *   <li>{@code alchemist} / {@code inquisitor} -> {@link VindicatorPatch}
 *       (both extend {@code AbstractIllager} directly).</li>
 *   <li>{@code surrendered} -> {@link SkeletonPatch}, SKELETON armature.</li>
 * </ul>
 *
 * <p>Custom-baked entities (HierarchicalModel wrapped as {@code HumanoidModel} +
 * {@code HumanoidModelBaker.VANILLA_TRANSFORMER}): Sorcerer, Firecaller,
 * Alchemist, Inquisitor, Invoker. The wrapper subclasses live in {@code client/}.
 *
 * <p>Skipped: {@code invoker_fangs} -- not a humanoid mob, no EF preset analog;
 * it remains driven by its vanilla evoker-fangs-style logic and renderer.
 */
public final class IllagerInvasionModule implements CompatModule {
    private static final String MOD_ID = "illagerinvasion";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        EpicFightAttributeHelper.humanoid(ModEntityTypes.BASHER_ENTITY_TYPE.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.MARAUDER_ENTITY_TYPE.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.PROVOKER_ENTITY_TYPE.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.ARCHIVIST_ENTITY_TYPE.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.NECROMANCER_ENTITY_TYPE.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.SORCERER_ENTITY_TYPE.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.FIRECALLER_ENTITY_TYPE.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.ALCHEMIST_ENTITY_TYPE.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.INQUISITOR_ENTITY_TYPE.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.INVOKER_ENTITY_TYPE.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.SURRENDERED_ENTITY_TYPE.value(), event);
        EpicFightAttributeHelper.humanoid(EntityType.ILLUSIONER, event);
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        EntityType<Basher> basher = ModEntityTypes.BASHER_ENTITY_TYPE.value();
        EntityType<Marauder> marauder = ModEntityTypes.MARAUDER_ENTITY_TYPE.value();
        EntityType<Provoker> provoker = ModEntityTypes.PROVOKER_ENTITY_TYPE.value();
        EntityType<Archivist> archivist = ModEntityTypes.ARCHIVIST_ENTITY_TYPE.value();
        EntityType<Necromancer> necromancer = ModEntityTypes.NECROMANCER_ENTITY_TYPE.value();
        EntityType<Sorcerer> sorcerer = ModEntityTypes.SORCERER_ENTITY_TYPE.value();
        EntityType<Firecaller> firecaller = ModEntityTypes.FIRECALLER_ENTITY_TYPE.value();
        EntityType<Alchemist> alchemist = ModEntityTypes.ALCHEMIST_ENTITY_TYPE.value();
        EntityType<Inquisitor> inquisitor = ModEntityTypes.INQUISITOR_ENTITY_TYPE.value();
        EntityType<Invoker> invoker = ModEntityTypes.INVOKER_ENTITY_TYPE.value();
        EntityType<Surrendered> surrendered = ModEntityTypes.SURRENDERED_ENTITY_TYPE.value();

        event.registerEntityPatch(basher, BipedIdleVindicatorPatch::new);
        event.registerEntityPatch(marauder, BipedIdleVindicatorPatch::new);
        event.registerEntityPatch(provoker, BipedIdleEvokerPatch::new);
        event.registerEntityPatch(archivist, EvokerPatch::new);
        event.registerEntityPatch(necromancer, BipedIdleEvokerPatch::new);
        event.registerEntityPatch(sorcerer, EvokerPatch::new);
        event.registerEntityPatch(firecaller, BipedIdleEvokerPatch::new);
        event.registerEntityPatch(alchemist, BipedIdleVindicatorPatch::new);
        event.registerEntityPatch(inquisitor, BipedIdleVindicatorPatch::new);
        event.registerEntityPatch(invoker, EvokerPatch::new);
        event.registerEntityPatch(surrendered, SkeletonPatch::new);
        event.registerEntityPatch(EntityType.ILLUSIONER, EvokerPatch::new);
    }

    @Override
    public void registerArmatures() {
        Armatures.registerEntityTypeArmature(ModEntityTypes.BASHER_ENTITY_TYPE.value(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.MARAUDER_ENTITY_TYPE.value(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.PROVOKER_ENTITY_TYPE.value(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.ARCHIVIST_ENTITY_TYPE.value(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.NECROMANCER_ENTITY_TYPE.value(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.SORCERER_ENTITY_TYPE.value(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.FIRECALLER_ENTITY_TYPE.value(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.ALCHEMIST_ENTITY_TYPE.value(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.INQUISITOR_ENTITY_TYPE.value(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.INVOKER_ENTITY_TYPE.value(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.SURRENDERED_ENTITY_TYPE.value(), Armatures.SKELETON);
        Armatures.registerEntityTypeArmature(EntityType.ILLUSIONER, Armatures.BIPED);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(RegisterPatchedRenderersEvent.AddEntity event) {
        EntityType<Basher> basher = ModEntityTypes.BASHER_ENTITY_TYPE.value();
        EntityType<Marauder> marauder = ModEntityTypes.MARAUDER_ENTITY_TYPE.value();
        EntityType<Provoker> provoker = ModEntityTypes.PROVOKER_ENTITY_TYPE.value();
        EntityType<Archivist> archivist = ModEntityTypes.ARCHIVIST_ENTITY_TYPE.value();
        EntityType<Necromancer> necromancer = ModEntityTypes.NECROMANCER_ENTITY_TYPE.value();
        EntityType<Sorcerer> sorcerer = ModEntityTypes.SORCERER_ENTITY_TYPE.value();
        EntityType<Firecaller> firecaller = ModEntityTypes.FIRECALLER_ENTITY_TYPE.value();
        EntityType<Alchemist> alchemist = ModEntityTypes.ALCHEMIST_ENTITY_TYPE.value();
        EntityType<Inquisitor> inquisitor = ModEntityTypes.INQUISITOR_ENTITY_TYPE.value();
        EntityType<Invoker> invoker = ModEntityTypes.INVOKER_ENTITY_TYPE.value();
        EntityType<Surrendered> surrendered = ModEntityTypes.SURRENDERED_ENTITY_TYPE.value();

        event.addPatchedEntityRenderer(basher, entityType -> new PBasherRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(marauder, entityType -> new PMarauderRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(provoker, entityType -> new PProvokerRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(archivist, entityType -> new PArchivistRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(necromancer, entityType -> new PNecromancerRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(sorcerer, entityType -> new PSorcererRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(firecaller, entityType -> new PFirecallerRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(alchemist, entityType -> new PAlchemistRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(inquisitor, entityType -> new PInquisitorRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(invoker, entityType -> new PInvokerRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(surrendered, entityType -> new PSurrenderedRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(EntityType.ILLUSIONER, entityType -> new PIllusionerRenderer(event.getContext(), entityType));
    }
}
