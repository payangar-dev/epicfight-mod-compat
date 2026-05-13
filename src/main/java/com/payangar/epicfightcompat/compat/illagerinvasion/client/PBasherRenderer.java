package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fuzs.illagerinvasion.world.entity.monster.Basher;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.entity.PIllagerRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.MobPatch;

/**
 * Basher is a melee {@link net.minecraft.world.entity.monster.AbstractIllager} with no
 * extra geometry beyond the vanilla {@link IllagerModel}, so we ride EF's stock
 * {@code Meshes.ILLAGER} and inherit {@link PIllagerRenderer}'s layer setup wholesale.
 *
 * <p>We mirror EF's own {@code PVindicatorRenderer} behavior of only drawing the
 * held item while aggressive — the vanilla mod renderer hides it otherwise, and
 * the default {@link PatchedItemInHandLayer} would show it unconditionally.
 */
public class PBasherRenderer extends PIllagerRenderer<Basher, MobPatch<Basher>> {
    public PBasherRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);
        this.addPatchedLayerAlways(ItemInHandLayer.class, new PatchedItemInHandLayer<Basher, MobPatch<Basher>, IllagerModel<Basher>>() {
            @Override
            public void renderLayer(MobPatch<Basher> entitypatch, Basher entity,
                                    RenderLayer<Basher, IllagerModel<Basher>> originalRenderer,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                    OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
                if (entity.isAggressive()) {
                    super.renderLayer(entitypatch, entity, originalRenderer, poseStack, buffer, packedLight, poses, bob, yRot, xRot, partialTicks);
                }
            }
        });
    }
}
