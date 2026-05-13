package com.payangar.epicfightcompat.compat.illagerinvasion;

import net.minecraft.world.entity.PathfinderMob;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.entitypatch.mob.VindicatorPatch;

/**
 * {@link VindicatorPatch} variant that swaps the inherited
 * {@link Animations#ILLAGER_IDLE} / {@link Animations#ILLAGER_WALK} animations
 * (which lock the arms in the iconic illager "X" crossed pose) for the neutral
 * {@link Animations#BIPED_IDLE} / {@link Animations#BIPED_WALK}.
 *
 * <p>Used for Illager Invasion mobs whose silhouette breaks with crossed arms:
 * Marauder (hatchet thrower's stance reads as arms-at-sides), Inquisitor
 * (armored shoulder pads clip into the chest in the crossed pose), Alchemist
 * (potion-thrower), and Basher (for visual consistency across the module).
 */
public class BipedIdleVindicatorPatch<T extends PathfinderMob> extends VindicatorPatch<T> {
    public BipedIdleVindicatorPatch(T original) {
        super(original);
    }

    @Override
    public void initAnimator(Animator animator) {
        super.initAnimator(animator);
        animator.addLivingAnimation(LivingMotions.IDLE, Animations.BIPED_IDLE);
        animator.addLivingAnimation(LivingMotions.WALK, Animations.BIPED_WALK);
    }
}
