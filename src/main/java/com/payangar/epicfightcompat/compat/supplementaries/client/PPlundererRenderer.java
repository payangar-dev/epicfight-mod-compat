package com.payangar.epicfightcompat.compat.supplementaries.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.layers.PlundererItemInHandRenderer;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.models.PlundererModel;
import net.mehvahdjukaar.supplementaries.common.entities.PlundererEntity;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedHeadLayer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.MobPatch;

/**
 * Patched renderer for the Supplementaries Plunderer. Bakes the mod's
 * {@link PlundererModel} (an {@code IllagerModel} subclass) into an EF
 * {@link SkinnedMesh} via {@link HumanoidModelBaker#VANILLA_TRANSFORMER}, so
 * the wide-brim hat and skirt survive into combat animations -- the stock
 * {@code PIllagerRenderer}'s {@code Meshes.ILLAGER} would strip them.
 *
 * <p>The {@code PlundererItemInHandRenderer} on the mod renderer is conditional
 * (only draws while {@code isAggressive()} or holding a spyglass); we mirror
 * that here so the golden sword stays hidden in EF's biped idle rather than
 * sticking unconditionally to the hand. The spyglass path is dropped because
 * EF's biped idle never reaches the head-aim pose anyway.
 *
 * <p>The parrot-on-shoulder layer is intentionally not patched in this first
 * pass -- it depends on a separate {@code ParrotOnShoulderLayer} model that
 * would need its own bake path. The parrot still spawns and behaves normally;
 * it just doesn't appear on the Plunderer's EF mesh.
 */
public class PPlundererRenderer extends PatchedLivingEntityRenderer<PlundererEntity, MobPatch<PlundererEntity>,
        IllagerModel<PlundererEntity>, IllagerRenderer<PlundererEntity>, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PPlundererRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        BakedPlundererModel model = new BakedPlundererModel(context.bakeLayer(ClientRegistry.PLUNDERER_MODEL));
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/plunderer"),
                baked);

        this.addPatchedLayer(PlundererItemInHandRenderer.class, new PatchedItemInHandLayer<PlundererEntity, MobPatch<PlundererEntity>, IllagerModel<PlundererEntity>>() {
            @Override
            public void renderLayer(MobPatch<PlundererEntity> entitypatch, PlundererEntity entity,
                                    RenderLayer<PlundererEntity, IllagerModel<PlundererEntity>> originalRenderer,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                    OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
                if (entity.isAggressive()) {
                    super.renderLayer(entitypatch, entity, originalRenderer, poseStack, buffer, packedLight, poses, bob, yRot, xRot, partialTicks);
                }
            }
        });
        this.addPatchedLayer(CustomHeadLayer.class, new PatchedHeadLayer<>());
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
