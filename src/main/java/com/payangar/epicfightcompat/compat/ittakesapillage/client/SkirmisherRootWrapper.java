package com.payangar.epicfightcompat.compat.ittakesapillage.client;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import net.minecraft.client.model.geom.ModelPart;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reshapes the Skirmisher's baked {@link ModelPart} root so it satisfies the
 * {@code HumanoidModel(ModelPart)} constructor contract.
 *
 * <p>Vanilla {@code HumanoidModel} expects {@code hat} as a <b>direct child of
 * root</b> ({@code root.getChild("hat")}). The mod's {@code SkirmisherModel}
 * (a {@code HierarchicalModel}) instead places {@code hat} as a child of
 * {@code head} -- same shape as Mojang's {@code IllagerModel}.
 *
 * <p>Naively re-mounting {@code head.hat} at root would cause
 * {@link yesman.epicfight.api.client.model.transformer.VanillaModelTransformer}
 * to bake the same cubes twice: once via the standalone {@code hat} partition,
 * and once via the recursive walk of {@code head.children}. The Skirmisher
 * doesn't hide its hat (mod default {@code visible = true}), so doubled cubes
 * would z-fight and over-bright the hood.
 *
 * <p>Workaround: we mount an <b>empty placeholder {@link ModelPart}</b> at the
 * root's {@code hat} slot -- enough to satisfy {@code HumanoidModel}'s lookup
 * without contributing any cubes to the bake. The real hat cubes live on as
 * {@code head.children["hat"]} and ride the recursive HEAD bake exactly once.
 * The {@code nose} child of {@code head} rides along the same recursive bake.
 */
final class SkirmisherRootWrapper {
    private SkirmisherRootWrapper() {}

    static ModelPart promoteHat(ModelPart originalRoot) {
        ModelPart head = originalRoot.getChild("head");
        ModelPart emptyHat = new ModelPart(ImmutableList.of(), ImmutableMap.of());

        Map<String, ModelPart> children = new LinkedHashMap<>();
        children.put("head", head);
        children.put("hat", emptyHat);
        children.put("body", originalRoot.getChild("body"));
        children.put("right_arm", originalRoot.getChild("right_arm"));
        children.put("left_arm", originalRoot.getChild("left_arm"));
        children.put("right_leg", originalRoot.getChild("right_leg"));
        children.put("left_leg", originalRoot.getChild("left_leg"));

        return new ModelPart(ImmutableList.of(), children);
    }
}
