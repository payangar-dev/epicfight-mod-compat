package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fuzs.illagerinvasion.world.entity.monster.Surrendered;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.client.mesh.HumanoidMesh;
import yesman.epicfight.client.renderer.patched.entity.PHumanoidRenderer;
import yesman.epicfight.world.capabilities.entitypatch.mob.SkeletonPatch;

/**
 * Surrendered is a {@link net.minecraft.world.entity.monster.Skeleton} subclass that
 * the mod renderer draws at 0.85x scale with a -0.35 Y render offset, giving it a
 * smaller, hunched silhouette compared to a vanilla skeleton. EF normally
 * inherits its scale from the patch's armature without consulting the vanilla
 * renderer's {@code scale()} / {@code getRenderOffset()} hooks, so we re-apply the
 * same transforms in {@link #mulPoseStack} after the standard biped setup.
 *
 * <p>Both the idle and "charging" textures are provided by the mod's
 * {@code getTextureLocation}, so EF picks the right one automatically through its
 * {@code invokeGetRenderType(...)} hook.
 */
public class PSurrenderedRenderer extends PHumanoidRenderer<Surrendered, SkeletonPatch<Surrendered>,
        SkeletonModel<Surrendered>, HumanoidMobRenderer<Surrendered, SkeletonModel<Surrendered>>, HumanoidMesh> {

    public PSurrenderedRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(Meshes.SKELETON, context, entityType);
    }

    @Override
    public void mulPoseStack(PoseStack poseStack, Armature armature, Surrendered entity,
                              SkeletonPatch<Surrendered> entitypatch, float partialTicks) {
        super.mulPoseStack(poseStack, armature, entity, entitypatch, partialTicks);
        poseStack.translate(0.0F, -0.35F, 0.0F);
        poseStack.scale(0.85F, 0.85F, 0.85F);
    }
}
