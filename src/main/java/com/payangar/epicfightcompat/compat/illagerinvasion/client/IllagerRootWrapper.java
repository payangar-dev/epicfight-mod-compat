package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.model.geom.ModelPart;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reshapes an illager-style {@link ModelPart} root so it satisfies the
 * {@code HumanoidModel(ModelPart)} constructor contract.
 *
 * <p>Vanilla {@code HumanoidModel} expects {@code hat} as a <b>direct child of
 * root</b> ({@code root.getChild("hat")}). Illager-shaped models from Mojang
 * ({@code IllagerModel}) and from Illager Invasion ({@code HatIllagerEntityModel},
 * {@code BrimmedHatIllagerEntityModel}, {@code IllagerWithStaffEntityModel},
 * {@code ArmoredIllagerEntityModel}, {@code InvokerEntityModel}) instead put
 * {@code hat} as a child of {@code head} -- because they extend
 * {@code HierarchicalModel}, not {@code HumanoidModel}.
 *
 * <p>This wrapper re-mounts the head's {@code hat} child at root level so
 * {@code new HumanoidModel<>(wrappedRoot)} doesn't blow up looking for it. The
 * promoted {@code hat} reference is the same instance as {@code head.hat}, so:
 * <ul>
 *   <li>visibility flags set on {@code head.hat} by the mod (typically
 *       {@code visible = false}) propagate -- the standard outer hat cube stays
 *       hidden in both lookup paths;</li>
 *   <li>during EF's recursive bake, walking {@code head} visits its child
 *       {@code hat} AND the standalone partition created from
 *       {@code humanoidModel.hat} -- but since hat.visible is false in the
 *       models we bake, no cubes are emitted from either path. No double-draw.</li>
 * </ul>
 */
final class IllagerRootWrapper {
    private IllagerRootWrapper() {}

    /**
     * @param originalRoot the {@code root} from {@code context.bakeLayer(...)}; expected to have
     *                     children named {@code head}, {@code body}, {@code right_arm},
     *                     {@code left_arm}, {@code right_leg}, {@code left_leg}, with {@code hat}
     *                     hosted as a child of {@code head}.
     * @return a freshly minted {@link ModelPart} root with the seven standard biped children
     *         (including {@code hat} promoted from {@code head}). The standalone {@code arms}
     *         part used only for the illager CROSSED pose is dropped -- EF never enters that pose.
     */
    static ModelPart promoteHat(ModelPart originalRoot) {
        ModelPart head = originalRoot.getChild("head");
        ModelPart hat = head.getChild("hat");

        Map<String, ModelPart> children = new LinkedHashMap<>();
        children.put("head", head);
        children.put("hat", hat);
        children.put("body", originalRoot.getChild("body"));
        children.put("right_arm", originalRoot.getChild("right_arm"));
        children.put("left_arm", originalRoot.getChild("left_arm"));
        children.put("right_leg", originalRoot.getChild("right_leg"));
        children.put("left_leg", originalRoot.getChild("left_leg"));

        return new ModelPart(ImmutableList.of(), children);
    }
}
