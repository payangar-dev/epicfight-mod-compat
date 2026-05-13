package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.google.common.collect.ImmutableList;
import fuzs.illagerinvasion.world.entity.monster.Inquisitor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Wraps the {@code ArmoredIllagerEntityModel} root as a {@link HumanoidModel} and
 * exposes its two oversized shoulder pads via {@link #bodyParts()} so they reach
 * the SkinnedMesh bake.
 *
 * <p>Caveat on joint binding: {@code left_shoulderpad} and {@code right_shoulderpad}
 * are root-level parts (not children of {@code left_arm}/{@code right_arm} in the
 * mod's hierarchy) with pivot offsets {@code (±5, 2, 0)}. EF's {@code
 * VanillaModelTransformer.getModelPartTransformer} routes parts by pivot position
 * against named cover boxes; the LEFT_ARM/RIGHT_ARM boxes are centered around
 * {@code (1, 6, 0)} / {@code (-1, 6, 0)} with width 4 -- so {@code x=±5} falls
 * outside and the partitioner falls through to CHEST. Result: the shoulder pads
 * follow the Torso joint instead of the arm joint they decorate. This is a
 * <b>minor visual artifact</b> -- the pads keep their shape and texture, but no
 * longer rotate with the arms during EF combat animations. The full plate +
 * helmet on the body and head stay correctly bound.
 */
public class BakedInquisitorModel extends HumanoidModel<Inquisitor> {
    private final ModelPart leftShoulderpad;
    private final ModelPart rightShoulderpad;

    public BakedInquisitorModel(ModelPart root) {
        super(IllagerRootWrapper.promoteHat(root));
        this.leftShoulderpad = root.getChild("left_shoulderpad");
        this.rightShoulderpad = root.getChild("right_shoulderpad");
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(
                this.body,
                this.rightArm,
                this.leftArm,
                this.rightLeg,
                this.leftLeg,
                this.rightShoulderpad,
                this.leftShoulderpad
        );
    }
}
