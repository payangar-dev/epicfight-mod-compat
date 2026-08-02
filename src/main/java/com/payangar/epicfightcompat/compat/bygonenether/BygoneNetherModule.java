package com.payangar.epicfightcompat.compat.bygonenether;

import com.izofar.bygonenether.init.ModEntityTypes;
import com.izofar.bygonenether.entity.Corpor;
import com.izofar.bygonenether.entity.WarpedEnderMan;
import com.izofar.bygonenether.entity.Wex;
import com.izofar.bygonenether.entity.WitherSkeletonKnight;
import com.izofar.bygonenether.entity.Wraither;
import com.izofar.bygonenether.entity.PiglinHunter;
import com.izofar.bygonenether.entity.PiglinPrisoner;
import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightPatchHelper;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.bygonenether.client.PCorporRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PPiglinHunterRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PPiglinPrisonerRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PWarpedEnderManRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PWexRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PWitherSkeletonKnightRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PWraitherRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.world.capabilities.entitypatch.mob.EndermanPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.PiglinPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.VexPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.WitherSkeletonPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.ZombiePatch;

/**
 * Bygone Nether compat module. Drives everything from Java -- no datapack JSON --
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
public final class BygoneNetherModule implements CompatModule {
    private static final String MOD_ID = "bygonenether";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        EpicFightAttributeHelper.common(ModEntityTypes.WEX.get(), event);
        EpicFightAttributeHelper.common(ModEntityTypes.WARPED_ENDERMAN.get(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.PIGLIN_HUNTER.get(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.PIGLIN_PRISONER.get(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.WRAITHER.get(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.WITHER_SKELETON_KNIGHT.get(), event);
        EpicFightAttributeHelper.humanoid(ModEntityTypes.CORPOR.get(), event);
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        EntityType<Wraither> wraither = ModEntityTypes.WRAITHER.get();
        EntityType<WitherSkeletonKnight> knight = ModEntityTypes.WITHER_SKELETON_KNIGHT.get();
        EntityType<Corpor> corpor = ModEntityTypes.CORPOR.get();
        EntityType<PiglinPrisoner> prisoner = ModEntityTypes.PIGLIN_PRISONER.get();

        // Generic patches on PathfinderMob -- clean type-safe registration.
        EpicFightPatchHelper.registerEntityPatch(event, wraither, WitherSkeletonPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, knight, WitherSkeletonPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, corpor, WitherSkeletonPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, prisoner, ZombiePatch::new);

        // VexPatch, EndermanPatch and PiglinPatch are bound to their fixed
        // vanilla type (Vex, EnderMan, Piglin). Bygone Nether's Wex,
        // WarpedEnderMan and PiglinHunter extend exactly those, so the cast EF
        // performs when it attaches the patch succeeds at runtime.
        EpicFightPatchHelper.registerEntityPatch(event, ModEntityTypes.WEX.get(), VexPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, ModEntityTypes.WARPED_ENDERMAN.get(), EndermanPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, ModEntityTypes.PIGLIN_HUNTER.get(), PiglinPatch::new);
    }

    @Override
    public void registerArmatures() {
        Armatures.registerEntityTypeArmature(ModEntityTypes.WEX.get(), Armatures.BIPED);
        // ENDERMAN armature pairs with the stock Meshes.ENDERMAN we ride in
        // PWarpedEnderManRenderer; BIPED-baked custom mesh would mismatch its
        // joint indices (BIPED Head=9 vs ENDERMAN Head=15, etc.).
        Armatures.registerEntityTypeArmature(ModEntityTypes.WARPED_ENDERMAN.get(), Armatures.ENDERMAN);
        // PIGLIN armature pairs with stock Meshes.PIGLIN used by both piglin
        // renderers (Hunter has a custom HumanoidModel bake that still aligns
        // with BIPED IDs -- but since PIGLIN extends HumanoidArmature with the
        // same joint name->index layout for the core biped joints, both work).
        Armatures.registerEntityTypeArmature(ModEntityTypes.PIGLIN_HUNTER.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(ModEntityTypes.PIGLIN_PRISONER.get(), Armatures.PIGLIN);
        Armatures.registerEntityTypeArmature(ModEntityTypes.WRAITHER.get(), Armatures.SKELETON);
        Armatures.registerEntityTypeArmature(ModEntityTypes.WITHER_SKELETON_KNIGHT.get(), Armatures.SKELETON);
        Armatures.registerEntityTypeArmature(ModEntityTypes.CORPOR.get(), Armatures.SKELETON);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(PatchedRenderersEvent.Add event) {
        EntityType<Wex> wex = ModEntityTypes.WEX.get();
        EntityType<WarpedEnderMan> warpedEnderman = ModEntityTypes.WARPED_ENDERMAN.get();
        EntityType<PiglinHunter> piglinHunter = ModEntityTypes.PIGLIN_HUNTER.get();
        EntityType<PiglinPrisoner> piglinPrisoner = ModEntityTypes.PIGLIN_PRISONER.get();
        EntityType<Wraither> wraither = ModEntityTypes.WRAITHER.get();
        EntityType<WitherSkeletonKnight> knight = ModEntityTypes.WITHER_SKELETON_KNIGHT.get();
        EntityType<Corpor> corpor = ModEntityTypes.CORPOR.get();

        event.addPatchedEntityRenderer(wex, entityType -> new PWexRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(warpedEnderman, entityType -> new PWarpedEnderManRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(piglinHunter, entityType -> new PPiglinHunterRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(piglinPrisoner, entityType -> new PPiglinPrisonerRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(wraither, entityType -> new PWraitherRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(knight, entityType -> new PWitherSkeletonKnightRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(corpor, entityType -> new PCorporRenderer(event.getContext(), entityType));
    }
}
