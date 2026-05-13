package com.payangar.epicfightcompat.compat.client;

import net.minecraft.resources.ResourceLocation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;

/**
 * Wraps a {@link SkinnedMesh} produced at runtime (typically via
 * {@code HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(...)}) into
 * an {@link AssetAccessor} so it can be plugged into Epic Fight's renderers
 * without going through the JSON-based mesh registry.
 */
public record BakedMeshAccessor(ResourceLocation id, SkinnedMesh mesh) implements AssetAccessor<SkinnedMesh> {
    @Override
    public SkinnedMesh get() {
        return this.mesh;
    }

    @Override
    public ResourceLocation registryName() {
        return this.id;
    }

    @Override
    public boolean inRegistry() {
        return false;
    }
}
