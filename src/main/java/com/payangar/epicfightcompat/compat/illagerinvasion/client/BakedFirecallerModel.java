package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import fuzs.illagerinvasion.world.entity.monster.Firecaller;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Wraps the {@code IllagerWithStaffEntityModel} root as a {@link HumanoidModel}.
 * The staff cube is a child of {@code left_arm} in the mod, so it bakes
 * recursively with the LEFT_ARM transformer and rotates with the arm's joint.
 */
public class BakedFirecallerModel extends HumanoidModel<Firecaller> {
    public BakedFirecallerModel(ModelPart root) {
        super(IllagerRootWrapper.promoteHat(root));
    }
}
