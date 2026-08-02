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
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import tallestegg.guardvillagers.client.GuardClientEvents;
import tallestegg.guardvillagers.client.models.GuardArmorModel;
import tallestegg.guardvillagers.entities.Guard;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.client.renderer.patched.layer.WearableItemLayer;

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
 * <p>Limitation: armor models supplied through
 * {@code ForgeHooksClient.getArmorModel} (e.g. mod-overridden HumanoidModels)
 * are ignored; the bake uses the static GuardArmorModel.
 */
public class GuardArmorPatchedLayer extends PatchedLayer<Guard, GuardPatch, HumanoidModel<Guard>, HumanoidArmorLayer<Guard, HumanoidModel<Guard>, HumanoidModel<Guard>>> {
    // Guard Villagers exposes its own ModelLayerLocations on 1.20.1.
    private static final ModelLayerLocation GUARD_ARMOR_OUTER = GuardClientEvents.GUARD_ARMOR_OUTER;
    private static final ModelLayerLocation GUARD_ARMOR_INNER = GuardClientEvents.GUARD_ARMOR_INNER;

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
            if (slot.getType() != EquipmentSlot.Type.ARMOR) {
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

            // 1.20.1 armor has no layer list and no per-layer tint hook: a piece is
            // one texture, plus an "overlay" pass for dyeables (undyed base + dyed
            // overlay). Mirrors EF's own WearableItemLayer on this version.
            if (armorItem instanceof DyeableLeatherItem dyeableItem) {
                int packedColor = dyeableItem.getColor(stack);
                float r = (float) (packedColor >> 16 & 255) / 255.0F;
                float g = (float) (packedColor >> 8 & 255) / 255.0F;
                float b = (float) (packedColor & 255) / 255.0F;

                drawArmor(poseStack, buffer, packedLight, armorMesh, entitypatch, poses, r, g, b,
                        WearableItemLayer.getArmorResource(guard, stack, slot, null));
                drawArmor(poseStack, buffer, packedLight, armorMesh, entitypatch, poses, 1.0F, 1.0F, 1.0F,
                        WearableItemLayer.getArmorResource(guard, stack, slot, "overlay"));
            } else {
                drawArmor(poseStack, buffer, packedLight, armorMesh, entitypatch, poses, 1.0F, 1.0F, 1.0F,
                        WearableItemLayer.getArmorResource(guard, stack, slot, null));
            }

            if (stack.hasFoil()) {
                armorMesh.draw(poseStack, buffer, RenderType.armorEntityGlint(), packedLight, 1.0F, 1.0F, 1.0F, 1.0F,
                        OverlayTexture.NO_OVERLAY, entitypatch.getArmature(), poses);
            }
        }
    }

    private static void drawArmor(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                   SkinnedMesh armorMesh, GuardPatch entitypatch, OpenMatrix4f[] poses,
                                   float r, float g, float b, ResourceLocation texture) {
        armorMesh.draw(poseStack, buffer, RenderType.armorCutoutNoCull(texture), packedLight, r, g, b, 1.0F,
                OverlayTexture.NO_OVERLAY, entitypatch.getArmature(), poses);
    }
}
