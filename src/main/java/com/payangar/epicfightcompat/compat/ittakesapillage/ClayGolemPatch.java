package com.payangar.epicfightcompat.compat.ittakesapillage;

import com.izofar.takesapillage.common.entity.ClayGolem;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.gameasset.MobCombatBehaviors;
import yesman.epicfight.registry.entries.EpicFightSounds;
import yesman.epicfight.world.capabilities.entitypatch.Factions;
import yesman.epicfight.world.capabilities.entitypatch.MobPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.IronGolemPatch;
import yesman.epicfight.world.damagesource.StunType;
import yesman.epicfight.world.entity.ai.goal.AnimatedAttackGoal;
import yesman.epicfight.world.entity.ai.goal.CombatBehaviors;
import yesman.epicfight.world.entity.ai.goal.TargetChasingGoal;

import java.util.Set;

/**
 * Mirror of {@link IronGolemPatch} retyped for {@link ClayGolem}.
 *
 * <p>{@link IronGolemPatch} is hard-locked to {@code MobPatch<IronGolem>}
 * (no generic parameter) so it can't be reused as-is when the entity type is
 * {@code EntityType<ClayGolem>}: {@code Function<ClayGolem, EntityPatch<ClayGolem>>}
 * is invariant on the type argument and {@code MobPatch<IronGolem>} doesn't
 * widen to {@code EntityPatch<ClayGolem>}.
 *
 * <p>Re-implementing the patch is shorter than fighting the type system with
 * raw-cast registrations: we duplicate the seven IronGolemPatch overrides
 * verbatim, parameterized on {@code ClayGolem}. The single concession to
 * generic erasure is the {@link MobCombatBehaviors#IRON_GOLEM} reuse -- its
 * type {@code CombatBehaviors.Builder<IronGolemPatch>} doesn't widen to
 * {@code Builder<ClayGolemPatch>}, but its lambdas never call
 * IronGolemPatch-specific methods so the runtime cast is safe.
 */
public class ClayGolemPatch extends MobPatch<ClayGolem> {
    public ClayGolemPatch(ClayGolem original) {
        super(original, Factions.VILLAGER);
    }

    @Override
    protected void initAI() {
        super.initAI();
        @SuppressWarnings({"rawtypes", "unchecked"})
        CombatBehaviors<ClayGolemPatch> behaviors =
                (CombatBehaviors<ClayGolemPatch>) ((CombatBehaviors.Builder) MobCombatBehaviors.IRON_GOLEM).build(this);
        this.original.goalSelector.addGoal(0, new AnimatedAttackGoal<>(this, behaviors));
        this.original.goalSelector.addGoal(1, new TargetChasingGoal(this, this.original, 1.0D, false));
    }

    @Override
    protected void selectGoalToRemove(Set<Goal> toRemove) {
        super.selectGoalToRemove(toRemove);

        for (WrappedGoal wrappedGoal : this.original.goalSelector.getAvailableGoals()) {
            Goal goal = wrappedGoal.getGoal();

            if (goal instanceof MoveTowardsTargetGoal) {
                toRemove.add(goal);
            }
        }
    }

    @Override
    public void initAnimator(Animator animator) {
        super.initAnimator(animator);
        animator.addLivingAnimation(LivingMotions.IDLE, Animations.GOLEM_IDLE);
        animator.addLivingAnimation(LivingMotions.WALK, Animations.GOLEM_WALK);
        animator.addLivingAnimation(LivingMotions.DEATH, Animations.GOLEM_DEATH);
    }

    @Override
    public void updateMotion(boolean considerInaction) {
        super.commonMobUpdateMotion(considerInaction);
    }

    @Override
    public SoundEvent getWeaponHitSound(InteractionHand hand) {
        return EpicFightSounds.BLUNT_HIT_HARD.get();
    }

    @Override
    public SoundEvent getSwingSound(InteractionHand hand) {
        return EpicFightSounds.WHOOSH_BIG.get();
    }

    @Override
    public AnimationAccessor<? extends StaticAnimation> getHitAnimation(StunType stunType) {
        return null;
    }
}
