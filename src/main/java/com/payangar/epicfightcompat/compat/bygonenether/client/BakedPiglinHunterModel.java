package com.payangar.epicfightcompat.compat.bygonenether.client;

import com.google.common.collect.ImmutableList;
import com.izofar.bygonenether.client.model.PiglinHunterModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Subclass that controls exactly which parts EF's
 * {@code VanillaModelTransformer} picks up when baking the SkinnedMesh.
 *
 * <p>Two adjustments vs. {@link PiglinHunterModel}'s default
 * {@code bodyParts()}:
 *
 * <ol>
 *   <li>Add the {@code hoglin_skull} trophy. The original keeps it on the
 *       model root and renders it manually inside {@code renderToBuffer}; EF's
 *       baker only walks {@code headParts()} / {@code bodyParts()}, so without
 *       this the trophy would silently disappear from the patched mesh.</li>
 *   <li>Drop the {@code PlayerModel} overlay parts ({@code leftSleeve},
 *       {@code rightSleeve}, {@code leftPants}, {@code rightPants},
 *       {@code jacket}) that the parent's {@code bodyParts()} pulls in.
 *       Their {@code initialPose} offsets ({@code leftSleeve} at (5, 2, 0),
 *       etc.) fall outside the named {@code LEFT_ARM/RIGHT_ARM} cover boxes
 *       in {@code VanillaModelTransformer.getModelPartTransformer}, so the
 *       baker falls through to the {@code CHEST} default and binds them to
 *       the Torso joint instead of the limb they decorate. Visually that
 *       drags the body-overlay belt onto the arm (the user-reported bug).
 *       Stripping the overlays is the cleanest fix; the texture's overlay
 *       region is no longer drawn, but the base body / arm / leg cubes
 *       carry the piglin's identity on their own.</li>
 * </ol>
 *
 * <p>The skull's resting position ({@code x=0, y=15.5, z=25}) lands outside
 * every named transformer cover box, so it falls through to {@code CHEST};
 * with its rotated cube center landing around {@code y=8}, the chest
 * partitioner routes it to the lower (Torso) joint -- attached to the waist
 * and following body sway, which matches the trophy-on-the-back look.
 */
public class BakedPiglinHunterModel extends PiglinHunterModel {
    private final ModelPart hoglinSkull;

    public BakedPiglinHunterModel(ModelPart root) {
        super(root);
        this.hoglinSkull = root.getChild("hoglin_skull");
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(
                this.body,
                this.rightArm,
                this.leftArm,
                this.rightLeg,
                this.leftLeg,
                this.hoglinSkull
        );
    }
}
