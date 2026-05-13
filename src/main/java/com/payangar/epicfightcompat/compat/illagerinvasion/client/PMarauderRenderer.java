package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import fuzs.illagerinvasion.world.entity.monster.Marauder;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.client.renderer.patched.entity.PIllagerRenderer;
import yesman.epicfight.world.capabilities.entitypatch.MobPatch;

/**
 * Marauder uses the vanilla {@link net.minecraft.client.model.IllagerModel} with no
 * decorative geometry — its hatchet is rendered through the standard item-in-hand
 * pipeline. The mod renderer's {@code ItemInHandLayer} is non-conditional, so we
 * inherit {@link PIllagerRenderer}'s default {@code PatchedItemInHandLayer} as-is.
 *
 * <p>The Marauder is bound to {@link yesman.epicfight.world.capabilities.entitypatch.mob.VindicatorPatch}
 * because {@code PillagerPatch} is locked to vanilla {@code Pillager}. The hatchet
 * throwing goal is preserved by vanilla AI — EF's {@code MobPatch} only strips
 * {@code MeleeAttackGoal}, {@code RangedAttackGoal}, {@code AnimatedAttackGoal} and
 * {@code TargetChasingGoal}, not the mod's custom {@code HatchetAttackGoal}.
 */
public class PMarauderRenderer extends PIllagerRenderer<Marauder, MobPatch<Marauder>> {
    public PMarauderRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);
    }
}
