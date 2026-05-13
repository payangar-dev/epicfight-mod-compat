package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fuzs.illagerinvasion.world.entity.monster.Provoker;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.entity.PIllagerRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.EvokerPatch;

/**
 * Provoker is a {@link net.minecraft.world.entity.monster.SpellcasterIllager} that
 * uses the vanilla {@link IllagerModel} baked from the illusioner layer with the
 * hat part forced visible. The EF illager mesh keeps the same geometric structure,
 * so the hat texture pixels on the mod sprite (texOffs 32,0) land on the mesh's
 * head geometry just like vanilla.
 *
 * <p>Provoker uses {@link EvokerPatch} via the module: it gives the spell-casting
 * arm pose and the illager melee fallback when no spell is active.
 */
public class PProvokerRenderer extends PIllagerRenderer<Provoker, EvokerPatch<Provoker>> {
    public PProvokerRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);
        this.addPatchedLayerAlways(ItemInHandLayer.class, new PatchedItemInHandLayer<Provoker, EvokerPatch<Provoker>, IllagerModel<Provoker>>() {
            @Override
            public void renderLayer(EvokerPatch<Provoker> entitypatch, Provoker entity,
                                    RenderLayer<Provoker, IllagerModel<Provoker>> originalRenderer,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                    OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
                if (entity.isAggressive() || entity.isCastingSpell()) {
                    super.renderLayer(entitypatch, entity, originalRenderer, poseStack, buffer, packedLight, poses, bob, yRot, xRot, partialTicks);
                }
            }
        });
    }
}
