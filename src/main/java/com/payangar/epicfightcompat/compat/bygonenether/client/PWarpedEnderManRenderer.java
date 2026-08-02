package com.payangar.epicfightcompat.compat.bygonenether.client;

import com.izofar.bygonenether.client.renderer.layers.ModCarriedBlockLayer;
import com.izofar.bygonenether.client.renderer.layers.ModEnderEyesLayer;
import net.minecraft.client.model.EndermanModel;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.EnderMan;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.client.mesh.EndermanMesh;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedEyesLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.EndermanPatch;

/**
 * Patched renderer for the Warped Enderman. Mirrors EF's stock
 * {@code PEndermanRenderer}: rides {@link Meshes#ENDERMAN} on the ENDERMAN
 * armature so the long-limb rigging stays correct. The mod's per-variant
 * textures (warped_enderman_fresh / _short_vine / _long_vine) are preserved
 * automatically because EF pulls the texture from the original
 * {@code WarpedEnderManRenderer.getTextureLocation} at render time.
 *
 * <p>Layers:
 * <ul>
 *   <li>{@link ModEnderEyesLayer} -> {@link PatchedEyesLayer} pointing at the
 *       warped eye texture, drawn on the EF enderman mesh so the glow follows
 *       the head joint instead of the vanilla model's head.</li>
 *   <li>{@link ModCarriedBlockLayer} -> {@link CarriedBlockPatchedLayer} which
 *       replicates the chest-relative offset for the carried block.</li>
 * </ul>
 *
 * <p>Known limitation: the mod's decorative vine parts ({@code stem_body},
 * {@code stem_arm}) are NOT rendered. Custom-baking the {@code WarpedEndermanModel}
 * to keep them would force us back onto biped joint IDs, which mismatch the
 * ENDERMAN armature (BIPED has Head=9, ENDERMAN has Head=15, etc.) -- the
 * resulting mesh-armature mismatch is the bug the user reported. Trading the
 * vines for clean rigging is the right call here.
 */
public class PWarpedEnderManRenderer extends PatchedLivingEntityRenderer<EnderMan, EndermanPatch,
        EndermanModel<EnderMan>, EndermanRenderer, EndermanMesh> {

    private static final ResourceLocation EYE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("bygonenether", "textures/entity/warped_enderman/warped_enderman_eyes.png");

    public PWarpedEnderManRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        this.addPatchedLayer(ModEnderEyesLayer.class, new PatchedEyesLayer<>(EYE_TEXTURE, Meshes.ENDERMAN));
        this.addPatchedLayer(ModCarriedBlockLayer.class, new CarriedBlockPatchedLayer());
    }

    @Override
    public AssetAccessor<EndermanMesh> getDefaultMesh() {
        return Meshes.ENDERMAN;
    }
}
