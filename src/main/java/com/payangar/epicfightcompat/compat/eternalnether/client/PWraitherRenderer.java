package com.payangar.epicfightcompat.compat.eternalnether.client;

import fuzs.eternalnether.client.renderer.entity.layers.WitherGlowLayer;
import fuzs.eternalnether.world.entity.monster.Wraither;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.client.mesh.HumanoidMesh;
import yesman.epicfight.client.renderer.patched.entity.PHumanoidRenderer;
import yesman.epicfight.world.capabilities.entitypatch.mob.WitherSkeletonPatch;

/**
 * Patched renderer for the Wraither. The mob uses the vanilla
 * {@link SkeletonModel} for its body, so we ride EF's stock
 * {@link Meshes#SKELETON} (the same mesh that the {@code minecraft:wither_skeleton}
 * preset wires up).
 *
 * <p>The only mod-specific layer is {@link WitherGlowLayer} -- a conditional
 * eyes overlay that only renders when the Wraither is possessed. We replace it
 * with {@link WraitherEyesPatchedLayer} so the glow draws on the EF mesh and
 * tracks the patched head joint.
 */
public class PWraitherRenderer extends PHumanoidRenderer<Wraither, WitherSkeletonPatch<Wraither>,
        SkeletonModel<Wraither>, HumanoidMobRenderer<Wraither, SkeletonModel<Wraither>>, HumanoidMesh> {

    public PWraitherRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(Meshes.SKELETON, context, entityType);
        this.addPatchedLayer(WitherGlowLayer.class, new WraitherEyesPatchedLayer(Meshes.SKELETON));
    }
}
