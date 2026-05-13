package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import fuzs.illagerinvasion.client.init.ClientModRegistry;
import fuzs.illagerinvasion.client.model.IllagerWithStaffEntityModel;
import fuzs.illagerinvasion.world.entity.monster.Firecaller;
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
import yesman.epicfight.world.capabilities.entitypatch.mob.EvokerPatch;

/**
 * Patched renderer for Firecaller. The mod's {@link IllagerWithStaffEntityModel}
 * places a {@code staff} cube as a child of {@code left_arm}, so when the
 * vanilla transformer bakes left_arm it recursively picks up the staff and binds
 * it to the LEFT_ARM joint. The staff follows arm rotation through EF combat
 * animations.
 */
public class PFirecallerRenderer extends PatchedLivingEntityRenderer<Firecaller, EvokerPatch<Firecaller>,
        IllagerWithStaffEntityModel<Firecaller>, MobRenderer<Firecaller, IllagerWithStaffEntityModel<Firecaller>>, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PFirecallerRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        BakedFirecallerModel model = new BakedFirecallerModel(context.bakeLayer(ClientModRegistry.STAFF_ILLAGER));
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/firecaller"),
                baked);

        this.addPatchedLayer(ItemInHandLayer.class, new PatchedItemInHandLayer<>());
        this.addPatchedLayer(CustomHeadLayer.class, new PatchedHeadLayer<>());
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
