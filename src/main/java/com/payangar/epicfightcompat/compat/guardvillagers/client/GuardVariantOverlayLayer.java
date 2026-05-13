package com.payangar.epicfightcompat.compat.guardvillagers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.payangar.epicfightcompat.compat.guardvillagers.patch.GuardPatch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import tallestegg.guardvillagers.GuardVillagers;
import tallestegg.guardvillagers.common.entities.Guard;
import tallestegg.guardvillagers.configuration.GuardConfig;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;

/**
 * Re-skins the Guard's EF mesh with the per-biome variant texture (plains, snow,
 * jungle, savanna, desert, swamp, taiga). Mirrors what
 * {@code GuardRenderer.GuardVariantLayer} does for the vanilla model, but draws
 * the EF mesh so the overlay follows EF animations.
 *
 * <p>Vanilla layer's {@code render} draws the parent HumanoidModel which is
 * already covered by the EF body pass; we only need the alternate texture pass.
 */
public class GuardVariantOverlayLayer extends PatchedLayer<Guard, GuardPatch, HumanoidModel<Guard>, RenderLayer<Guard, HumanoidModel<Guard>>> {
    private final AssetAccessor<SkinnedMesh> meshProvider;

    public GuardVariantOverlayLayer(AssetAccessor<SkinnedMesh> meshProvider) {
        this.meshProvider = meshProvider;
    }

    @Override
    protected void renderLayer(GuardPatch entitypatch, Guard guard, RenderLayer<Guard, HumanoidModel<Guard>> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        if (guard.isInvisible()) {
            return;
        }

        SkinnedMesh mesh = this.meshProvider.get();
        if (mesh == null) {
            return;
        }

        ResourceLocation variantTexture = resolveVariantTexture(guard);
        RenderType renderType = RenderType.entityCutoutNoCull(variantTexture);
        mesh.draw(poseStack, buffer, renderType, packedLight, 1.0F, 1.0F, 1.0F, 1.0F, OverlayTexture.NO_OVERLAY, entitypatch.getArmature(), poses);
    }

    private static ResourceLocation resolveVariantTexture(Guard guard) {
        String suffix = GuardConfig.CLIENT.GuardSteve.get() ? "_steve" : "";
        ResourceLocation requested = ResourceLocation.fromNamespaceAndPath(GuardVillagers.MODID,
                "textures/entity/guard/guard_variants/guard" + suffix + "_" + guard.getVariant() + ".png");

        if (Minecraft.getInstance().getTextureManager().getTexture(requested) == MissingTextureAtlasSprite.getTexture()) {
            return ResourceLocation.fromNamespaceAndPath(GuardVillagers.MODID,
                    "textures/entity/guard/guard_variants/guard" + suffix + "_plains.png");
        }
        return requested;
    }
}
