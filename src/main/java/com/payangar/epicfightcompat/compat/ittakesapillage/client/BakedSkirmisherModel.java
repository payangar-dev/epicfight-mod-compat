package com.payangar.epicfightcompat.compat.ittakesapillage.client;

import com.izofar.takesapillage.common.entity.Skirmisher;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Wraps the mod's {@code SkirmisherModel} baked {@link ModelPart} root as a
 * {@link HumanoidModel} so {@code HumanoidModelBaker.VANILLA_TRANSFORMER}
 * accepts it. The Skirmisher silhouette ships with a padded body cube (the
 * skirt) and a {@code nose} child on the head -- both ride along the recursive
 * BODY/HEAD bake automatically with the vanilla transformer.
 *
 * <p>The mod model's {@code setupAnim} (which implements custom illager arm
 * poses for ATTACKING, BOW_AND_ARROW, CROSSBOW_HOLD, etc.) is bypassed by
 * design: EF drives bone transforms through its own animator. The
 * Skirmisher's combat is melee-only out of the box, so losing the bow /
 * crossbow poses has no functional impact.
 */
public class BakedSkirmisherModel extends HumanoidModel<Skirmisher> {
    public BakedSkirmisherModel(ModelPart root) {
        super(SkirmisherRootWrapper.promoteHat(root));
    }
}
