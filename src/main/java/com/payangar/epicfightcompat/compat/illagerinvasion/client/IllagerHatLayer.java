package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractIllager;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.MobPatch;

/**
 * Renders the {@code hat} sub-part of vanilla {@link IllagerModel} as an overlay
 * on top of EF's stock {@code Meshes.ILLAGER}. The stock mesh's {@code head} part
 * carries only the base head cube + nose -- the hat cube (the bandit-style hood
 * at {@code texOffs(32, 0)}) is missing -- so illagers whose vanilla renderer
 * sets {@code this.model.getHat().visible = true} (Illusioner, Provoker, Archivist)
 * lose their hood under the EF pipeline.
 *
 * <p>The hat ModelPart is fetched from a freshly baked {@link IllagerModel}
 * instance so its cube geometry and UV layout are exactly what the mod renderer
 * would draw. We attach it to the EF {@code Head} joint with the standard
 * joint-pose + Y-flip transform (same recipe as {@code RenderOriginalModelLayer}),
 * so the hood follows EF combat animations.
 *
 * <p>Generic over the entity type {@code E} so the layer can be reused across
 * Illusioner / Archivist / Provoker -- only the {@link ModelLayerLocation} (which
 * picks the texture-baked layer) and the texture (handled by the entity's stock
 * renderer at draw time) differ between them.
 */
public class IllagerHatLayer<E extends AbstractIllager, T extends MobPatch<E>>
        extends PatchedLayer<E, T, IllagerModel<E>, net.minecraft.client.renderer.entity.layers.RenderLayer<E, IllagerModel<E>>> {

    private final IllagerModel<E> model;
    private final java.util.function.Function<E, ResourceLocation> textureLocation;

    public IllagerHatLayer(EntityModelSet modelSet, ModelLayerLocation layer,
                            java.util.function.Function<E, ResourceLocation> textureLocation) {
        this.model = new IllagerModel<>(modelSet.bakeLayer(layer));
        this.model.getHat().visible = true;
        this.textureLocation = textureLocation;
    }

    @Override
    protected void renderLayer(T entitypatch, E entity,
                                net.minecraft.client.renderer.entity.layers.RenderLayer<E, IllagerModel<E>> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        OpenMatrix4f headJoint = poses[entitypatch.getArmature().searchJointByName("Head").getId()];

        poseStack.pushPose();
        MathUtils.mulStack(poseStack, headJoint);
        poseStack.scale(-1.0F, -1.0F, 1.0F);

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(this.textureLocation.apply(entity)));
        this.model.getHat().render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
