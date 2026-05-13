package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import fuzs.illagerinvasion.world.entity.monster.Alchemist;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Wraps the {@code BrimmedHatIllagerEntityModel} root as a {@link HumanoidModel}.
 * The wide-brim disk is a child of {@code head} ({@code BRIM}) in the mod, so it
 * bakes recursively with the HEAD transformer. The standalone {@code arms} part
 * is omitted -- same rationale as {@link BakedSorcererModel}.
 */
public class BakedAlchemistModel extends HumanoidModel<Alchemist> {
    public BakedAlchemistModel(ModelPart root) {
        super(IllagerRootWrapper.promoteHat(root));
    }
}
