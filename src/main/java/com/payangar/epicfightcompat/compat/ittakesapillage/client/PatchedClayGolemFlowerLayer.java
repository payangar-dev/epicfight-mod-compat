package com.payangar.epicfightcompat.compat.ittakesapillage.client;

import com.izofar.takesapillage.common.client.render.entity.model.ClayGolemModel;
import com.izofar.takesapillage.common.client.render.entity.renderer.layer.ClayGolemFlowerLayer;
import com.izofar.takesapillage.common.entity.ClayGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.payangar.epicfightcompat.compat.ittakesapillage.ClayGolemPatch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;

/**
 * Replicates the mod's flower-offering visual: when {@code getOfferFlowerTick() > 0}
 * the clay golem holds a poppy block in its right hand. Under the EF rig we
 * attach the block to the iron-golem armature's {@code RA4} joint (the right
 * arm hand) rather than to the {@code ClayGolemModel.getFlowerHoldingArm()}
 * ModelPart -- the model's setupAnim is bypassed by EF, so the model-part
 * pose is stuck at initial pose and would render the flower in the wrong
 * spot.
 *
 * <p>The local-space transform applied after the joint matrix is a best-effort
 * port of the mod's original offset ({@code Axis.XP.-90deg} + half-block
 * centering + 0.5x scale), translated to drop the poppy below the hand pivot.
 * Iron-golem arm geometry differs from clay-golem arm geometry, so the poppy
 * position may need visual tuning. The block is rendered through the standard
 * block renderer so it picks up the level's light.
 */
public class PatchedClayGolemFlowerLayer extends PatchedLayer<ClayGolem, ClayGolemPatch,
        ClayGolemModel, ClayGolemFlowerLayer> {

    @Override
    protected void renderLayer(ClayGolemPatch entitypatch, ClayGolem clayGolem,
                                ClayGolemFlowerLayer vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
        if (clayGolem.getOfferFlowerTick() == 0 || clayGolem.isInvisible()) {
            return;
        }

        OpenMatrix4f armJoint = poses[entitypatch.getArmature().searchJointByName("RA4").getId()];

        poseStack.pushPose();
        MathUtils.mulStack(poseStack, armJoint);
        poseStack.scale(-1.0F, -1.0F, 1.0F);

        poseStack.translate(0.0D, 0.4D, 0.0D);
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
        poseStack.translate(-0.5D, -0.5D, -0.5D);

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                Blocks.POPPY.defaultBlockState(), poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
    }
}
