package com.payangar.epicfightcompat.compat.eternalnether.client;

import fuzs.eternalnether.client.model.CorporModel;
import fuzs.eternalnether.world.entity.monster.Corpor;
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
 * Patched renderer for Eternal Nether's Corpor. The Corpor uses a custom
 * {@link CorporModel} (HumanoidModel with a 9x10x6 head) which we bake into an
 * EF SkinnedMesh via {@link HumanoidModelBaker#VANILLA_TRANSFORMER}. The mod's
 * texture is preserved automatically because EF pulls it from the original
 * {@code CorporRenderer.getTextureLocation} at render time.
 *
 * <p>The vanilla {@code HumanoidMobRenderer} contributes {@code ItemInHandLayer}
 * and {@code CustomHeadLayer}, so the patched equivalents are wired here to
 * drive equipped items along the EF armature.
 */
public class PCorporRenderer extends PatchedLivingEntityRenderer<Corpor, WitherSkeletonPatch<Corpor>,
        CorporModel, HumanoidMobRenderer<Corpor, CorporModel>, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PCorporRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        CorporModel model = new CorporModel(CorporModel.createBodyLayer().bakeRoot());
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/corpor"),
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
