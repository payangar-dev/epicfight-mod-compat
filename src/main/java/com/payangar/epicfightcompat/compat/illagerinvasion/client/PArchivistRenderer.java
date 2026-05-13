package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fuzs.illagerinvasion.world.entity.monster.Archivist;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.entity.PIllagerRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.EvokerPatch;

/**
 * Archivist is a spellcaster with a floating book at its back and an iconic
 * hood. Rides EF's stock {@code Meshes.ILLAGER} (via {@link PIllagerRenderer})
 * so the {@code ILLAGER_IDLE} crossed-arm pose lands correctly through the
 * Shoulder joint bindings -- a custom bake would miss that.
 *
 * <p>Two overlays restore what {@code Meshes.ILLAGER} drops:
 * <ul>
 *   <li>{@link ArchivistBookLayer} mirrors the mod's floating-book pass
 *       (rear-of-body translate + 270° Y rotation, side pan + 30° forward tilt
 *       while casting).</li>
 *   <li>{@link IllagerHatLayer} draws the {@code hat} ModelPart of the vanilla
 *       {@code IllagerModel} -- the EF mesh's head part lacks the hat cube, so
 *       the hood would otherwise disappear under the patched pipeline.</li>
 * </ul>
 */
public class PArchivistRenderer extends PIllagerRenderer<Archivist, EvokerPatch<Archivist>> {
    private static final ResourceLocation ARCHIVIST_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("illagerinvasion", "textures/entity/archivist.png");

    public PArchivistRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);
        this.addPatchedLayerAlways(ItemInHandLayer.class, new PatchedItemInHandLayer<Archivist, EvokerPatch<Archivist>, IllagerModel<Archivist>>() {
            @Override
            public void renderLayer(EvokerPatch<Archivist> entitypatch, Archivist entity,
                                    RenderLayer<Archivist, IllagerModel<Archivist>> originalRenderer,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                    OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
                if (entity.isCastingSpell()) {
                    super.renderLayer(entitypatch, entity, originalRenderer, poseStack, buffer, packedLight, poses, bob, yRot, xRot, partialTicks);
                }
            }
        });
        this.addCustomLayer(new ArchivistBookLayer(context.getModelSet()));
        this.addCustomLayer(new IllagerHatLayer<>(context.getModelSet(), ModelLayers.EVOKER, archivist -> ARCHIVIST_TEXTURE));
    }
}
