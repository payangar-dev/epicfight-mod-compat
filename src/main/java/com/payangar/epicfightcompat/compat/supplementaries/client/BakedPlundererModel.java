package com.payangar.epicfightcompat.compat.supplementaries.client;

import net.mehvahdjukaar.supplementaries.common.entities.PlundererEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Wraps the Supplementaries {@code PlundererModel}'s baked {@link ModelPart}
 * root as a {@link HumanoidModel} so {@code HumanoidModelBaker.VANILLA_TRANSFORMER}
 * accepts it.
 *
 * <p>The wide-brim hat and the {@code skirt} (a body sub-part) are pulled in
 * automatically by EF's recursive bake: the hat after the {@link PlundererRootWrapper}
 * promotes it to root level, and the skirt as a descendant of {@code body}
 * which the CHEST transformer carries along.
 */
public class BakedPlundererModel extends HumanoidModel<PlundererEntity> {
    public BakedPlundererModel(ModelPart root) {
        super(PlundererRootWrapper.promoteHat(root));
    }
}
