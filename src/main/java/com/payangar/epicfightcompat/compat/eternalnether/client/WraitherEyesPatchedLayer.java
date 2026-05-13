package com.payangar.epicfightcompat.compat.eternalnether.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fuzs.eternalnether.client.renderer.entity.layers.WitherGlowLayer;
import fuzs.eternalnether.world.entity.monster.Wraither;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.WitherSkeletonPatch;

/**
 * Mirrors Eternal Nether's {@code WitherGlowLayer}: full-bright eye overlay drawn
 * only when the Wraither is in its "possessed" state. We draw the eye texture on
 * the EF skeleton mesh so the glow tracks the patched head joint instead of the
 * vanilla model's head.
 */
public class WraitherEyesPatchedLayer extends PatchedLayer<Wraither, WitherSkeletonPatch<Wraither>,
        SkeletonModel<Wraither>, WitherGlowLayer<Wraither, SkeletonModel<Wraither>>> {

    private static final ResourceLocation EYE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("eternalnether", "textures/entity/skeleton/wraither_eyes.png");
    private static final RenderType RENDER_TYPE = RenderType.eyes(EYE_TEXTURE);

    private final AssetAccessor<? extends SkinnedMesh> mesh;

    public WraitherEyesPatchedLayer(AssetAccessor<? extends SkinnedMesh> mesh) {
        this.mesh = mesh;
    }

    @Override
    protected void renderLayer(WitherSkeletonPatch<Wraither> entitypatch, Wraither wraither,
                                WitherGlowLayer<Wraither, SkeletonModel<Wraither>> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        if (!wraither.isPossessed()) {
            return;
        }
        SkinnedMesh meshAsset = this.mesh.get();
        if (meshAsset == null) {
            return;
        }
        meshAsset.draw(poseStack, buffer, RENDER_TYPE, 15728640, 1.0F, 1.0F, 1.0F, 1.0F,
                OverlayTexture.NO_OVERLAY, entitypatch.getArmature(), poses);
    }
}
