package com.payangar.epicfightcompat.compat.quark.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.MultiBufferSource;
import org.violetmoon.quark.content.mobs.client.layer.forgotten.ForgottenSheathedItemLayer;
import org.violetmoon.quark.content.mobs.entity.Forgotten;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.WitherSkeletonPatch;

/**
 * Wraps Quark's {@link ForgottenSheathedItemLayer}. The vanilla layer renders
 * the sheathed item with entity-local transforms (no joint binding), so the
 * cleanest replay is to delegate to it after putting the PoseStack into the
 * coordinate space the layer was written for.
 *
 * <p>At {@code PatchedLayer.renderLayer} entry the PoseStack sits at the entity
 * feet with Y up and a 180-degree Y rotation already applied (see
 * {@code PatchedEntityRenderer.mulPoseStack}). The vanilla layer was written
 * against {@code LivingEntityRenderer.render}'s coord space: Y-flipped, origin
 * translated to the head. We reproduce that here with the same recipe the EF
 * fallback {@code RenderOriginalModelLayer} uses for unpatched vanilla layers:
 * multiply by the {@code Root} joint matrix, lift by the humanoid renderer's
 * height correction (0.75), then flip Y/X.
 */
public class ForgottenSheathedItemPatchedLayer extends PatchedLayer<Forgotten, WitherSkeletonPatch<Forgotten>,
        SkeletonModel<Forgotten>, ForgottenSheathedItemLayer<SkeletonModel<Forgotten>>> {

    @Override
    protected void renderLayer(WitherSkeletonPatch<Forgotten> entitypatch, Forgotten forgotten,
                                ForgottenSheathedItemLayer<SkeletonModel<Forgotten>> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        if (vanillaLayer == null) {
            return;
        }
        OpenMatrix4f rootMatrix = poses[entitypatch.getArmature().searchJointByName("Root").getId()];
        poseStack.pushPose();
        MathUtils.mulStack(poseStack, rootMatrix);
        poseStack.translate(0.0F, 0.75F, 0.0F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        vanillaLayer.render(poseStack, buffer, packedLight, forgotten,
                forgotten.walkAnimation.position(), forgotten.walkAnimation.speed(),
                partialTicks, bob, yRot, xRot);
        poseStack.popPose();
    }
}
