package com.payangar.epicfightcompat.compat.variantsandventures.client;

import com.faboslav.variantsandventures.common.entity.mob.GelidEntity;
import net.minecraft.client.model.DrownedModel;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.client.mesh.HumanoidMesh;
import yesman.epicfight.client.renderer.patched.entity.PHumanoidRenderer;
import yesman.epicfight.world.capabilities.entitypatch.mob.ZombiePatch;

/**
 * Patched renderer for V&V Gelid. The Gelid uses vanilla {@code DrownedModel},
 * so we ride EF's stock {@code Meshes.BIPED_OLD_TEX} (same as the vanilla
 * zombie path) and bridge the icy outer overlay as a <b>custom</b> layer --
 * not a {@code addPatchedLayer} keyed on {@code GelidOverlayFeatureRenderer}.
 *
 * <p>Why custom: an {@code addPatchedLayer} only fires when EF finds a matching
 * vanilla layer instance in {@code renderer.layers} -- and despite the V&V
 * renderer declaring {@code GelidOverlayFeatureRenderer} in its constructor,
 * the lookup misbehaved here (the overlay never drew). A custom layer is
 * iterated unconditionally by {@code PatchedLivingEntityRenderer.renderLayer},
 * so the overlay pass is guaranteed.
 */
public class PGelidRenderer extends PHumanoidRenderer<GelidEntity, ZombiePatch<GelidEntity>,
        DrownedModel<GelidEntity>, AbstractZombieRenderer<GelidEntity, DrownedModel<GelidEntity>>, HumanoidMesh> {

    private static final ResourceLocation OVERLAY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("variantsandventures", "textures/entity/gelid/gelid_overlay.png");

    public PGelidRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(Meshes.BIPED_OLD_TEX, context, entityType);
        this.addCustomLayer(new VVOverlayLayer<>(Meshes.BIPED_OUTLAYER, OVERLAY_TEXTURE));
    }
}
