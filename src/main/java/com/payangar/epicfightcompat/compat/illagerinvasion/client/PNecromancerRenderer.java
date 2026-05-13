package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fuzs.illagerinvasion.client.render.entity.layers.NecromancerShieldLayer;
import fuzs.illagerinvasion.world.entity.monster.Necromancer;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.entity.PIllagerRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.EvokerPatch;

/**
 * Necromancer is a {@link net.minecraft.world.entity.monster.SpellcasterIllager}
 * with two extras vs vanilla evoker: a hat hidden by default and an
 * {@link NecromancerShieldLayer} that activates while powered. The mod renderer
 * forces {@code model.hat.visible = false}, but our pipeline can't propagate that
 * to the EF mesh — the hat-region UVs in the necromancer texture are blank, so
 * the EF mesh's head will simply sample empty pixels there and the hat geometry
 * stays invisible regardless.
 *
 * <p>The shield swirl is forwarded to {@link NecromancerShieldPatchedLayer} which
 * redraws the EF mesh with {@code RenderType.energySwirl} at the same UV offset
 * function the mod uses.
 */
public class PNecromancerRenderer extends PIllagerRenderer<Necromancer, EvokerPatch<Necromancer>> {
    public PNecromancerRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);
        this.addPatchedLayerAlways(ItemInHandLayer.class, new PatchedItemInHandLayer<Necromancer, EvokerPatch<Necromancer>, IllagerModel<Necromancer>>() {
            @Override
            public void renderLayer(EvokerPatch<Necromancer> entitypatch, Necromancer entity,
                                    RenderLayer<Necromancer, IllagerModel<Necromancer>> originalRenderer,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                    OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
                if (entity.isCastingSpell()) {
                    super.renderLayer(entitypatch, entity, originalRenderer, poseStack, buffer, packedLight, poses, bob, yRot, xRot, partialTicks);
                }
            }
        });
        this.addPatchedLayer(NecromancerShieldLayer.class, new NecromancerShieldPatchedLayer(Meshes.ILLAGER));
    }
}
