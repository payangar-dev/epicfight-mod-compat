package com.payangar.epicfightcompat.compat.ittakesapillage.client;

import com.izofar.takesapillage.common.entity.Legioner;
import com.izofar.takesapillage.common.init.ItTakesPillageEntityModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.client.renderer.patched.entity.PIllagerRenderer;
import yesman.epicfight.world.capabilities.entitypatch.MobPatch;

/**
 * Legioner is an axe + shield {@link net.minecraft.world.entity.monster.AbstractIllager}
 * whose vanilla renderer ({@code IllagerRenderer<Legioner>} with the mod's
 * {@code LegionerModel extends IllagerModel}) draws both items through the
 * standard {@link net.minecraft.client.renderer.entity.layers.ItemInHandLayer}
 * and turns the helmet on via {@code this.model.getHat().visible = true}.
 *
 * <p>We ride EF's stock {@code Meshes.ILLAGER} and inherit
 * {@link PIllagerRenderer}'s default {@code PatchedItemInHandLayer} so the axe
 * and shield both render in the patched hands. EF's mesh ships no hat cube,
 * so we re-attach the Legioner helmet via {@link IllagerHatLayer} bound to the
 * mod's own model layer (which uses the standard {@code IllagerModel.createBodyLayer}
 * cube, drawn with the Legioner texture so the UV region at {@code texOffs(32, 0)}
 * resolves to the correct pixels).
 *
 * <p>Bound to a {@code VindicatorPatch}-based combat rig -- legioner's
 * {@link com.izofar.takesapillage.common.entity.ai.ShieldGoal} extends
 * {@link net.minecraft.world.entity.ai.goal.Goal} directly and survives EF's
 * goal stripping, so the entity still raises its shield when a target draws
 * a bow even though the model-side shield-arm pose is bypassed by EF's rig.
 */
public class PLegionerRenderer extends PIllagerRenderer<Legioner, MobPatch<Legioner>> {
    private static final ResourceLocation LEGIONER_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("takesapillage", "textures/entity/legioner.png");

    public PLegionerRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);
        this.addCustomLayer(new IllagerHatLayer<>(context.getModelSet(),
                ItTakesPillageEntityModelLayers.LEGIONER, legioner -> LEGIONER_TEXTURE));
    }
}
