package com.payangar.epicfightcompat.compat.variantsandventures.client;

import com.faboslav.variantsandventures.common.client.model.MurkEntityModel;
import com.faboslav.variantsandventures.common.entity.mob.MurkEntity;
import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.EmptyLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.SkeletonPatch;

/**
 * Patched renderer for V&V Murk. Bakes two meshes -- one with corals visible,
 * one without -- and picks the right one at render time based on the Murk's
 * {@code isSheared()} flag. This restores the corals (kelp-like growth on the
 * head) that we previously had to crop out of the texture because the EF
 * BIPED mesh doesn't include those custom parts.
 *
 * <p>Per-variant textures (murk_kelp / murk_seagrass / etc.) are resolved
 * automatically by EF through the original {@code MurkEntityRenderer.getTextureLocation}.
 */
public class PMurkRenderer extends PatchedLivingEntityRenderer<MurkEntity, SkeletonPatch<MurkEntity>,
        MurkEntityModel, HumanoidMobRenderer<MurkEntity, MurkEntityModel>, SkinnedMesh> {

    private static final ModelLayerLocation MURK_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("variantsandventures", "murk"), "main");

    private final AssetAccessor<SkinnedMesh> meshWithCorals;
    private final AssetAccessor<SkinnedMesh> meshNoCorals;

    public PMurkRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        this.meshWithCorals = bake(context, false);
        this.meshNoCorals = bake(context, true);

        this.addPatchedLayer(HumanoidArmorLayer.class, new EmptyLayer<>());
    }

    private static AssetAccessor<SkinnedMesh> bake(EntityRendererProvider.Context context, boolean sheared) {
        // bakeLayer returns a fresh ModelPart tree each call, so the two meshes
        // don't share mutable state (toggling visibility on one would otherwise
        // leak into the other).
        ModelPart part = context.getModelSet().bakeLayer(MURK_LAYER);
        if (sheared) {
            ModelPart corals = part.getChild("head").getChild("corals");
            corals.visible = false;
            corals.getChild("coral1").visible = false;
            corals.getChild("coral2").visible = false;
        }
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(new MurkEntityModel(part));
        String idPath = sheared ? "entity/murk_sheared" : "entity/murk";
        return new BakedMeshAccessor(ResourceLocation.fromNamespaceAndPath("epicfightcompat", idPath), baked);
    }

    @Override
    public AssetAccessor<SkinnedMesh> getMeshProvider(SkeletonPatch<MurkEntity> entitypatch) {
        return entitypatch.getOriginal().isSheared() ? this.meshNoCorals : this.meshWithCorals;
    }

    @Override
    protected float getDefaultLayerHeightCorrection() {
        return 0.75F;
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.meshWithCorals;
    }
}
