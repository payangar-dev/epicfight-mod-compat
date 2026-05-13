package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import fuzs.illagerinvasion.client.init.ClientModRegistry;
import fuzs.illagerinvasion.client.model.ArmoredIllagerEntityModel;
import fuzs.illagerinvasion.world.entity.monster.Inquisitor;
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
import yesman.epicfight.world.capabilities.entitypatch.mob.VindicatorPatch;

/**
 * Patched renderer for Inquisitor. The mod's {@link ArmoredIllagerEntityModel}
 * bakes plate armor on top of the standard biped skeleton:
 * <ul>
 *   <li>{@code hat} on the head -> baked via HEAD transformer (helmet preserved).</li>
 *   <li>Robe (second cube of {@code body}) -> baked via CHEST transformer.</li>
 *   <li>{@code left_shoulderpad} / {@code right_shoulderpad} at root level ->
 *       exposed via {@link BakedInquisitorModel#bodyParts()}; see that class's
 *       Javadoc for the joint-binding caveat.</li>
 * </ul>
 *
 * <p>Note on hitbox: the Inquisitor's entity bounding box is {@code 0.5 x 2.48}
 * (taller than the standard {@code 1.92}), but the model itself uses standard
 * biped cube dimensions. EF renders at the model size, so the patched silhouette
 * matches the body height and merely sits inside the larger collision box --
 * the same situation as in vanilla.
 */
public class PInquisitorRenderer extends PatchedLivingEntityRenderer<Inquisitor, VindicatorPatch<Inquisitor>,
        ArmoredIllagerEntityModel<Inquisitor>, MobRenderer<Inquisitor, ArmoredIllagerEntityModel<Inquisitor>>, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PInquisitorRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        BakedInquisitorModel model = new BakedInquisitorModel(context.bakeLayer(ClientModRegistry.ARMORED_ILLAGER));
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/inquisitor"),
                baked);

        this.addPatchedLayer(ItemInHandLayer.class, new PatchedItemInHandLayer<>());
        this.addPatchedLayer(CustomHeadLayer.class, new PatchedHeadLayer<>());
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
