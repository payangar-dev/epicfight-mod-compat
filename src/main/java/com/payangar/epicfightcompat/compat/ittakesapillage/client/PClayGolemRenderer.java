package com.payangar.epicfightcompat.compat.ittakesapillage.client;

import com.izofar.takesapillage.common.client.render.entity.model.ClayGolemModel;
import com.izofar.takesapillage.common.client.render.entity.renderer.ClayGolemRenderer;
import com.izofar.takesapillage.common.client.render.entity.renderer.layer.ClayGolemCrackinessLayer;
import com.izofar.takesapillage.common.client.render.entity.renderer.layer.ClayGolemFlowerLayer;
import com.izofar.takesapillage.common.entity.ClayGolem;
import com.payangar.epicfightcompat.compat.client.LazyMeshAccessor;
import com.payangar.epicfightcompat.compat.ittakesapillage.ClayGolemPatch;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;

/**
 * Patched renderer for the Clay Golem. Instead of reusing EF's stock
 * {@code Meshes.IRON_GOLEM} (which would force iron-golem proportions and
 * iron-golem UV layout on the clay golem texture, producing visible UV
 * tearing), we bake a custom {@link SkinnedMesh} from the mod's
 * {@link ClayGolemModel} via {@link ClayGolemMeshBaker}. The resulting mesh:
 * <ul>
 *   <li>keeps the clay golem cube geometry, so the mod's
 *       {@code clay_golem.png} texture wraps where it's meant to;</li>
 *   <li>is rigged on the iron-golem armature (Head, Chest, RA1, LA1, RR1,
 *       LR1), so EF's golem combat animations drive the silhouette.</li>
 * </ul>
 *
 * <p>The bake is deferred through {@link LazyMeshAccessor} because
 * {@code Armatures.IRON_GOLEM.get()} lazy-loads through the resource manager
 * that EF only wires up during its reload phase, after renderer construction.
 * The supplier captures only the {@link EntityModelSet}, so the bake runs
 * once on first {@code getDefaultMesh()} call and caches.
 *
 * <p>Both mod-side render layers are re-applied:
 * <ul>
 *   <li>{@link ClayGolemCrackinessLayer} -> {@link PatchedClayGolemCrackLayer}
 *       (textures swapped to the mod's clay_golem_crackiness_*.png set,
 *       drawn on the same custom mesh as the body).</li>
 *   <li>{@link ClayGolemFlowerLayer} -> {@link PatchedClayGolemFlowerLayer}
 *       (poppy block attached to the iron-golem armature's RA4 hand joint).</li>
 * </ul>
 */
public class PClayGolemRenderer extends PatchedLivingEntityRenderer<ClayGolem, ClayGolemPatch,
        ClayGolemModel, ClayGolemRenderer, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PClayGolemRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);
        EntityModelSet modelSet = context.getModelSet();
        this.mesh = new LazyMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/clay_golem"),
                () -> ClayGolemMeshBaker.bake(modelSet));
        this.addPatchedLayer(ClayGolemCrackinessLayer.class, new PatchedClayGolemCrackLayer(this.mesh));
        this.addPatchedLayer(ClayGolemFlowerLayer.class, new PatchedClayGolemFlowerLayer());
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
