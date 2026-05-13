package com.payangar.epicfightcompat.compat.eternalnether.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fuzs.eternalnether.client.renderer.entity.layers.ModCarriedBlockLayer;
import fuzs.eternalnether.world.entity.monster.WarpedEnderMan;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EndermanModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.level.block.state.BlockState;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.EndermanPatch;

/**
 * Mirror of Eternal Nether's {@link ModCarriedBlockLayer} for the EF render
 * pipeline. The transform math is copied verbatim from the mod's layer; it is
 * applied in entity-local space (no armature joint chained in), which matches
 * vanilla behaviour where the carried block sits at the enderman's chest
 * regardless of arm animation.
 */
public class CarriedBlockPatchedLayer extends PatchedLayer<EnderMan, EndermanPatch,
        EndermanModel<EnderMan>, ModCarriedBlockLayer<EnderMan, EndermanModel<EnderMan>>> {

    @Override
    protected void renderLayer(EndermanPatch entitypatch, EnderMan enderMan,
                                ModCarriedBlockLayer<EnderMan, EndermanModel<EnderMan>> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        if (!(enderMan instanceof WarpedEnderMan warped)) {
            return;
        }
        BlockState blockState = warped.getCarriedBlock();
        if (blockState == null) {
            return;
        }
        BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.6875D, -0.75D);
        poseStack.mulPose(Axis.XP.rotationDegrees(20.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
        poseStack.translate(0.25D, 0.1875D, 0.25D);
        poseStack.scale(-0.5F, -0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        blockRenderer.renderSingleBlock(blockState, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
