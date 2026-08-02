package com.payangar.epicfightcompat.compat.bygonenether.client;

import com.izofar.bygonenether.client.model.PiglinHunterModel;
import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import net.minecraft.client.model.PiglinModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.piglin.Piglin;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.EmptyLayer;
import yesman.epicfight.client.renderer.patched.layer.PatchedHeadLayer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.PiglinPatch;

/**
 * Patched renderer for the Piglin Hunter. We bake {@link BakedPiglinHunterModel}
 * (a subclass that exposes the hoglin-skull trophy via {@code bodyParts()}) into
 * an EF mesh so the trophy survives the bake and follows the body's animations.
 *
 * <p>The vanilla Piglin Hunter renderer extends {@code HumanoidMobRenderer}, so
 * it ships with {@code ItemInHandLayer} + {@code CustomHeadLayer} for free; we
 * patch both to EF equivalents. The mod adds its own {@code HumanoidArmorLayer}
 * which we silence with {@link EmptyLayer} -- patched piglin armor would require
 * its own bake (see Guard Villagers for the full pattern) and is rarely visible
 * since Piglin Hunters don't spawn with armor.
 *
 * <p>Note on the patch type: {@link PiglinPatch} is bound to {@code Piglin},
 * and PiglinHunter extends {@code Piglin}, so the unchecked cast inside
 * {@code CommonEntityPatchProvider.registerEntityPatch} succeeds.
 */
public class PPiglinHunterRenderer extends PatchedLivingEntityRenderer<Piglin, PiglinPatch,
        PiglinModel<Piglin>, HumanoidMobRenderer<Piglin, PiglinModel<Piglin>>, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PPiglinHunterRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        BakedPiglinHunterModel model = new BakedPiglinHunterModel(
                PiglinHunterModel.createBodyLayer().bakeRoot());
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/piglin_hunter"),
                baked);

        this.addPatchedLayer(ItemInHandLayer.class, new PatchedItemInHandLayer<>());
        this.addPatchedLayer(CustomHeadLayer.class, new PatchedHeadLayer<>());
        this.addPatchedLayer(HumanoidArmorLayer.class, new EmptyLayer<>());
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
