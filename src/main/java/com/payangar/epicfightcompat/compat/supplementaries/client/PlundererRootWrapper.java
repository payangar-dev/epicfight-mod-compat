package com.payangar.epicfightcompat.compat.supplementaries.client;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.model.geom.ModelPart;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reshapes the Supplementaries {@code PlundererModel} root so it satisfies the
 * {@code HumanoidModel(ModelPart)} constructor contract.
 *
 * <p>The vanilla {@code HumanoidModel} ctor expects {@code hat} as a direct
 * child of root. Plunderer follows the {@code IllagerModel} layout where
 * {@code hat} (and {@code nose}) sit under {@code head}, so we re-mount the
 * head's {@code hat} child at root level. Same promoted instance, so any
 * visibility flag set on {@code head.hat} by the mod propagates.
 *
 * <p>The standalone {@code arms} part (used only for the illager CROSSED pose)
 * is intentionally dropped -- EF drives its own animations and never enters
 * that pose. The {@code body} child {@code skirt} stays parented to body, so
 * EF's recursive bake will route its cubes through the CHEST transformer
 * alongside the body itself.
 */
final class PlundererRootWrapper {
    private PlundererRootWrapper() {}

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
