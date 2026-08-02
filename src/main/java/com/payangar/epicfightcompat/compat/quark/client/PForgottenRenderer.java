package com.payangar.epicfightcompat.compat.quark.client;

import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.violetmoon.quark.content.mobs.client.layer.forgotten.ForgottenClothingLayer;
import org.violetmoon.quark.content.mobs.client.layer.forgotten.ForgottenEyesLayer;
import org.violetmoon.quark.content.mobs.client.layer.forgotten.ForgottenSheathedItemLayer;
import org.violetmoon.quark.content.mobs.entity.Forgotten;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.client.mesh.HumanoidMesh;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.client.renderer.patched.entity.PHumanoidRenderer;
import yesman.epicfight.world.capabilities.entitypatch.mob.WitherSkeletonPatch;

/**
 * Patched renderer for the Forgotten. The mob uses the vanilla
 * {@link SkeletonModel} for its body, so we ride EF's stock
 * {@link Meshes#SKELETON} (same mesh the {@code minecraft:wither_skeleton}
 * preset wires up). The mod's body texture is preserved automatically because
 * EF pulls it from the original {@code ForgottenRenderer.getTextureLocation}.
 *
 * <p>The Forgotten ships three mod-specific layers, all rewired to the EF
 * skeleton armature:
 * <ul>
 *   <li>{@link ForgottenClothingLayer} -- a "stray outer layer" overlay drawn
 *       with the Forgotten's clothing texture. We bake {@code STRAY_OUTER_LAYER}
 *       once via {@link HumanoidModelBaker#VANILLA_TRANSFORMER} so it tracks
 *       the patched armature joints.</li>
 *   <li>{@link ForgottenEyesLayer} -- glowing eyes overlay, drawn full-bright
 *       on the patched skeleton mesh.</li>
 *   <li>{@link ForgottenSheathedItemLayer} -- entity-local sheathed weapon
 *       display (no joint binding); replayed verbatim in entity space.</li>
 * </ul>
 */
public class PForgottenRenderer extends PHumanoidRenderer<Forgotten, WitherSkeletonPatch<Forgotten>,
        SkeletonModel<Forgotten>, HumanoidMobRenderer<Forgotten, SkeletonModel<Forgotten>>, HumanoidMesh> {

    public PForgottenRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(Meshes.SKELETON, context, entityType);

        SkeletonModel<Forgotten> outerLayer = new SkeletonModel<>(context.getModelSet().bakeLayer(ModelLayers.STRAY_OUTER_LAYER));
        SkinnedMesh bakedClothing = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(outerLayer);
        AssetAccessor<SkinnedMesh> clothingMesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/forgotten_clothing"),
                bakedClothing);

        this.addPatchedLayer(ForgottenClothingLayer.class, new ForgottenClothingPatchedLayer(clothingMesh));
        this.addPatchedLayer(ForgottenEyesLayer.class, new ForgottenEyesPatchedLayer(Meshes.SKELETON));
        this.addPatchedLayer(ForgottenSheathedItemLayer.class, new ForgottenSheathedItemPatchedLayer());
    }
}
