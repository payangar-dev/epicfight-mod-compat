package com.payangar.epicfightcompat.compat.guardvillagers.client;

import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import com.payangar.epicfightcompat.compat.guardvillagers.patch.GuardPatch;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import tallestegg.guardvillagers.GuardVillagers;
import tallestegg.guardvillagers.client.models.GuardModel;
import tallestegg.guardvillagers.client.renderer.GuardRenderer;
import tallestegg.guardvillagers.client.renderer.GuardRenderer.GuardVariantLayer;
import tallestegg.guardvillagers.common.entities.Guard;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedHeadLayer;

/**
 * Patched renderer for the Guard entity. The Guard does not extend any vanilla
 * mob class that Epic Fight already patches, so we bake its HumanoidModel into
 * an EF SkinnedMesh on the fly via {@link HumanoidModelBaker#VANILLA_TRANSFORMER}. This keeps
 * the Guard's custom UVs (128x128 sheet, nose / quiver / shoulder-pad parts) on
 * top of EF's biped armature.
 *
 * <p>Each vanilla layer is replaced with an EF-mesh-driven equivalent so nothing
 * is re-rendered through the original HumanoidModel:
 * <ul>
 *     <li>{@code ItemInHandLayer} → {@code GuardItemInHandLayer} (drops the off-hand shield while wielding a ranged weapon)</li>
 *     <li>{@code CustomHeadLayer} → {@code PatchedHeadLayer}</li>
 *     <li>{@code GuardVariantLayer} → {@code GuardVariantOverlayLayer} (re-skins the EF mesh with the biome variant)</li>
 *     <li>{@code HumanoidArmorLayer} → {@code GuardArmorPatchedLayer} (bakes armor sub-models into EF meshes)</li>
 * </ul>
 *
 * <p>We do NOT call {@code initLayerLast(...)} -- the fallback there is
 * {@code RenderOriginalModelLayer}, which redraws the Guard's HumanoidModel and
 * doubles every cube (nose, hat band, sleeves, …).
 */
public class PGuardRenderer extends PatchedLivingEntityRenderer<Guard, GuardPatch, HumanoidModel<Guard>, GuardRenderer, SkinnedMesh> {
    /** Matches {@code GuardClientEvents.GUARD} -- avoids loading that class to keep things lean. */
    private static final ModelLayerLocation GUARD_LAYER =
            new ModelLayerLocation(ResourceLocation.withDefaultNamespace("modded/" + GuardVillagers.MODID + "/guard"), "main");

    private final AssetAccessor<SkinnedMesh> mesh;

    public PGuardRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        ModelPart bakedPart = context.getModelSet().bakeLayer(GUARD_LAYER);
        SkinnedMesh bakedMesh = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(new GuardModel(bakedPart));
        ResourceLocation meshId = ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/guard");
        this.mesh = new BakedMeshAccessor(meshId, bakedMesh);

        this.addPatchedLayer(ItemInHandLayer.class, new GuardItemInHandLayer());
        this.addPatchedLayer(CustomHeadLayer.class, new PatchedHeadLayer<>());
        this.addPatchedLayer(GuardVariantLayer.class, new GuardVariantOverlayLayer(this.mesh));
        this.addPatchedLayer(HumanoidArmorLayer.class, new GuardArmorPatchedLayer(context));
    }

    @Override
    protected float getDefaultLayerHeightCorrection() {
        return 0.75F;
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
