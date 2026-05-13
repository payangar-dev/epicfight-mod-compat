package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import fuzs.illagerinvasion.client.init.ClientModRegistry;
import fuzs.illagerinvasion.client.model.HatIllagerEntityModel;
import fuzs.illagerinvasion.world.entity.monster.Sorcerer;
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
 * Patched renderer for Sorcerer. Bakes the mod's {@link HatIllagerEntityModel}
 * (a HierarchicalModel with the pointy three-tier hat as children of {@code head})
 * into an EF SkinnedMesh via {@link HumanoidModelBaker#VANILLA_TRANSFORMER}. The
 * vanilla transformer accepts any {@code HumanoidModel}; we use
 * {@link BakedSorcererModel} as a thin wrapper that adopts the mod's
 * {@link net.minecraft.client.model.geom.ModelPart} root.
 *
 * <p>The hat tiers ride the HEAD joint via recursive bake, so they follow the
 * patched skull during EF combat animations.
 */
public class PSorcererRenderer extends PatchedLivingEntityRenderer<Sorcerer, EvokerPatch<Sorcerer>,
        HatIllagerEntityModel<Sorcerer>, MobRenderer<Sorcerer, HatIllagerEntityModel<Sorcerer>>, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PSorcererRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        BakedSorcererModel model = new BakedSorcererModel(context.bakeLayer(ClientModRegistry.HAT_ILLAGER));
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/sorcerer"),
                baked);

        this.addPatchedLayer(ItemInHandLayer.class, new PatchedItemInHandLayer<>());
        this.addPatchedLayer(CustomHeadLayer.class, new PatchedHeadLayer<>());
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
