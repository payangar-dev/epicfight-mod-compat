package com.payangar.epicfightcompat.compat.quark;

import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightPatchHelper;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.quark.client.PForgottenRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import org.violetmoon.quark.content.mobs.entity.Forgotten;
import org.violetmoon.quark.content.mobs.module.ForgottenModule;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.world.capabilities.entitypatch.mob.WitherSkeletonPatch;

/**
 * Quark compat module. Drives everything from Java -- no datapack mob patch
 * JSON -- because the {@code "preset": ...} route swaps out the custom
 * {@code ForgottenRenderer} for the vanilla EF skeleton renderer, dropping the
 * dark body texture, the clothing overlay, the glowing eyes, and the sheathed
 * weapon shown on the hip. Same rationale as {@code BygoneNetherModule} /
 * {@code IllagerInvasionModule}.
 *
 * <p>Mapping:
 * <ul>
 *   <li>{@code forgotten} -> {@link WitherSkeletonPatch} + SKELETON armature.
 *       The Forgotten extends {@code Skeleton} (bow + iron sword swap) and the
 *       vanilla renderer scales the model by 1.2x; WitherSkeletonPatch's model
 *       matrix carries the same 1.2x scale, so visual size is preserved.</li>
 * </ul>
 *
 * <p>Skipped entities:
 * <ul>
 *   <li>{@code wraith} -- its {@code WraithModel} is a free-form
 *       {@code EntityModel} (no head, no legs, just a body cube and two arm
 *       cubes that float and oscillate). It does not map onto any EF humanoid
 *       armature; forcing a patch would break the model entirely. The Wraith
 *       keeps its vanilla rendering and AI.</li>
 *   <li>{@code soul_bead} -- MISC-category projectile, no relevant preset.</li>
 *   <li>{@code crab}, {@code foxhound}, {@code shiba}, {@code stoneling},
 *       {@code toretoise}, {@code frog} -- non-humanoid creatures with their
 *       own movesets and no EF preset analog.</li>
 * </ul>
 *
 * <p>Weapons: Quark's items (hammer, pickarang, abacus, ancient tome, trowel,
 * etc.) extend {@code ZetaItem} -- none extend {@code SwordItem},
 * {@code AxeItem}, {@code BowItem} or any other class the EF capability
 * fallback recognizes. Nothing to wire here.
 */
public final class QuarkModule implements CompatModule {
    private static final String MOD_ID = "quark";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        EpicFightAttributeHelper.humanoid(ForgottenModule.forgottenType, event);
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        EntityType<Forgotten> forgotten = ForgottenModule.forgottenType;
        EpicFightPatchHelper.registerEntityPatch(event, forgotten, WitherSkeletonPatch::new);
    }

    @Override
    public void registerArmatures() {
        Armatures.registerEntityTypeArmature(ForgottenModule.forgottenType, Armatures.SKELETON);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(PatchedRenderersEvent.Add event) {
        EntityType<Forgotten> forgotten = ForgottenModule.forgottenType;
        event.addPatchedEntityRenderer(forgotten, entityType -> new PForgottenRenderer(event.getContext(), entityType));
    }
}
