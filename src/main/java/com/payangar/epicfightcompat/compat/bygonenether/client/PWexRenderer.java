package com.payangar.epicfightcompat.compat.bygonenether.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.izofar.bygonenether.client.model.WexModel;
import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Vex;
import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.world.capabilities.entitypatch.mob.VexPatch;

/**
 * Patched renderer for Bygone Nether's Wex (Vex variant). The custom
 * {@link WexModel} overrides {@code bodyParts()} to include its wings on top of
 * the standard HumanoidModel parts, so {@link HumanoidModelBaker#VANILLA_TRANSFORMER}
 * picks them up and bakes them as extra chest-bound partitions.
 *
 * <p>Wex is a small flying mob ({@code 0.4 x 0.8} hitbox) -- the vanilla renderer
 * applies {@code poseStack.scale(0.4F)} to compress the humanoid model down to
 * that size. We replicate the scale on the EF render pose so the patched mesh
 * matches the hitbox.
 */
public class PWexRenderer extends PatchedLivingEntityRenderer<Vex, VexPatch,
        HumanoidModel<Vex>, MobRenderer<Vex, HumanoidModel<Vex>>, SkinnedMesh> {

    private static final float WEX_SCALE = 0.4F;

    private final AssetAccessor<SkinnedMesh> mesh;

    public PWexRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        WexModel model = new WexModel(WexModel.createBodyLayer().bakeRoot());
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/wex"),
                baked);
    }

    @Override
    public void mulPoseStack(PoseStack poseStack, Armature armature, Vex entity, VexPatch entitypatch, float partialTicks) {
        super.mulPoseStack(poseStack, armature, entity, entitypatch, partialTicks);
        poseStack.scale(WEX_SCALE, WEX_SCALE, WEX_SCALE);
    }

    @Override
    public void setJointTransforms(VexPatch entitypatch, Armature armature, Pose pose, float partialTicks) {
        // No-op: Wex animations come from VexPatch; nothing extra to inject.
    }

    @Override
    protected float getDefaultLayerHeightCorrection() {
        return 0.75F;
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
