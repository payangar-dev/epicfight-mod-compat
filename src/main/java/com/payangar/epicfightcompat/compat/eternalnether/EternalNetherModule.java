package com.payangar.epicfightcompat.compat.eternalnether;

import fuzs.eternalnether.init.ModEntityTypes;
import fuzs.eternalnether.world.entity.monster.Corpor;
import fuzs.eternalnether.world.entity.monster.WarpedEnderMan;
import fuzs.eternalnether.world.entity.monster.Wex;
import fuzs.eternalnether.world.entity.monster.WitherSkeletonKnight;
import fuzs.eternalnether.world.entity.monster.Wraither;
import fuzs.eternalnether.world.entity.monster.piglin.PiglinHunter;
import fuzs.eternalnether.world.entity.monster.piglin.PiglinPrisoner;
import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.eternalnether.client.PCorporRenderer;
import com.payangar.epicfightcompat.compat.eternalnether.client.PPiglinHunterRenderer;
import com.payangar.epicfightcompat.compat.eternalnether.client.PPiglinPrisonerRenderer;
import com.payangar.epicfightcompat.compat.eternalnether.client.PWarpedEnderManRenderer;
import com.payangar.epicfightcompat.compat.eternalnether.client.PWexRenderer;
import com.payangar.epicfightcompat.compat.eternalnether.client.PWitherSkeletonKnightRenderer;
import com.payangar.epicfightcompat.compat.eternalnether.client.PWraitherRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.event.types.registry.RegisterPatchedRenderersEvent;
import yesman.epicfight.api.event.types.registry.EntityPatchRegistryEvent;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.world.capabilities.entitypatch.mob.EndermanPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.PiglinPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.VexPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.WitherSkeletonPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.ZombiePatch;

/**
 * Eternal Nether compat module. Drives everything from Java -- no datapack JSON --
 * because declaring a {@code "preset": ...} datapack would trigger
 * {@code RenderEngine.registerCustomEntityRenderer(...)} and overwrite our
 * patched renderers with EF's stock vanilla-preset renderer, dropping the mod's
 * custom textures, models and overlay layers (the visual problems the user
 * reported: misplaced enderman eyes, lost wraither glow, generic wither
 * skeleton textures, lost hoglin-skull trophy on the Piglin Hunter).
 *
 * <p>Mapping:
 * <ul>
 *   <li>{@code wex} -> {@link VexPatch} + BIPED armature, custom {@code WexModel} bake.</li>
 *   <li>{@code warped_enderman} -> {@link EndermanPatch} + BIPED armature, custom
 *       {@code WarpedEndermanModel} bake (vines included), patched eyes layer.</li>
 *   <li>{@code piglin_hunter} -> {@link PiglinPatch} + BIPED armature, hoglin-skull
 *       trophy preserved via a {@code bodyParts()} override.</li>
 *   <li>{@code wraither}, {@code wither_skeleton_knight}, {@code corpor} ->
 *       {@link WitherSkeletonPatch} + SKELETON armature. Wraither rides vanilla
 *       {@code SkeletonModel} + stock {@code Meshes.SKELETON}; the other two
 *       have custom HumanoidModels that are baked.</li>
 * </ul>
 *
 * <p>{@code piglin_prisoner} extends {@code AbstractPiglin}, so neither
 * {@code PiglinPatch} ({@code Piglin}) nor {@code PiglinBrutePatch}
 * ({@code PiglinBrute}) accept it without a {@code ClassCastException}. We
 * fall back on {@link ZombiePatch} (generic on {@code PathfinderMob}, biped
 * animations) so the Prisoner gets EF combat motion -- the original had no
 * animation at all under the datapack route.
 *
 * <p>Skipped entities (no clean mapping):
 * <ul>
 *   <li>{@code wither_skeleton_horse} -- no EF horse patch.</li>
 *   <li>{@code warped_ender_pearl} -- projectile, no relevant preset.</li>
 * </ul>
 */
public final class EternalNetherModule implements CompatModule {
    private static final String MOD_ID = "eternalnether";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        EpicFightAttributeHelper.common(ModEntityTypes.WEX.value(), event);
        EpicFightAttributeHelper.common(ModEntityTypes.WARPED_ENDERMAN.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.PIGLIN_HUNTER.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.PIGLIN_PRISONER.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.WRAITHER.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.WITHER_SKELETON_KNIGHT.value(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.CORPOR.value(), event);
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        EntityType<Wraither> wraither = ModEntityTypes.WRAITHER.value();
        EntityType<WitherSkeletonKnight> knight = ModEntityTypes.WITHER_SKELETON_KNIGHT.value();
        EntityType<Corpor> corpor = ModEntityTypes.CORPOR.value();
        EntityType<PiglinPrisoner> prisoner = ModEntityTypes.PIGLIN_PRISONER.value();

        // Generic patches on PathfinderMob -- clean type-safe registration.
        event.registerEntityPatch(wraither, WitherSkeletonPatch::new);
        event.registerEntityPatch(knight, WitherSkeletonPatch::new);
        event.registerEntityPatch(corpor, WitherSkeletonPatch::new);
        event.registerEntityPatch(prisoner, ZombiePatch::new);

        // The vanilla EF patches below are bound to their fixed-type parent class:
        // VexPatch(Vex), EndermanPatch(EnderMan), PiglinPatch(Piglin). Eternal
        // Nether's subclasses (Wex, WarpedEnderMan, PiglinHunter) are valid
        // instances of those parents, so the unchecked cast inside the EF entity
        // provider succeeds at runtime. The patch generic bound is invariant in
        // Java, so we drop into the (deprecated) raw-map API to bypass it.
        registerLegacyPatch(event, ModEntityTypes.WEX.value(),
                entity -> new VexPatch((Vex) entity));
        registerLegacyPatch(event, ModEntityTypes.WARPED_ENDERMAN.value(),
                entity -> new EndermanPatch((EnderMan) entity));
        registerLegacyPatch(event, ModEntityTypes.PIGLIN_HUNTER.value(),
                entity -> new PiglinPatch((Piglin) entity));
    }

    @SuppressWarnings({"deprecation", "removal"})
    private static void registerLegacyPatch(EntityPatchRegistryEvent event, EntityType<?> entityType,
                                             java.util.function.Function<net.minecraft.world.entity.Entity,
                                                     yesman.epicfight.world.capabilities.entitypatch.EntityPatch<?>> factory) {
        // EF's typed registration API has invariant generics on the patch's
        // entity type, which we can't satisfy here -- VexPatch/EndermanPatch/
        // PiglinPatch are bound to the vanilla parent class, not the Eternal
        // Nether subclass. Drop into the raw map; the cast inside `factory`
        // succeeds because the runtime entity IS-A vanilla parent.
        event.getTypeEntry().put(entityType, factory);
    }

    @Override
    public void registerArmatures() {
        Armatures.registerEntityTypeArmature(ModEntityTypes.WEX.value(), Armatures.BIPED);
        // ENDERMAN armature pairs with the stock Meshes.ENDERMAN we ride in
        // PWarpedEnderManRenderer; BIPED-baked custom mesh would mismatch its
        // joint indices (BIPED Head=9 vs ENDERMAN Head=15, etc.).
        Armatures.registerEntityTypeArmature(ModEntityTypes.WARPED_ENDERMAN.value(), Armatures.ENDERMAN);
        // PIGLIN armature pairs with stock Meshes.PIGLIN used by both piglin
        // renderers (Hunter has a custom HumanoidModel bake that still aligns
        // with BIPED IDs -- but since PIGLIN extends HumanoidArmature with the
        // same joint name->index layout for the core biped joints, both work).
        Armatures.registerEntityTypeArmature(ModEntityTypes.PIGLIN_HUNTER.value(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.PIGLIN_PRISONER.value(), Armatures.PIGLIN);
        Armatures.registerEntityTypeArmature(ModEntityTypes.WRAITHER.value(), Armatures.SKELETON);
        Armatures.registerEntityTypeArmature(ModEntityTypes.WITHER_SKELETON_KNIGHT.value(), Armatures.SKELETON);
        Armatures.registerEntityTypeArmature(ModEntityTypes.CORPOR.value(), Armatures.SKELETON);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(RegisterPatchedRenderersEvent.AddEntity event) {
        EntityType<Wex> wex = ModEntityTypes.WEX.value();
        EntityType<WarpedEnderMan> warpedEnderman = ModEntityTypes.WARPED_ENDERMAN.value();
        EntityType<PiglinHunter> piglinHunter = ModEntityTypes.PIGLIN_HUNTER.value();
        EntityType<PiglinPrisoner> piglinPrisoner = ModEntityTypes.PIGLIN_PRISONER.value();
        EntityType<Wraither> wraither = ModEntityTypes.WRAITHER.value();
        EntityType<WitherSkeletonKnight> knight = ModEntityTypes.WITHER_SKELETON_KNIGHT.value();
        EntityType<Corpor> corpor = ModEntityTypes.CORPOR.value();

        event.addPatchedEntityRenderer(wex, entityType -> new PWexRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(warpedEnderman, entityType -> new PWarpedEnderManRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(piglinHunter, entityType -> new PPiglinHunterRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(piglinPrisoner, entityType -> new PPiglinPrisonerRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(wraither, entityType -> new PWraitherRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(knight, entityType -> new PWitherSkeletonKnightRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(corpor, entityType -> new PCorporRenderer(event.getContext(), entityType));
    }
}
