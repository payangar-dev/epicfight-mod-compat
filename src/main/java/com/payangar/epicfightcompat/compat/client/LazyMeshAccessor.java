package com.payangar.epicfightcompat.compat.client;

import net.minecraft.resources.ResourceLocation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;

import java.util.function.Supplier;

/**
 * {@link AssetAccessor} that defers mesh baking until first access. Useful
 * when the bake recipe depends on EF's late-loaded armatures (e.g.
 * {@code Armatures.IRON_GOLEM.get()}, which lazy-loads through the resource
 * manager set during EF's reload phase, well after renderer construction).
 *
 * <p>Counterpart of {@link BakedMeshAccessor} for the case where the
 * {@link SkinnedMesh} can't be produced eagerly at renderer construction.
 */
public final class LazyMeshAccessor implements AssetAccessor<SkinnedMesh> {
    private final ResourceLocation id;
    private final Supplier<SkinnedMesh> supplier;
    private SkinnedMesh cached;

    public LazyMeshAccessor(ResourceLocation id, Supplier<SkinnedMesh> supplier) {
        this.id = id;
        this.supplier = supplier;
    }

    @Override
    public SkinnedMesh get() {
        if (this.cached == null) {
            this.cached = this.supplier.get();
        }
        return this.cached;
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
