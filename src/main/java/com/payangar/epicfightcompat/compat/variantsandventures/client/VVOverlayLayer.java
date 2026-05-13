package com.payangar.epicfightcompat.compat.variantsandventures.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

/**
 * Generic V&V overlay layer: draws a pre-baked outer mesh (HumanoidModel with
 * the +0.25 deformation that V&V uses for Gelid/Thicket) on top of the main EF
 * mesh, using the per-mob overlay texture. Mirrors what
 * {@code GelidOverlayFeatureRenderer} / {@code ThicketOverlayFeatureRenderer}
 * do for the vanilla model, but drives the EF armature so the overlay tracks
 * the patched animations.
 */
public class VVOverlayLayer<E extends LivingEntity, T extends LivingEntityPatch<E>, M extends net.minecraft.client.model.EntityModel<E>> extends PatchedLayer<E, T, M, RenderLayer<E, M>> {
    private final AssetAccessor<? extends SkinnedMesh> outerMesh;
    private final ResourceLocation texture;

    public VVOverlayLayer(AssetAccessor<? extends SkinnedMesh> outerMesh, ResourceLocation texture) {
        this.outerMesh = outerMesh;
        this.texture = texture;
    }

    @Override
    protected void renderLayer(T entitypatch, E entityliving, RenderLayer<E, M> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        if (entityliving.isInvisible()) {
            return;
        }
        SkinnedMesh mesh = this.outerMesh.get();
        if (mesh == null) {
            return;
        }
        mesh.initialize();
        mesh.draw(poseStack, buffer, RenderType.entityCutoutNoCull(this.texture), packedLight,
                1.0F, 1.0F, 1.0F, 1.0F,
                LivingEntityRenderer.getOverlayCoords(entityliving, 0.0F),
                entitypatch.getArmature(), poses);
    }
}
