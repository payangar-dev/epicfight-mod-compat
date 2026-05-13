package com.payangar.epicfightcompat.compat.illagerinvasion;

import net.minecraft.world.entity.monster.SpellcasterIllager;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.entitypatch.mob.EvokerPatch;

/**
 * {@link EvokerPatch} variant that swaps the inherited
 * {@link Animations#ILLAGER_IDLE} / {@link Animations#ILLAGER_WALK} animations
 * for the neutral {@link Animations#BIPED_IDLE} / {@link Animations#BIPED_WALK}.
 *
 * <p>Used for Illager Invasion spellcasters where crossed arms break the read:
 * Firecaller (the staff baked into {@code left_arm} winds up sticking sideways
 * across the chest in the crossed pose), Provoker, Archivist, Necromancer,
 * Sorcerer, and Invoker (for visual consistency).
 *
 * <p>The {@code SPELLCAST} motion configured by {@link EvokerPatch} via
 * {@code super.initAnimator} is left untouched -- spell-casting still triggers
 * the evoker arm-raise animation when {@code isCastingSpell()} fires.
 */
public class BipedIdleEvokerPatch<T extends SpellcasterIllager> extends EvokerPatch<T> {
    public BipedIdleEvokerPatch(T original) {
        super(original);
    }

    @Override
    public void initAnimator(Animator animator) {
        super.initAnimator(animator);
        animator.addLivingAnimation(LivingMotions.IDLE, Animations.BIPED_IDLE);
        animator.addLivingAnimation(LivingMotions.WALK, Animations.BIPED_WALK);
    }
}
