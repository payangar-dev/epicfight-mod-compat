package com.payangar.epicfightcompat.compat.ittakesapillage.client;

import com.google.common.collect.ImmutableMap;
import com.izofar.takesapillage.common.client.render.entity.model.ClayGolemModel;
import com.izofar.takesapillage.common.client.render.entity.renderer.layer.ClayGolemCrackinessLayer;
import com.izofar.takesapillage.common.entity.ClayGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.payangar.epicfightcompat.compat.ittakesapillage.ClayGolemPatch;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Crackiness;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.ModelRenderLayer;

import java.util.Map;

/**
 * Counterpart of EF's {@code PatchedGolemCrackLayer}, retyped to {@link ClayGolem}
 * + {@link ClayGolemPatch} and pointing at the mod's own crackiness textures
 * ({@code takesapillage:textures/entity/clay_golem/clay_golem_crackiness_*.png}).
 *
 * <p>Draws on top of the custom {@link SkinnedMesh} baked by
 * {@link ClayGolemMeshBaker} -- same cube geometry as the body pass, just
 * with the crackiness texture swapped in, so the cracks land on the right
 * pixels of the clay golem silhouette.
 */
public class PatchedClayGolemCrackLayer extends ModelRenderLayer<ClayGolem, ClayGolemPatch,
        ClayGolemModel, ClayGolemCrackinessLayer, SkinnedMesh> {

    private static final Map<Crackiness.Level, ResourceLocation> CRACK_MAP = ImmutableMap.of(
            Crackiness.Level.LOW,
            ResourceLocation.fromNamespaceAndPath("takesapillage", "textures/entity/clay_golem/clay_golem_crackiness_low.png"),
            Crackiness.Level.MEDIUM,
            ResourceLocation.fromNamespaceAndPath("takesapillage", "textures/entity/clay_golem/clay_golem_crackiness_medium.png"),
            Crackiness.Level.HIGH,
            ResourceLocation.fromNamespaceAndPath("takesapillage", "textures/entity/clay_golem/clay_golem_crackiness_high.png"));

    public PatchedClayGolemCrackLayer(AssetAccessor<SkinnedMesh> mesh) {
        super(mesh);
    }

    @Override
    protected void renderLayer(ClayGolemPatch entitypatch, ClayGolem clayGolem,
                                ClayGolemCrackinessLayer vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
        Crackiness.Level crack = clayGolem.getCrackiness();

        if (crack != Crackiness.Level.NONE) {
            this.mesh.get().draw(poseStack, buffer, RenderType.entityCutoutNoCull(CRACK_MAP.get(crack)),
                    packedLight, 1.0F, 1.0F, 1.0F, 1.0F, OverlayTexture.NO_OVERLAY,
                    entitypatch.getArmature(), poses);
        }
    }
}
