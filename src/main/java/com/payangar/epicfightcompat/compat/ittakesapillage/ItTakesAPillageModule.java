package com.payangar.epicfightcompat.compat.ittakesapillage;

import com.izofar.takesapillage.entity.Archer;
import com.izofar.takesapillage.entity.ClayGolem;
import com.izofar.takesapillage.entity.Legioner;
import com.izofar.takesapillage.entity.Skirmisher;
import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightPatchHelper;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.ittakesapillage.client.PArcherRenderer;
import com.payangar.epicfightcompat.compat.ittakesapillage.client.PClayGolemRenderer;
import com.payangar.epicfightcompat.compat.ittakesapillage.client.PLegionerRenderer;
import com.payangar.epicfightcompat.compat.ittakesapillage.client.PSkirmisherRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;
import yesman.epicfight.gameasset.Armatures;

/**
 * It Takes a Pillage compat module. Drives the entity pipeline entirely from
 * Java -- no datapack mob patch JSON -- because the {@code "preset": ...} route
 * overwrites the patched renderers we register here, swapping the mod's
 * textures/silhouettes for vanilla vindicator/iron-golem visuals. Same
 * rationale as {@code IllagerInvasionModule} / {@code VariantsAndVenturesModule}
 * / {@code BygoneNetherModule}.
 *
 * <p>Entity types are pulled from {@link BuiltInRegistries#ENTITY_TYPE} by
 * resource location rather than referencing {@code ItTakesPillageEntityTypes}
 * directly. The mod's init class exposes its fields as
 * {@code RegistryEntry<EntityType<...>>} (a Resourceful Lib type), and we
 * don't want to drag Resourceful Lib onto our compile classpath just for the
 * supplier wrapper.
 *
 * <p>Patch mapping:
 * <ul>
 *   <li>{@code archer} -> {@link BipedIdleVindicatorPatch}, BIPED armature.
 *       (Vanilla {@code PillagerPatch} is locked to {@code Pillager}; the
 *       {@code RangedBowAttackGoal} survives goal stripping and keeps the
 *       ranged kit alive.)</li>
 *   <li>{@code skirmisher} -> {@link BipedIdleVindicatorPatch}, BIPED armature.
 *       The mod model's custom skirt geometry rides the BODY bone after
 *       baking via {@link yesman.epicfight.api.client.model.transformer.HumanoidModelBaker#VANILLA_TRANSFORMER}.</li>
 *   <li>{@code legioner} -> {@link BipedIdleVindicatorPatch}, BIPED armature.
 *       The mod's {@code ShieldGoal} extends {@link net.minecraft.world.entity.ai.goal.Goal}
 *       directly and survives goal stripping, so the shield still activates
 *       in response to drawn bows even though the model-side shield-arm pose
 *       is bypassed by EF's rig.</li>
 *   <li>{@code clay_golem} -> {@link ClayGolemPatch}, IRON_GOLEM armature.
 *       Re-implementation of {@code IronGolemPatch} parameterized on
 *       {@code ClayGolem} -- {@code IronGolemPatch} itself isn't generic so
 *       can't be reused as-is for {@code EntityType<ClayGolem>}. The renderer
 *       rides {@code Meshes.IRON_GOLEM} (silhouette skews slightly larger
 *       than the mod's clay golem) with both mod-side layers
 *       (crackiness, flower) re-applied.</li>
 * </ul>
 *
 * <p>Custom-baked entity (HierarchicalModel wrapped as {@code HumanoidModel} +
 * {@code HumanoidModelBaker.VANILLA_TRANSFORMER}): Skirmisher. The wrapper
 * subclass lives in {@code client/}.
 */
public final class ItTakesAPillageModule implements CompatModule {
    private static final String MOD_ID = "takesapillage";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        EpicFightAttributeHelper.humanoid(archer(), event);
        EpicFightAttributeHelper.humanoid(skirmisher(), event);
        EpicFightAttributeHelper.humanoid(legioner(), event);
        EpicFightAttributeHelper.common(clayGolem(), event);
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        EpicFightPatchHelper.registerEntityPatch(event, archer(), BipedIdleVindicatorPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, skirmisher(), BipedIdleVindicatorPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, legioner(), BipedIdleVindicatorPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, clayGolem(), ClayGolemPatch::new);
    }

    @Override
    public void registerArmatures() {
        Armatures.registerEntityTypeArmature(archer(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(skirmisher(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(legioner(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(clayGolem(), Armatures.IRON_GOLEM);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(PatchedRenderersEvent.Add event) {
        event.addPatchedEntityRenderer(archer(), entityType -> new PArcherRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(skirmisher(), entityType -> new PSkirmisherRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(legioner(), entityType -> new PLegionerRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(clayGolem(), entityType -> new PClayGolemRenderer(event.getContext(), entityType));
    }

    private static EntityType<Archer> archer() {
        return type("archer");
    }

    private static EntityType<Skirmisher> skirmisher() {
        return type("skirmisher");
    }

    private static EntityType<Legioner> legioner() {
        return type("legioner");
    }

    private static EntityType<ClayGolem> clayGolem() {
        return type("clay_golem");
    }

    @SuppressWarnings("unchecked")
    private static <E extends Entity> EntityType<E> type(String path) {
        return (EntityType<E>) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath(MOD_ID, path));
    }
}
