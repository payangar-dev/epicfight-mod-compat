package com.payangar.epicfightcompat.compat.variantsandventures.client;

import com.faboslav.variantsandventures.common.entity.mob.VerdantEntity;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.client.mesh.HumanoidMesh;
import yesman.epicfight.client.renderer.patched.entity.PHumanoidRenderer;
import yesman.epicfight.world.capabilities.entitypatch.mob.SkeletonPatch;

/**
 * Patched renderer for V&V Verdant. Verdant uses the vanilla SkeletonModel,
 * so we ride EF's stock {@code Meshes.SKELETON} (same path the {@code minecraft:skeleton}
 * preset would have set up). We have to wire this manually since we no longer
 * declare the datapack preset (which would otherwise overwrite our other V&V
 * renderers, see {@code RenderEngine#registerCustomEntityRenderer}).
 */
public class PVerdantRenderer extends PHumanoidRenderer<VerdantEntity, SkeletonPatch<VerdantEntity>,
        SkeletonModel<VerdantEntity>, HumanoidMobRenderer<VerdantEntity, SkeletonModel<VerdantEntity>>, HumanoidMesh> {

    public PVerdantRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(Meshes.SKELETON, context, entityType);
    }
}
