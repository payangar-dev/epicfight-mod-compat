package com.payangar.epicfightcompat.compat.quark.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.violetmoon.quark.content.mobs.client.layer.forgotten.ForgottenEyesLayer;
import org.violetmoon.quark.content.mobs.entity.Forgotten;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.WitherSkeletonPatch;

/**
 * Mirrors Quark's {@link ForgottenEyesLayer}: full-bright eye overlay drawn
 * on the patched skeleton mesh so the glow tracks the EF head joint instead
 * of the vanilla model's head.
 */
public class ForgottenEyesPatchedLayer extends PatchedLayer<Forgotten, WitherSkeletonPatch<Forgotten>,
        SkeletonModel<Forgotten>, ForgottenEyesLayer<Forgotten, SkeletonModel<Forgotten>>> {

    private static final ResourceLocation EYE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("quark", "textures/model/entity/forgotten/eye.png");
    private static final RenderType RENDER_TYPE = RenderType.eyes(EYE_TEXTURE);

    private final AssetAccessor<? extends SkinnedMesh> mesh;

    public ForgottenEyesPatchedLayer(AssetAccessor<? extends SkinnedMesh> mesh) {
        this.mesh = mesh;
    }

    @Override
    protected void renderLayer(WitherSkeletonPatch<Forgotten> entitypatch, Forgotten forgotten,
                                ForgottenEyesLayer<Forgotten, SkeletonModel<Forgotten>> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        SkinnedMesh meshAsset = this.mesh.get();
        if (meshAsset == null) {
            return;
        }
        meshAsset.draw(poseStack, buffer, RENDER_TYPE, 15728640, 1.0F, 1.0F, 1.0F, 1.0F,
                OverlayTexture.NO_OVERLAY, entitypatch.getArmature(), poses);
    }
}
