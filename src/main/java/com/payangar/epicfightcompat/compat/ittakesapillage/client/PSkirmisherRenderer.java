package com.payangar.epicfightcompat.compat.ittakesapillage.client;

import com.izofar.takesapillage.common.client.render.entity.model.SkirmisherModel;
import com.izofar.takesapillage.common.entity.Skirmisher;
import com.izofar.takesapillage.common.init.ItTakesPillageEntityModelLayers;
import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedHeadLayer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.MobPatch;

/**
 * Patched renderer for Skirmisher. The mod ships a custom
 * {@link SkirmisherModel} ({@code HierarchicalModel}, not {@code HumanoidModel})
 * with a padded body cube (the iconic skirt) and a {@code nose} child on the
 * head. We bake the layer into an EF {@link SkinnedMesh} via
 * {@link HumanoidModelBaker#VANILLA_TRANSFORMER}, using
 * {@link BakedSkirmisherModel} as a thin {@link net.minecraft.client.model.HumanoidModel}
 * adapter that adopts the mod's baked {@link net.minecraft.client.model.geom.ModelPart}
 * root.
 *
 * <p>The skirt cube is a child of the BODY part and rides the body bone during
 * EF combat animations; the nose rides the HEAD joint via recursive bake.
 * Both the {@link ItemInHandLayer} and the {@link CustomHeadLayer} from the
 * mod renderer are re-applied through their patched EF counterparts so the
 * weapon and any head-slot items stay rendered.
 */
public class PSkirmisherRenderer extends PatchedLivingEntityRenderer<Skirmisher, MobPatch<Skirmisher>,
        SkirmisherModel, MobRenderer<Skirmisher, SkirmisherModel>, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PSkirmisherRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        BakedSkirmisherModel model = new BakedSkirmisherModel(context.bakeLayer(ItTakesPillageEntityModelLayers.SKIRMISHER));
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/skirmisher"),
                baked);

        this.addPatchedLayer(ItemInHandLayer.class, new PatchedItemInHandLayer<>());
        this.addPatchedLayer(CustomHeadLayer.class, new PatchedHeadLayer<>());
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
