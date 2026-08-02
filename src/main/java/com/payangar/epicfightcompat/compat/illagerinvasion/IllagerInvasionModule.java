package com.payangar.epicfightcompat.compat.illagerinvasion;

import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightPatchHelper;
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
import fuzs.illagerinvasion.init.ModRegistry;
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.world.capabilities.entitypatch.mob.EvokerPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.SkeletonPatch;

/**
 * Illager Invasion compat module. Drives the entity pipeline entirely from Java
 * -- no datapack mob patch JSON -- because the {@code "preset": ...} route
 * overwrites the patched renderers we register here, stripping the custom layers
 * (Necromancer swirl, Archivist book) and the baked meshes (Sorcerer hat,
 * Firecaller staff, Alchemist brim, Inquisitor armor, Invoker robe). Same
 * rationale as {@code VariantsAndVenturesModule} / {@code BygoneNetherModule}.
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
        EpicFightAttributeHelper.humanoid(ModRegistry.BASHER_ENTITY_TYPE.get(), event);
        EpicFightAttributeHelper.humanoid(ModRegistry.MARAUDER_ENTITY_TYPE.get(), event);
        EpicFightAttributeHelper.humanoid(ModRegistry.PROVOKER_ENTITY_TYPE.get(), event);
        EpicFightAttributeHelper.humanoid(ModRegistry.ARCHIVIST_ENTITY_TYPE.get(), event);
        EpicFightAttributeHelper.humanoid(ModRegistry.NECROMANCER_ENTITY_TYPE.get(), event);
        EpicFightAttributeHelper.humanoid(ModRegistry.SORCERER_ENTITY_TYPE.get(), event);
        EpicFightAttributeHelper.humanoid(ModRegistry.FIRECALLER_ENTITY_TYPE.get(), event);
        EpicFightAttributeHelper.humanoid(ModRegistry.ALCHEMIST_ENTITY_TYPE.get(), event);
        EpicFightAttributeHelper.humanoid(ModRegistry.INQUISITOR_ENTITY_TYPE.get(), event);
        EpicFightAttributeHelper.humanoid(ModRegistry.INVOKER_ENTITY_TYPE.get(), event);
        EpicFightAttributeHelper.humanoid(ModRegistry.SURRENDERED_ENTITY_TYPE.get(), event);
        EpicFightAttributeHelper.humanoid(EntityType.ILLUSIONER, event);
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        EntityType<Basher> basher = ModRegistry.BASHER_ENTITY_TYPE.get();
        EntityType<Marauder> marauder = ModRegistry.MARAUDER_ENTITY_TYPE.get();
        EntityType<Provoker> provoker = ModRegistry.PROVOKER_ENTITY_TYPE.get();
        EntityType<Archivist> archivist = ModRegistry.ARCHIVIST_ENTITY_TYPE.get();
        EntityType<Necromancer> necromancer = ModRegistry.NECROMANCER_ENTITY_TYPE.get();
        EntityType<Sorcerer> sorcerer = ModRegistry.SORCERER_ENTITY_TYPE.get();
        EntityType<Firecaller> firecaller = ModRegistry.FIRECALLER_ENTITY_TYPE.get();
        EntityType<Alchemist> alchemist = ModRegistry.ALCHEMIST_ENTITY_TYPE.get();
        EntityType<Inquisitor> inquisitor = ModRegistry.INQUISITOR_ENTITY_TYPE.get();
        EntityType<Invoker> invoker = ModRegistry.INVOKER_ENTITY_TYPE.get();
        EntityType<Surrendered> surrendered = ModRegistry.SURRENDERED_ENTITY_TYPE.get();

        EpicFightPatchHelper.registerEntityPatch(event, basher, BipedIdleVindicatorPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, marauder, BipedIdleVindicatorPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, provoker, BipedIdleEvokerPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, archivist, EvokerPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, necromancer, BipedIdleEvokerPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, sorcerer, EvokerPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, firecaller, BipedIdleEvokerPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, alchemist, BipedIdleVindicatorPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, inquisitor, BipedIdleVindicatorPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, invoker, EvokerPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, surrendered, SkeletonPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, EntityType.ILLUSIONER, EvokerPatch::new);
    }

    @Override
    public void registerArmatures() {
        Armatures.registerEntityTypeArmature(ModRegistry.BASHER_ENTITY_TYPE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModRegistry.MARAUDER_ENTITY_TYPE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModRegistry.PROVOKER_ENTITY_TYPE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModRegistry.ARCHIVIST_ENTITY_TYPE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModRegistry.NECROMANCER_ENTITY_TYPE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModRegistry.SORCERER_ENTITY_TYPE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModRegistry.FIRECALLER_ENTITY_TYPE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModRegistry.ALCHEMIST_ENTITY_TYPE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModRegistry.INQUISITOR_ENTITY_TYPE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModRegistry.INVOKER_ENTITY_TYPE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModRegistry.SURRENDERED_ENTITY_TYPE.get(), Armatures.SKELETON);
        Armatures.registerEntityTypeArmature(EntityType.ILLUSIONER, Armatures.BIPED);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(PatchedRenderersEvent.Add event) {
        EntityType<Basher> basher = ModRegistry.BASHER_ENTITY_TYPE.get();
        EntityType<Marauder> marauder = ModRegistry.MARAUDER_ENTITY_TYPE.get();
        EntityType<Provoker> provoker = ModRegistry.PROVOKER_ENTITY_TYPE.get();
        EntityType<Archivist> archivist = ModRegistry.ARCHIVIST_ENTITY_TYPE.get();
        EntityType<Necromancer> necromancer = ModRegistry.NECROMANCER_ENTITY_TYPE.get();
        EntityType<Sorcerer> sorcerer = ModRegistry.SORCERER_ENTITY_TYPE.get();
        EntityType<Firecaller> firecaller = ModRegistry.FIRECALLER_ENTITY_TYPE.get();
        EntityType<Alchemist> alchemist = ModRegistry.ALCHEMIST_ENTITY_TYPE.get();
        EntityType<Inquisitor> inquisitor = ModRegistry.INQUISITOR_ENTITY_TYPE.get();
        EntityType<Invoker> invoker = ModRegistry.INVOKER_ENTITY_TYPE.get();
        EntityType<Surrendered> surrendered = ModRegistry.SURRENDERED_ENTITY_TYPE.get();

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
