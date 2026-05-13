package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Illusioner;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.entity.PIllagerRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.EvokerPatch;

/**
 * Patched renderer for the vanilla {@link Illusioner}. The Illager Invasion mod
 * adds the {@code illusioner_spawn_egg} item that lets players summon the entity
 * Mojang left unspawnable -- EF doesn't register a patch for it out of the box,
 * so we wire one here under the {@code illagerinvasion} compat module.
 *
 * <p>Rides EF's stock {@code Meshes.ILLAGER} (via {@link PIllagerRenderer}) so
 * the arm vertices stay bound to the {@code Shoulder_*} joints -- which lets the
 * crossed-arms {@code ILLAGER_IDLE} animation reach the arm cubes correctly.
 * Baking the vanilla {@code IllagerModel} ourselves binds arm vertices to
 * {@code Arm_*}/{@code Hand_*} only (see {@code VanillaModelTransformer.LEFT_ARM}),
 * which the animation hits with a less-pronounced rotation -- the arms stay near
 * their T-pose instead of folding across the chest.
 *
 * <p>The vanilla illusioner sets {@code model.getHat().visible = true} for the
 * iconic hood. EF's mesh ships head + nose + jacket but <b>no hat cube</b>, so
 * the hood disappears under the stock pipeline. {@link IllagerHatLayer} restores
 * it by drawing the vanilla {@code IllagerModel}'s hat ModelPart on top of the
 * EF mesh, attached to the patched {@code Head} joint.
 *
 * <p>The 4-clone "Illusion Cast" visual (vanilla renders 4 ghost copies when
 * the illusioner is invisible during a cast) is not replicated -- replicating
 * it requires intercepting {@code render} to call {@code super} once per
 * {@code Illusioner.getIllusionOffsets} entry. Filed as a follow-up if the loss
 * is noticeable in play.
 */
public class PIllusionerRenderer extends PIllagerRenderer<Illusioner, EvokerPatch<Illusioner>> {
    private static final ResourceLocation ILLUSIONER_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/illager/illusioner.png");

    public PIllusionerRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);
        this.addPatchedLayerAlways(ItemInHandLayer.class, new PatchedItemInHandLayer<Illusioner, EvokerPatch<Illusioner>, IllagerModel<Illusioner>>() {
            @Override
            public void renderLayer(EvokerPatch<Illusioner> entitypatch, Illusioner entity,
                                    RenderLayer<Illusioner, IllagerModel<Illusioner>> originalRenderer,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                    OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
                if (entity.isAggressive() || entity.isCastingSpell()) {
                    super.renderLayer(entitypatch, entity, originalRenderer, poseStack, buffer, packedLight, poses, bob, yRot, xRot, partialTicks);
                }
            }
        });
        this.addCustomLayer(new IllagerHatLayer<>(context.getModelSet(), ModelLayers.ILLUSIONER, illusioner -> ILLUSIONER_TEXTURE));
    }
}
