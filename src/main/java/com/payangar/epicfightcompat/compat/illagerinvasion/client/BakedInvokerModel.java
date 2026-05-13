package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import fuzs.illagerinvasion.world.entity.monster.Invoker;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Wraps the {@code InvokerEntityModel} root as a {@link HumanoidModel}. The
 * trademark 23-block-tall robe is the second cube of the {@code body} part
 * (the body has two boxes: a standard 8x12x6 torso and a 8x23x6 robe extending
 * downward), so the CHEST transformer captures both cubes in one shot.
 *
 * <p>The {@code bossBar} is dispatched through the {@code ClientboundBossEvent}
 * packet pipeline and rendered independently from the entity renderer, so it
 * survives the patched pipeline without explicit handling here.
 */
public class BakedInvokerModel extends HumanoidModel<Invoker> {
    public BakedInvokerModel(ModelPart root) {
        super(IllagerRootWrapper.promoteHat(root));
    }
}
