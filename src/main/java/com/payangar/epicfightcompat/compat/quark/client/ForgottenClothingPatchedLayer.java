package com.payangar.epicfightcompat.compat.quark.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.violetmoon.quark.content.mobs.client.layer.forgotten.ForgottenClothingLayer;
import org.violetmoon.quark.content.mobs.entity.Forgotten;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.WitherSkeletonPatch;

/**
 * Mirrors Quark's {@link ForgottenClothingLayer}: a translucent overlay using
 * the stray "outer layer" geometry inflated above the skeleton body. We bake
 * that geometry into an EF mesh once in the renderer and draw it here with
 * the Forgotten clothing texture on the patched armature.
 */
public class ForgottenClothingPatchedLayer extends PatchedLayer<Forgotten, WitherSkeletonPatch<Forgotten>,
        SkeletonModel<Forgotten>, ForgottenClothingLayer<Forgotten, SkeletonModel<Forgotten>>> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("quark", "textures/model/entity/forgotten/overlay.png");
    private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(TEXTURE);

    private final AssetAccessor<? extends SkinnedMesh> mesh;

    public ForgottenClothingPatchedLayer(AssetAccessor<? extends SkinnedMesh> mesh) {
        this.mesh = mesh;
    }

    @Override
    protected void renderLayer(WitherSkeletonPatch<Forgotten> entitypatch, Forgotten forgotten,
                                ForgottenClothingLayer<Forgotten, SkeletonModel<Forgotten>> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        SkinnedMesh meshAsset = this.mesh.get();
        if (meshAsset == null) {
            return;
        }
        meshAsset.draw(poseStack, buffer, RENDER_TYPE, packedLight, 1.0F, 1.0F, 1.0F, 1.0F,
                OverlayTexture.NO_OVERLAY, entitypatch.getArmature(), poses);
    }
}
