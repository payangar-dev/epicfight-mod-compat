package com.payangar.epicfightcompat.compat.guardvillagers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.payangar.epicfightcompat.compat.guardvillagers.patch.GuardPatch;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import tallestegg.guardvillagers.common.entities.Guard;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.events.engine.RenderEngine;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;

/**
 * Variant of {@code PatchedItemInHandLayer} that suppresses the off-hand item
 * when the Guard wields a projectile weapon (bow / crossbow). The EF armature
 * pulls the off-hand close to the mainhand to support ranged poses, which
 * leaves the shield model floating in odd places (typically clipping into the
 * head). Hiding the shield in that case matches the visual rule the vanilla
 * Guard renderer follows via its {@code ArmPose} switching.
 */
public class GuardItemInHandLayer extends PatchedLayer<Guard, GuardPatch, HumanoidModel<Guard>, RenderLayer<Guard, HumanoidModel<Guard>>> {
    @Override
    protected void renderLayer(GuardPatch entitypatch, Guard guard, RenderLayer<Guard, HumanoidModel<Guard>> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        ItemStack mainHand = guard.getMainHandItem();
        if (!mainHand.isEmpty() && entitypatch.isMainhandItemValid()) {
            RenderEngine.getInstance().getItemRenderer(mainHand)
                    .renderItemInHand(mainHand, entitypatch, InteractionHand.MAIN_HAND, poses, buffer, poseStack, packedLight, partialTicks);
        }

        ItemStack offHand = guard.getOffhandItem();
        if (offHand.isEmpty() || !entitypatch.isOffhandItemValid()) {
            return;
        }
        if (mainHand.getItem() instanceof ProjectileWeaponItem) {
            return;
        }
        RenderEngine.getInstance().getItemRenderer(offHand)
                .renderItemInHand(offHand, entitypatch, InteractionHand.OFF_HAND, poses, buffer, poseStack, packedLight, partialTicks);
    }
}
