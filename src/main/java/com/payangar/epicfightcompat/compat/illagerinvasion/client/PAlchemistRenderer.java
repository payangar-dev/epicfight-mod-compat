package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import fuzs.illagerinvasion.client.init.ClientModRegistry;
import fuzs.illagerinvasion.client.model.BrimmedHatIllagerEntityModel;
import fuzs.illagerinvasion.world.entity.monster.Alchemist;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedHeadLayer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.VindicatorPatch;

/**
 * Patched renderer for Alchemist. Bakes the mod's
 * {@link BrimmedHatIllagerEntityModel} (the wide-brim disk is a child of the head
 * part) into a SkinnedMesh; the hat follows the HEAD joint via recursive bake.
 *
 * <p>{@link VindicatorPatch} provides the melee fallback animations. The mod's
 * {@code PotionBowAttackGoal} survives goal-stripping and keeps the ranged
 * potion-throw behavior alive (EF only removes
 * {@code Melee/Ranged/AnimatedAttackGoal}, not custom goals).
 */
public class PAlchemistRenderer extends PatchedLivingEntityRenderer<Alchemist, VindicatorPatch<Alchemist>,
        BrimmedHatIllagerEntityModel<Alchemist>, MobRenderer<Alchemist, BrimmedHatIllagerEntityModel<Alchemist>>, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PAlchemistRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        BakedAlchemistModel model = new BakedAlchemistModel(context.bakeLayer(ClientModRegistry.BRIM_HAT_ILLAGER));
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/alchemist"),
                baked);

        this.addPatchedLayer(ItemInHandLayer.class, new PatchedItemInHandLayer<>());
        this.addPatchedLayer(CustomHeadLayer.class, new PatchedHeadLayer<>());
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
