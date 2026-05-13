package com.payangar.epicfightcompat.compat.guardvillagers.client;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.payangar.epicfightcompat.compat.guardvillagers.patch.GuardPatch;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.ClientHooks;
import org.joml.Vector4f;
import tallestegg.guardvillagers.GuardVillagers;
import tallestegg.guardvillagers.client.models.GuardArmorModel;
import tallestegg.guardvillagers.common.entities.Guard;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.api.utils.ColorUtil;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;

import java.util.EnumMap;
import java.util.Map;

/**
 * Renders armor pieces on top of the Guard's EF mesh by baking the inner/outer
 * armor HumanoidModel into a SkinnedMesh per slot. The mesh is then drawn with
 * the armor texture using the EF armature so the armor tracks the patched
 * animations instead of the vanilla HumanoidModel.
 *
 * <p>Caching strategy: bake once per slot at construction. We do not vary the
 * mesh per ArmorItem because Guard Villagers feeds every armor item through
 * the same GuardArmorModel template; the texture / tint changes per item.
 *
 * <p>Limitation: armor models supplied through {@link ClientHooks#getArmorModel}
 * (e.g. mod-overridden HumanoidModels) are ignored; the bake uses the static
 * GuardArmorModel.
 */
public class GuardArmorPatchedLayer extends PatchedLayer<Guard, GuardPatch, HumanoidModel<Guard>, HumanoidArmorLayer<Guard, HumanoidModel<Guard>, HumanoidModel<Guard>>> {
    private static final ModelLayerLocation GUARD_ARMOR_OUTER =
            new ModelLayerLocation(ResourceLocation.withDefaultNamespace("modded/" + GuardVillagers.MODID + "/guard"), "armor_outer");
    private static final ModelLayerLocation GUARD_ARMOR_INNER =
            new ModelLayerLocation(ResourceLocation.withDefaultNamespace("modded/" + GuardVillagers.MODID + "/guard"), "armor_inner");

    private final Map<EquipmentSlot, SkinnedMesh> armorMeshes = new EnumMap<>(EquipmentSlot.class);

    public GuardArmorPatchedLayer(EntityRendererProvider.Context context) {
        bakeForSlot(context, EquipmentSlot.HEAD, GUARD_ARMOR_OUTER);
        bakeForSlot(context, EquipmentSlot.CHEST, GUARD_ARMOR_OUTER);
        bakeForSlot(context, EquipmentSlot.LEGS, GUARD_ARMOR_INNER);
        bakeForSlot(context, EquipmentSlot.FEET, GUARD_ARMOR_OUTER);
    }

    private void bakeForSlot(EntityRendererProvider.Context context, EquipmentSlot slot, ModelLayerLocation layer) {
        ModelPart part = context.getModelSet().bakeLayer(layer);
        HumanoidModel<Guard> model = new GuardArmorModel(part);
        applyVisibilityForSlot(model, slot);
        SkinnedMesh mesh = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.armorMeshes.put(slot, mesh);
    }

    private static void applyVisibilityForSlot(HumanoidModel<?> model, EquipmentSlot slot) {
        // Default: hide everything, then re-enable only the parts that this slot covers.
        model.setAllVisible(false);
        switch (slot) {
            case HEAD -> {
                model.head.visible = true;
                model.hat.visible = true;
            }
            case CHEST -> {
                model.body.visible = true;
                model.rightArm.visible = true;
                model.leftArm.visible = true;
            }
            case LEGS -> {
                model.body.visible = true;
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
            }
            case FEET -> {
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
            }
            default -> {}
        }
    }

    @Override
    protected void renderLayer(GuardPatch entitypatch, Guard guard,
                                HumanoidArmorLayer<Guard, HumanoidModel<Guard>, HumanoidModel<Guard>> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
                continue;
            }

            ItemStack stack = guard.getItemBySlot(slot);
            if (!(stack.getItem() instanceof ArmorItem armorItem)) {
                continue;
            }
            if (slot != armorItem.getEquipmentSlot()) {
                continue;
            }

            SkinnedMesh armorMesh = this.armorMeshes.get(slot);
            if (armorMesh == null) {
                continue;
            }
            armorMesh.initialize();

            ArmorMaterial material = armorItem.getMaterial().value();
            var extensions = net.neoforged.neoforge.client.extensions.common.IClientItemExtensions.of(stack);
            int fallbackColor = extensions.getDefaultDyeColor(stack);
            boolean innerModel = slot == EquipmentSlot.LEGS;

            for (int layerIdx = 0; layerIdx < material.layers().size(); layerIdx++) {
                ArmorMaterial.Layer materialLayer = material.layers().get(layerIdx);
                int packedColor = extensions.getArmorLayerTintColor(stack, guard, materialLayer, layerIdx, fallbackColor);
                if (packedColor == 0) {
                    continue;
                }
                Vector4f color = ColorUtil.unpackToARGBF(packedColor);
                ResourceLocation texture = ClientHooks.getArmorTexture(guard, stack, materialLayer, innerModel, slot);
                RenderType renderType = RenderType.armorCutoutNoCull(texture);
                armorMesh.draw(poseStack, buffer, renderType, packedLight, color.x, color.y, color.z, 1.0F,
                        OverlayTexture.NO_OVERLAY, entitypatch.getArmature(), poses);
            }

            if (stack.hasFoil()) {
                armorMesh.draw(poseStack, buffer, RenderType.armorEntityGlint(), packedLight, 1.0F, 1.0F, 1.0F, 1.0F,
                        OverlayTexture.NO_OVERLAY, entitypatch.getArmature(), poses);
            }
        }
    }
}
