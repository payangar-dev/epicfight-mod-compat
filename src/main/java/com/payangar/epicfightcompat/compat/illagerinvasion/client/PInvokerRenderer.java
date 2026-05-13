package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import fuzs.illagerinvasion.client.init.ClientModRegistry;
import fuzs.illagerinvasion.client.model.InvokerEntityModel;
import fuzs.illagerinvasion.world.entity.monster.Invoker;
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
 * Patched renderer for Invoker (boss). The signature 23-block-tall robe is the
 * second cube of the {@code body} part in {@link InvokerEntityModel}; the CHEST
 * transformer captures both cubes -- standard torso + extended robe -- and
 * binds them to torso joints, so the robe sways with body bend during EF combat
 * animations.
 *
 * <p>The {@code bossBar} is dispatched through {@code ClientboundBossEvent}
 * packets and rendered by the client's BossHealthOverlay, completely independent
 * from the entity renderer pipeline. No special handling required here.
 *
 * <p>Invoker's per-tick body-and-root-sway in {@link InvokerEntityModel#setupAnim}
 * is overridden by EF's own animator; the patched motion replaces it with EF's
 * stock illager-spellcaster motions.
 */
public class PInvokerRenderer extends PatchedLivingEntityRenderer<Invoker, EvokerPatch<Invoker>,
        InvokerEntityModel<Invoker>, MobRenderer<Invoker, InvokerEntityModel<Invoker>>, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PInvokerRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        BakedInvokerModel model = new BakedInvokerModel(context.bakeLayer(ClientModRegistry.CAPED_ILLAGER));
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/invoker"),
                baked);

        this.addPatchedLayer(ItemInHandLayer.class, new PatchedItemInHandLayer<>());
        this.addPatchedLayer(CustomHeadLayer.class, new PatchedHeadLayer<>());
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
