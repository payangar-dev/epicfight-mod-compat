package com.payangar.epicfightcompat.compat.ittakesapillage.client;

import com.izofar.takesapillage.common.entity.Archer;
import com.izofar.takesapillage.common.init.ItTakesPillageEntityModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.client.renderer.patched.entity.PIllagerRenderer;
import yesman.epicfight.world.capabilities.entitypatch.MobPatch;

/**
 * Archer is a bow-wielding {@link net.minecraft.world.entity.monster.AbstractIllager}
 * whose vanilla renderer ({@code IllagerRenderer<Archer>} with the mod's
 * {@code ArcherModel extends IllagerModel}) ships only an unconditional
 * {@link net.minecraft.client.renderer.entity.layers.ItemInHandLayer} and turns
 * the hood on via {@code this.model.getHat().visible = true}.
 *
 * <p>We ride EF's stock {@code Meshes.ILLAGER} and inherit
 * {@link PIllagerRenderer}'s default {@code PatchedItemInHandLayer} so the bow
 * always shows. EF's mesh ships no hat cube, so we re-attach the Archer hood
 * via {@link IllagerHatLayer} bound to the mod's own model layer (which uses
 * the standard {@code IllagerModel.createBodyLayer} cube, drawn with the
 * Archer texture so the UV region at {@code texOffs(32, 0)} resolves to the
 * correct pixels).
 *
 * <p>Bound to a {@code VindicatorPatch}-based combat rig because
 * {@code PillagerPatch} is locked to vanilla {@code Pillager}. The bow attack
 * goal ({@code RangedBowAttackGoal}) survives EF's goal stripping (the strip
 * list only covers {@code MeleeAttackGoal}, {@code RangedAttackGoal},
 * {@code AnimatedAttackGoal} and {@code TargetChasingGoal}), so the archer
 * keeps shooting between EF melee combos.
 */
public class PArcherRenderer extends PIllagerRenderer<Archer, MobPatch<Archer>> {
    private static final ResourceLocation ARCHER_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("takesapillage", "textures/entity/archer.png");

    public PArcherRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);
        this.addCustomLayer(new IllagerHatLayer<>(context.getModelSet(),
                ItTakesPillageEntityModelLayers.ARCHER, archer -> ARCHER_TEXTURE));
    }
}
