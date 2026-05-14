package com.payangar.epicfightcompat.compat.supplementaries;

import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.supplementaries.client.PPlundererRenderer;
import net.mehvahdjukaar.supplementaries.common.entities.PlundererEntity;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.event.types.registry.RegisterPatchedRenderersEvent;
import yesman.epicfight.api.event.types.registry.EntityPatchRegistryEvent;
import yesman.epicfight.gameasset.Armatures;

/**
 * Supplementaries compat module. Scope is entity-only -- the mod ships no
 * weapons that hit an EF preset (its {@code SlingshotItem} extends
 * {@code ProjectileWeaponItem} directly without going through {@code BowItem}
 * or {@code CrossbowItem}, and {@code WrenchItem} is a plain {@code Item} that
 * borrows axe attributes for combat math but isn't an {@code AxeItem}).
 *
 * <p>Plunderer is an {@link net.minecraft.world.entity.monster.AbstractIllager}
 * that fights melee with a golden sword (and switches to crossbow only via
 * raid buffs at higher waves). The natural EF analog is
 * {@link yesman.epicfight.world.capabilities.entitypatch.mob.VindicatorPatch};
 * we use the {@link BipedIdleVindicatorPatch} variant so the idle pose keeps
 * the sword visible instead of crossing the arms.
 *
 * <p>Goes through the full-Java pipeline (entity patch + armature + patched
 * renderer in Java) rather than the {@code "preset": "minecraft:vindicator"}
 * datapack route: the datapack route would re-route the renderer to
 * {@code PIllagerRenderer} backed by {@code Meshes.ILLAGER}, stripping the
 * Plunderer's wide-brim pirate hat and skirt. The custom
 * {@link PPlundererRenderer} bakes the mod's own {@code PlundererModel} into
 * an EF mesh, preserving both decorative parts through combat animations.
 *
 * <p>Out of scope:
 * <ul>
 *   <li>{@code red_merchant} extends {@code AbstractVillager} -- EF doesn't
 *       patch villagers, no preset analog.</li>
 *   <li>{@code hat_stand} is a static armor stand variant.</li>
 *   <li>{@code falling_urn}/{@code falling_ash}/{@code falling_sack} and the
 *       projectile entities (bomb, cannonball, brick, slimeball, rope arrow,
 *       slingshot projectile) are MISC entities, not combat targets.</li>
 *   <li>{@code dispenser_minecart} and {@code cannon_boat} are vehicles.</li>
 * </ul>
 */
public final class SupplementariesModule implements CompatModule {
    private static final String MOD_ID = "supplementaries";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        EpicFightAttributeHelper.humanoid(ModEntities.PLUNDERER.get(), event);
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        EntityType<PlundererEntity> plunderer = ModEntities.PLUNDERER.get();
        event.registerEntityPatch(plunderer, BipedIdleVindicatorPatch::new);
    }

    @Override
    public void registerArmatures() {
        Armatures.registerEntityTypeArmature(ModEntities.PLUNDERER.get(), Armatures.BIPED);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(RegisterPatchedRenderersEvent.AddEntity event) {
        EntityType<PlundererEntity> plunderer = ModEntities.PLUNDERER.get();
        event.addPatchedEntityRenderer(plunderer, entityType -> new PPlundererRenderer(event.getContext(), entityType));
    }
}
