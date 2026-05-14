package com.payangar.epicfightcompat.compat.supplementaries;

import net.minecraft.world.entity.PathfinderMob;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.entitypatch.mob.VindicatorPatch;

/**
 * {@link VindicatorPatch} variant that swaps the inherited
 * {@link Animations#ILLAGER_IDLE} / {@link Animations#ILLAGER_WALK} animations
 * (crossed-arms "X" pose) for the neutral {@link Animations#BIPED_IDLE} /
 * {@link Animations#BIPED_WALK}.
 *
 * <p>Used for the Supplementaries Plunderer: the mob holds a golden sword by
 * default, so the crossed-arms illager idle hides the weapon and reads as the
 * wrong stance for an active melee fighter. Neutral biped idle keeps the sword
 * visible at the hip.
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
