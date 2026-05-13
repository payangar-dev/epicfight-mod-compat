package com.payangar.epicfightcompat.compat.eternalnether.client;

import fuzs.eternalnether.client.model.WitherSkeletonKnightModel;
import fuzs.eternalnether.world.entity.monster.WitherSkeletonKnight;
import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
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
import yesman.epicfight.world.capabilities.entitypatch.mob.WitherSkeletonPatch;

/**
 * Patched renderer for the Wither Skeleton Knight. The custom model carries
 * "bodywear" / "armwear" / "legwear" sub-parts as children of the standard
 * HumanoidModel parts, so {@link HumanoidModelBaker#VANILLA_TRANSFORMER} walks
 * them recursively and they get bound to the correct biped joints automatically.
 *
 * <p>The Knight wields melee weapons and a shield. Its vanilla renderer
 * inherits {@code ItemInHandLayer} and {@code CustomHeadLayer} from
 * {@code HumanoidMobRenderer}, so the patched equivalents will fire and drive
 * the equipped items along the EF armature.
 */
public class PWitherSkeletonKnightRenderer extends PatchedLivingEntityRenderer<WitherSkeletonKnight, WitherSkeletonPatch<WitherSkeletonKnight>,
        WitherSkeletonKnightModel, HumanoidMobRenderer<WitherSkeletonKnight, WitherSkeletonKnightModel>, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PWitherSkeletonKnightRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        WitherSkeletonKnightModel model = new WitherSkeletonKnightModel(
                WitherSkeletonKnightModel.createBodyLayer().bakeRoot());
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/wither_skeleton_knight"),
                baked);

        this.addPatchedLayer(ItemInHandLayer.class, new PatchedItemInHandLayer<>());
        this.addPatchedLayer(CustomHeadLayer.class, new PatchedHeadLayer<>());
    }

    @Override
    protected float getDefaultLayerHeightCorrection() {
        return 0.75F;
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
