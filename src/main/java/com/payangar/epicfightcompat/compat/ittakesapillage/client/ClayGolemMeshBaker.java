package com.payangar.epicfightcompat.compat.ittakesapillage.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.izofar.takesapillage.client.model.ClayGolemModel;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import yesman.epicfight.api.client.model.MeshPartDefinition;
import yesman.epicfight.api.client.model.SingleGroupVertexBuilder;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.VanillaModelTransformer.VanillaMeshPartDefinition;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.QuaternionUtils;
import yesman.epicfight.api.utils.math.Vec2f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.gameasset.Armatures;

import java.util.List;
import java.util.Map;

/**
 * Bakes the mod's {@code ClayGolemModel} cubes into an EF {@link SkinnedMesh}
 * rigged on the iron-golem armature, preserving the clay golem's proportions
 * and texture UVs while still benefiting from iron-golem combat animations.
 *
 * <p>Coordinate convention: same preamble as
 * {@link yesman.epicfight.api.client.model.transformer.VanillaModelTransformer}
 * -- 180deg Y rotation, 180deg X rotation, {@code translate(0, -24, 0)} -- so
 * vertices land in EF entity-world space (y up, origin at feet, scaled by
 * 1/16 to convert voxels to blocks). The clay golem model's coordinate range
 * (~42 voxels vertical) lines up closely with the iron-golem entity height
 * (2.7 blocks = 43.2 voxels), so the silhouette stays at clay-golem scale
 * after the transform without extra correction.
 *
 * <p>Skinning strategy: head and body are rigid-bound to single joints
 * (Head, Chest). Arms and legs are <b>split</b> at an elbow/knee y-plane so
 * the upper half binds to the shoulder/hip joint (RA1/LA1/RR1/LR1) and the
 * lower half binds to the next joint down the chain (RA2/LA2/RR2/LR2). This
 * gives a hard hinge at the split y-coordinate rather than a smooth bend
 * (we skip {@code LimbPartTransformer}'s middle-joint flap geometry to keep
 * the splitter small), but iron-golem swing/walk animations now articulate
 * the forearm and lower leg around the elbow/knee.
 *
 * <p>Cap geometry: a naive split leaves both halves as open shells -- the
 * cut plane is empty geometry, so when the joint rotates the bend exposes a
 * see-through void on the outer side. We fix this by emitting a pair of cap
 * quads at the cut plane: one bottom face for the upper half (bound to
 * upperJoint, normal down) and one top face for the lower half (bound to
 * lowerJoint, normal up). Each cap is emitted with both winding orders so
 * it stays visible regardless of which side of the bend the camera is on.
 * Cap UVs are sampled from a side-face polygon at the clip y -- gives the
 * cap a solid color matching the limb's body texture at the elbow/knee level.
 *
 * <p>Clip coords (in EF entity-world voxels, post-preamble) are calibrated
 * against the clay golem's cube positions:
 * <ul>
 *   <li>Arm cube spans world y=8.5..33.5; elbow at y=23 (matches the BIPED
 *       arm convention where the elbow sits at ~58% from the hand).</li>
 *   <li>Leg cube spans world y=0..16; knee at y=8 (midpoint, BIPED convention).</li>
 * </ul>
 *
 * <p>Joint IDs are resolved by name at bake time via
 * {@link Armature#searchJointByName(String)}, so the baker doesn't depend on
 * the iron-golem armature JSON's joint ordering.
 */
public final class ClayGolemMeshBaker {
    private static final float ARM_CLIP_Y = 23.0F;
    private static final float LEG_CLIP_Y = 8.0F;

    private ClayGolemMeshBaker() {}

    public static SkinnedMesh bake(EntityModelSet modelSet) {
        ModelPart root = ClayGolemModel.createBodyLayer().bakeRoot();
        Armature armature = Armatures.IRON_GOLEM.get();

        int headId = armature.searchJointByName("Head").getId();
        int chestId = armature.searchJointByName("Chest").getId();
        int ra1Id = armature.searchJointByName("RA1").getId();
        int ra2Id = armature.searchJointByName("RA2").getId();
        int la1Id = armature.searchJointByName("LA1").getId();
        int la2Id = armature.searchJointByName("LA2").getId();
        int rr1Id = armature.searchJointByName("RR1").getId();
        int rr2Id = armature.searchJointByName("RR2").getId();
        int lr1Id = armature.searchJointByName("LR1").getId();
        int lr2Id = armature.searchJointByName("LR2").getId();

        List<SingleGroupVertexBuilder> vertices = Lists.newArrayList();
        Map<MeshPartDefinition, IntList> indices = Maps.newHashMap();
        IndexCounter counter = new IndexCounter();

        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(QuaternionUtils.YP.rotationDegrees(180.0F));
        poseStack.mulPose(QuaternionUtils.XP.rotationDegrees(180.0F));
        poseStack.translate(0.0F, -24.0F, 0.0F);

        bakeRigidPart(poseStack, "head", root.getChild("head"), headId, vertices, indices, counter);
        bakeRigidPart(poseStack, "body", root.getChild("body"), chestId, vertices, indices, counter);
        bakeSplitPart(poseStack, "right_arm", root.getChild("right_arm"), ra1Id, ra2Id, ARM_CLIP_Y, vertices, indices, counter);
        bakeSplitPart(poseStack, "left_arm", root.getChild("left_arm"), la1Id, la2Id, ARM_CLIP_Y, vertices, indices, counter);
        bakeSplitPart(poseStack, "right_leg", root.getChild("right_leg"), rr1Id, rr2Id, LEG_CLIP_Y, vertices, indices, counter);
        bakeSplitPart(poseStack, "left_leg", root.getChild("left_leg"), lr1Id, lr2Id, LEG_CLIP_Y, vertices, indices, counter);

        return SingleGroupVertexBuilder.loadVertexInformation(vertices, indices);
    }

    private static void bakeRigidPart(PoseStack poseStack, String name, ModelPart part, int jointId,
                                       List<SingleGroupVertexBuilder> vertices,
                                       Map<MeshPartDefinition, IntList> indices,
                                       IndexCounter counter) {
        PartPose initialPose = part.getInitialPose();
        poseStack.pushPose();
        poseStack.translate(initialPose.x, initialPose.y, initialPose.z);
        poseStack.mulPose(new Quaternionf().rotationZYX(initialPose.zRot, initialPose.yRot, initialPose.xRot));

        MeshPartDefinition partDef = VanillaMeshPartDefinition.of(name);
        for (ModelPart.Cube cube : part.cubes) {
            bakeQuad(poseStack, partDef, cube, jointId, vertices, indices, counter);
        }
        for (Map.Entry<String, ModelPart> child : part.children.entrySet()) {
            bakeRigidPart(poseStack, child.getKey(), child.getValue(), jointId, vertices, indices, counter);
        }

        poseStack.popPose();
    }

    private static void bakeSplitPart(PoseStack poseStack, String name, ModelPart part,
                                       int upperJoint, int lowerJoint, float yClipCoord,
                                       List<SingleGroupVertexBuilder> vertices,
                                       Map<MeshPartDefinition, IntList> indices,
                                       IndexCounter counter) {
        PartPose initialPose = part.getInitialPose();
        poseStack.pushPose();
        poseStack.translate(initialPose.x, initialPose.y, initialPose.z);
        poseStack.mulPose(new Quaternionf().rotationZYX(initialPose.zRot, initialPose.yRot, initialPose.xRot));

        MeshPartDefinition partDef = VanillaMeshPartDefinition.of(name);
        for (ModelPart.Cube cube : part.cubes) {
            bakeCubeWithSplit(poseStack, partDef, cube, upperJoint, lowerJoint, yClipCoord, vertices, indices, counter);
        }
        for (Map.Entry<String, ModelPart> child : part.children.entrySet()) {
            bakeSplitPart(poseStack, child.getKey(), child.getValue(), upperJoint, lowerJoint, yClipCoord, vertices, indices, counter);
        }

        poseStack.popPose();
    }

    private static void bakeQuad(PoseStack poseStack, MeshPartDefinition partDef, ModelPart.Cube cube,
                                  int jointId, List<SingleGroupVertexBuilder> vertices,
                                  Map<MeshPartDefinition, IntList> indices,
                                  IndexCounter counter) {
        for (ModelPart.Polygon quad : cube.polygons) {
            Vector3f norm = new Vector3f(quad.normal);
            norm.mul(poseStack.last().normal());
            Matrix4f matrix = poseStack.last().pose();

            for (ModelPart.Vertex vertex : quad.vertices) {
                Vector4f pos = new Vector4f(vertex.pos, 1.0F);
                pos.mul(matrix);
                emitVertex(vertices, pos.x(), pos.y(), pos.z(), norm, vertex.u, vertex.v, jointId);
            }

            counter.triangulate(indices, partDef);
        }
    }

    /**
     * Bakes a limb cube split along {@code yClipCoord}: polygons that
     * straddle the clip line are cut in two with new clip points on the
     * y-spanning edges (UVs interpolated linearly). After all polygons are
     * emitted, two cap quads are added at the cut plane (one per half) to
     * fill what would otherwise be an open-shell void at the bend.
     */
    private static void bakeCubeWithSplit(PoseStack poseStack, MeshPartDefinition partDef, ModelPart.Cube cube,
                                           int upperJoint, int lowerJoint, float yClipCoord,
                                           List<SingleGroupVertexBuilder> vertices,
                                           Map<MeshPartDefinition, IntList> indices,
                                           IndexCounter counter) {
        Matrix4f matrix = poseStack.last().pose();

        // Pre-pass: compute world-space cube extent and sample a UV at clip y.
        float xMin = Float.POSITIVE_INFINITY, xMax = Float.NEGATIVE_INFINITY;
        float yMin = Float.POSITIVE_INFINITY, yMax = Float.NEGATIVE_INFINITY;
        float zMin = Float.POSITIVE_INFINITY, zMax = Float.NEGATIVE_INFINITY;
        float capU = 0.0F, capV = 0.0F;
        boolean sampledCapUV = false;

        for (ModelPart.Polygon quad : cube.polygons) {
            Vector3f[] corners = {
                    transformedPos(quad.vertices[0], matrix),
                    transformedPos(quad.vertices[1], matrix),
                    transformedPos(quad.vertices[2], matrix),
                    transformedPos(quad.vertices[3], matrix)};
            for (Vector3f c : corners) {
                if (c.x() < xMin) xMin = c.x();
                if (c.x() > xMax) xMax = c.x();
                if (c.y() < yMin) yMin = c.y();
                if (c.y() > yMax) yMax = c.y();
                if (c.z() < zMin) zMin = c.z();
                if (c.z() > zMax) zMax = c.z();
            }
            // Sample UV from the first side face we see (vertices 1 and 2 are at different y).
            if (!sampledCapUV && Math.abs(corners[1].y() - corners[2].y()) > 1.0e-4F) {
                float t = (yClipCoord - corners[1].y()) / (corners[2].y() - corners[1].y());
                t = Math.max(0.0F, Math.min(1.0F, t));
                capU = quad.vertices[1].u;
                capV = quad.vertices[1].v + (quad.vertices[2].v - quad.vertices[1].v) * t;
                sampledCapUV = true;
            }
        }

        boolean clipInsideCube = yClipCoord > yMin && yClipCoord < yMax;

        // Main pass: split polygons crossing the clip line, emit the rest rigid.
        for (ModelPart.Polygon quad : cube.polygons) {
            Vector3f norm = new Vector3f(quad.normal);
            norm.mul(poseStack.last().normal());

            Vector3f p0 = transformedPos(quad.vertices[0], matrix);
            Vector3f p1 = transformedPos(quad.vertices[1], matrix);
            Vector3f p2 = transformedPos(quad.vertices[2], matrix);
            Vector3f p3 = transformedPos(quad.vertices[3], matrix);
            float u0 = quad.vertices[0].u, v0 = quad.vertices[0].v;
            float u1 = quad.vertices[1].u, v1 = quad.vertices[1].v;
            float u2 = quad.vertices[2].u, v2 = quad.vertices[2].v;
            float u3 = quad.vertices[3].u, v3 = quad.vertices[3].v;

            boolean spans = (p1.y() > yClipCoord) != (p2.y() > yClipCoord);

            if (!spans) {
                int jointId = p0.y() > yClipCoord ? upperJoint : lowerJoint;
                emitVertex(vertices, p0.x(), p0.y(), p0.z(), norm, u0, v0, jointId);
                emitVertex(vertices, p1.x(), p1.y(), p1.z(), norm, u1, v1, jointId);
                emitVertex(vertices, p2.x(), p2.y(), p2.z(), norm, u2, v2, jointId);
                emitVertex(vertices, p3.x(), p3.y(), p3.z(), norm, u3, v3, jointId);
                counter.triangulate(indices, partDef);
                continue;
            }

            float distance = p2.y() - p1.y();
            float t = (yClipCoord - p1.y()) / distance;
            Vector3f clip12 = lerp(p1, p2, t);
            Vector3f clip03 = lerp(p0, p3, t);
            float clipU12 = u1;
            float clipV12 = v1 + (v2 - v1) * t;
            float clipU03 = u0;
            float clipV03 = v0 + (v3 - v0) * t;

            int upperId, lowerId;
            if (distance > 0) {
                upperId = lowerJoint;
                lowerId = upperJoint;
            } else {
                upperId = upperJoint;
                lowerId = lowerJoint;
            }

            emitVertex(vertices, p0.x(), p0.y(), p0.z(), norm, u0, v0, upperId);
            emitVertex(vertices, p1.x(), p1.y(), p1.z(), norm, u1, v1, upperId);
            emitVertex(vertices, clip12.x(), clip12.y(), clip12.z(), norm, clipU12, clipV12, upperId);
            emitVertex(vertices, clip03.x(), clip03.y(), clip03.z(), norm, clipU03, clipV03, upperId);
            counter.triangulate(indices, partDef);

            emitVertex(vertices, clip03.x(), clip03.y(), clip03.z(), norm, clipU03, clipV03, lowerId);
            emitVertex(vertices, clip12.x(), clip12.y(), clip12.z(), norm, clipU12, clipV12, lowerId);
            emitVertex(vertices, p2.x(), p2.y(), p2.z(), norm, u2, v2, lowerId);
            emitVertex(vertices, p3.x(), p3.y(), p3.z(), norm, u3, v3, lowerId);
            counter.triangulate(indices, partDef);
        }

        if (clipInsideCube && sampledCapUV) {
            emitCutPlaneCaps(vertices, indices, partDef, counter,
                    xMin, xMax, zMin, zMax, yClipCoord,
                    upperJoint, lowerJoint, capU, capV);
        }
    }

    /**
     * Emits two cap quads at the cut plane to seal the upper and lower halves
     * after a split. Each cap is double-wound so it stays visible regardless
     * of which side the camera ends up on during a bend.
     */
    private static void emitCutPlaneCaps(List<SingleGroupVertexBuilder> vertices,
                                          Map<MeshPartDefinition, IntList> indices,
                                          MeshPartDefinition partDef, IndexCounter counter,
                                          float xMin, float xMax, float zMin, float zMax, float y,
                                          int upperJoint, int lowerJoint, float u, float v) {
        Vector3f downNormal = new Vector3f(0.0F, -1.0F, 0.0F);
        Vector3f upNormal = new Vector3f(0.0F, 1.0F, 0.0F);

        // Upper half: cap on its underside, facing down. Both windings.
        emitCapQuad(vertices, indices, partDef, counter, xMin, xMax, zMin, zMax, y, downNormal, u, v, upperJoint, false);
        emitCapQuad(vertices, indices, partDef, counter, xMin, xMax, zMin, zMax, y, downNormal, u, v, upperJoint, true);

        // Lower half: cap on its upper side, facing up. Both windings.
        emitCapQuad(vertices, indices, partDef, counter, xMin, xMax, zMin, zMax, y, upNormal, u, v, lowerJoint, false);
        emitCapQuad(vertices, indices, partDef, counter, xMin, xMax, zMin, zMax, y, upNormal, u, v, lowerJoint, true);
    }

    private static void emitCapQuad(List<SingleGroupVertexBuilder> vertices,
                                     Map<MeshPartDefinition, IntList> indices,
                                     MeshPartDefinition partDef, IndexCounter counter,
                                     float xMin, float xMax, float zMin, float zMax, float y,
                                     Vector3f normal, float u, float v, int jointId, boolean reverseWinding) {
        if (reverseWinding) {
            emitVertex(vertices, xMin, y, zMin, normal, u, v, jointId);
            emitVertex(vertices, xMax, y, zMin, normal, u, v, jointId);
            emitVertex(vertices, xMax, y, zMax, normal, u, v, jointId);
            emitVertex(vertices, xMin, y, zMax, normal, u, v, jointId);
        } else {
            emitVertex(vertices, xMin, y, zMin, normal, u, v, jointId);
            emitVertex(vertices, xMin, y, zMax, normal, u, v, jointId);
            emitVertex(vertices, xMax, y, zMax, normal, u, v, jointId);
            emitVertex(vertices, xMax, y, zMin, normal, u, v, jointId);
        }
        counter.triangulate(indices, partDef);
    }

    private static Vector3f transformedPos(ModelPart.Vertex vertex, Matrix4f matrix) {
        Vector4f v = new Vector4f(vertex.pos, 1.0F);
        v.mul(matrix);
        return new Vector3f(v.x(), v.y(), v.z());
    }

    private static Vector3f lerp(Vector3f a, Vector3f b, float t) {
        return new Vector3f(
                a.x() + (b.x() - a.x()) * t,
                a.y() + (b.y() - a.y()) * t,
                a.z() + (b.z() - a.z()) * t);
    }

    private static void emitVertex(List<SingleGroupVertexBuilder> vertices,
                                    float x, float y, float z, Vector3f norm, float u, float v, int jointId) {
        vertices.add(new SingleGroupVertexBuilder()
                .setPosition(new Vec3f(x, y, z).scale(0.0625F))
                .setNormal(new Vec3f(norm.x(), norm.y(), norm.z()))
                .setTextureCoordinate(new Vec2f(u, v))
                .setEffectiveJointIDs(new Vec3f(jointId, 0, 0))
                .setEffectiveJointWeights(new Vec3f(1.0F, 0.0F, 0.0F))
                .setEffectiveJointNumber(1));
    }

    /**
     * Epic Fight keeps {@code PartTransformer.triangluatePolygon} and its
     * {@code IndexCounter} package-private on 1.20.1, so the quad-to-triangle
     * index layout is reproduced here: corners are emitted as (0, 1, 3, 3, 1, 2),
     * each repeated three times because the mesh stores one index per vertex
     * attribute, then the base advances by one quad.
     */
    private static final class IndexCounter {
        private static final int[] CORNERS = {0, 1, 3, 3, 1, 2};

        private int base;

        void triangulate(Map<MeshPartDefinition, IntList> indices, MeshPartDefinition partDefinition) {
            IntList list = indices.computeIfAbsent(partDefinition, key -> new IntArrayList());

            for (int corner : CORNERS) {
                for (int i = 0; i < 3; i++) {
                    list.add(this.base + corner);
                }
            }

            this.base += 4;
        }
    }
}
