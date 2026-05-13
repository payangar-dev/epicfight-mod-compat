package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import fuzs.illagerinvasion.world.entity.monster.Sorcerer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Wraps the {@code HatIllagerEntityModel}'s baked {@link ModelPart} root as a
 * {@link HumanoidModel} so {@code HumanoidModelBaker.VANILLA_TRANSFORMER} accepts
 * it. The three decorative hat tiers ({@code lower_hat}, {@code middle_hat},
 * {@code upper_hat}) are children of the {@code head} part in the mod model, so
 * the recursive bake pulls them in automatically with the HEAD transformer.
 *
 * <p>The mod's standalone {@code arms} part (used only for the CROSSED illager
 * pose) is intentionally omitted -- EF drives its own animations and never
 * enters that pose. The mod also hides the vanilla {@code hat} part on construct,
 * but we don't reproduce that here: the sorcerer texture has the hat-UV region
 * blank (the pointy hat draws from tex 0,64 onward), so the vanilla hat cube
 * renders empty pixels and stays invisible.
 */
public class BakedSorcererModel extends HumanoidModel<Sorcerer> {
    public BakedSorcererModel(ModelPart root) {
        super(IllagerRootWrapper.promoteHat(root));
    }
}
