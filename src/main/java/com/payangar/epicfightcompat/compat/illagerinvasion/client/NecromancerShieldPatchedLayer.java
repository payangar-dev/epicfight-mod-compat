package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fuzs.illagerinvasion.client.render.entity.layers.NecromancerShieldLayer;
import fuzs.illagerinvasion.world.entity.monster.Necromancer;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.EvokerPatch;

/**
 * Mirrors {@link NecromancerShieldLayer}: an energy-swirl overlay that draws while
 * the Necromancer is in its "powered" (shielded) state. The mod's layer renders
 * the swirl on its own {@link IllagerModel} bake; we redraw it on the EF illager
 * mesh so the overlay tracks the patched skeleton instead of the original vanilla
 * pose. The xOffset oscillation matches the mod's {@code xOffset(partialAge)}
 * function so the swirl pans the same way.
 */
public class NecromancerShieldPatchedLayer extends PatchedLayer<Necromancer, EvokerPatch<Necromancer>,
        IllagerModel<Necromancer>, NecromancerShieldLayer> {

    private static final ResourceLocation SHIELD_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("illagerinvasion", "textures/entity/necromancer_armor1.png");

    private final AssetAccessor<? extends SkinnedMesh> mesh;

    public NecromancerShieldPatchedLayer(AssetAccessor<? extends SkinnedMesh> mesh) {
        this.mesh = mesh;
    }

    @Override
    protected void renderLayer(EvokerPatch<Necromancer> entitypatch, Necromancer necromancer,
                                NecromancerShieldLayer vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        if (!necromancer.isPowered()) {
            return;
        }
        SkinnedMesh meshAsset = this.mesh.get();
        if (meshAsset == null) {
            return;
        }
        float partialAge = necromancer.tickCount + partialTicks;
        float xOffset = Mth.cos(partialAge * 0.2F) * 0.2F;
        float yOffset = partialAge * 0.01F;
        RenderType renderType = RenderType.energySwirl(SHIELD_TEXTURE, xOffset, yOffset);
        meshAsset.draw(poseStack, buffer, renderType, packedLight, 0.5F, 0.5F, 0.5F, 1.0F,
                OverlayTexture.NO_OVERLAY, entitypatch.getArmature(), poses);
    }
}
