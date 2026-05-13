package com.payangar.epicfightcompat.compat.guardvillagers.patch;

import net.minecraft.world.item.ProjectileWeaponItem;
import tallestegg.guardvillagers.common.entities.Guard;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.world.capabilities.entitypatch.Factions;
import yesman.epicfight.world.capabilities.entitypatch.HumanoidMobPatch;

public class GuardPatch extends HumanoidMobPatch<Guard> {
    public GuardPatch(Guard original) {
        super(original, Factions.VILLAGER);
    }

    @Override
    public void initAnimator(Animator animator) {
        super.initAnimator(animator);
        this.commonAggresiveMobAnimatorInit(animator);
    }

    @Override
    public void updateMotion(boolean considerInaction) {
        super.commonAggressiveRangedMobUpdateMotion(considerInaction);
    }

    @Override
    public void setAIAsInfantry(boolean holdingRangedWeapon) {
        // Guards keep their own GuardBowAttack / GuardMeleeGoal which extend
        // RangedBowAttackGoal / MeleeAttackGoal -- MobPatch#selectGoalToRemove
        // strips both, so EF replaces only the melee path. Leave the ranged
        // branch untouched: the original goal stays installed and drives the
        // bow / crossbow shots, while EF's AnimatedAttackGoal owns the melee.
        if (!holdingRangedWeapon) {
            super.setAIAsInfantry(holdingRangedWeapon);
        }
    }

    @Override
    public boolean isArmed() {
        return super.isArmed()
                || this.original.getMainHandItem().getItem() instanceof ProjectileWeaponItem;
    }
}
