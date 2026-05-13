package com.payangar.epicfightcompat.compat.eternalnether.client;

import fuzs.eternalnether.world.entity.monster.piglin.PiglinPrisoner;
import net.minecraft.client.model.PiglinModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.client.mesh.PiglinMesh;
import yesman.epicfight.client.renderer.patched.entity.PHumanoidRenderer;
import yesman.epicfight.world.capabilities.entitypatch.mob.ZombiePatch;

/**
 * Patched renderer for the Piglin Prisoner.
 *
 * <p>{@code PiglinPrisoner extends AbstractPiglin}, not {@code Piglin}, so EF's
 * stock {@code PiglinPatch} (which is {@code HumanoidMobPatch<Piglin>}) blows up
 * on an unchecked cast when given a Prisoner. We sidestep this by using
 * {@link ZombiePatch} -- generic on {@code PathfinderMob}, biped animations
 * suit the piglin frame fine, and the user just needs SOME EF animation to play
 * (the original complaint was that the Prisoner stood frozen).
 *
 * <p>The Prisoner renderer extends {@code PiglinRenderer} with
 * {@code ModelLayers.PIGLIN}, so its texture is laid out on the standard
 * 64x64 piglin UV sheet. We ride stock {@link Meshes#PIGLIN} (paired with the
 * PIGLIN armature registered for this entity) so the UVs align cleanly.
 */
public class PPiglinPrisonerRenderer extends PHumanoidRenderer<PiglinPrisoner, ZombiePatch<PiglinPrisoner>,
        PiglinModel<PiglinPrisoner>, HumanoidMobRenderer<PiglinPrisoner, PiglinModel<PiglinPrisoner>>, PiglinMesh> {

    public PPiglinPrisonerRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(Meshes.PIGLIN, context, entityType);
    }
}
