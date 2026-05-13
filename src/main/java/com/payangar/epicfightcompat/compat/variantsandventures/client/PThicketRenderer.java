package com.payangar.epicfightcompat.compat.variantsandventures.client;

import com.faboslav.variantsandventures.common.entity.mob.ThicketEntity;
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
 * Patched renderer for V&V Thicket. Same shape as {@link PGelidRenderer}:
 * vanilla DrownedModel for the base pass, plus a {@code BIPED_OUTLAYER} mesh
 * drawn with {@code thicket_overlay.png} as a custom layer (always fires).
 */
public class PThicketRenderer extends PHumanoidRenderer<ThicketEntity, ZombiePatch<ThicketEntity>,
        DrownedModel<ThicketEntity>, AbstractZombieRenderer<ThicketEntity, DrownedModel<ThicketEntity>>, HumanoidMesh> {

    private static final ResourceLocation OVERLAY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("variantsandventures", "textures/entity/thicket/thicket_overlay.png");

    public PThicketRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(Meshes.BIPED_OLD_TEX, context, entityType);
        this.addCustomLayer(new VVOverlayLayer<>(Meshes.BIPED_OUTLAYER, OVERLAY_TEXTURE));
    }
}
