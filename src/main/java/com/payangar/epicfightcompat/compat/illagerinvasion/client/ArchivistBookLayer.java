package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import fuzs.illagerinvasion.world.entity.monster.Archivist;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.EvokerPatch;

/**
 * Mirrors the floating-book pass embedded in {@code ArchivistRender}'s anonymous
 * {@code ItemInHandLayer} override. We render the enchanting-table book model
 * behind the Archivist's torso, rotated so it faces the right way. When the
 * Archivist is casting, the book pans out to the side and tilts forward, exactly
 * as in the vanilla mod renderer.
 *
 * <p>Coordinate setup: when EF calls {@code renderLayer}, the {@code poseStack}
 * is in entity world space -- rotated to face the entity's yaw, but <b>without</b>
 * the {@code scale(-1, -1, 1)} + {@code translate(0, -1.501, 0)} that vanilla
 * {@code LivingEntityRenderer.render} applies before iterating layers. We
 * re-apply that vanilla pair here so the mod's original
 * {@code translate(0, 0.362, -0.5)} + {@code Y-axis 270°} math lands exactly
 * where vanilla rendering puts it (chest height behind the body).
 *
 * <p>Joint-matrix-based positioning (the {@code RenderOriginalModelLayer}
 * approach) is intentionally avoided: the mod's offsets are tuned against the
 * vanilla "model origin near top of head with Y flipped" convention, not against
 * any specific EF joint pivot.
 */
public class ArchivistBookLayer extends PatchedLayer<Archivist, EvokerPatch<Archivist>,
        net.minecraft.client.model.IllagerModel<Archivist>, net.minecraft.client.renderer.entity.layers.RenderLayer<Archivist, net.minecraft.client.model.IllagerModel<Archivist>>> {

    private static final Material BOOK_LOCATION = new Material(
            InventoryMenu.BLOCK_ATLAS,
            ResourceLocation.withDefaultNamespace("entity/enchanting_table_book"));

    private final BookModel book;

    public ArchivistBookLayer(EntityModelSet modelSet) {
        this.book = new BookModel(modelSet.bakeLayer(ModelLayers.BOOK));
    }

    @Override
    protected void renderLayer(EvokerPatch<Archivist> entitypatch, Archivist archivist,
                                net.minecraft.client.renderer.entity.layers.RenderLayer<Archivist, net.minecraft.client.model.IllagerModel<Archivist>> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        poseStack.translate(0.0D, 0.362D, -0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
        if (archivist.isCastingSpell()) {
            poseStack.translate(-0.4D, 0.0D, 0.0D);
            this.book.setupAnim(0.0F, 10.0F + Mth.cos((float) archivist.tickCount) * 0.55F, 0.0F, 1.05F);
            poseStack.mulPose(Axis.ZN.rotationDegrees(30.0F));
        } else {
            this.book.setupAnim(0.0F, 0.0F, 0.0F, 0.0F);
        }
        VertexConsumer vertexConsumer = BOOK_LOCATION.buffer(buffer, RenderType::entitySolid);
        this.book.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
