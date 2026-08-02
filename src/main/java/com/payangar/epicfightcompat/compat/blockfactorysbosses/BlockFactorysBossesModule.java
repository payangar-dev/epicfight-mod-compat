package com.payangar.epicfightcompat.compat.blockfactorysbosses;

import com.payangar.epicfightcompat.compat.CompatModule;

/**
 * Bosses'Rise (Block Factory's Bosses) compat module. Weapons only -- entities
 * are skipped per project scope: every boss in the pack ships its own GeckoLib
 * rig and bespoke moveset (sandworm, yeti, infernal dragon, kraken, knights),
 * none of them map cleanly onto an EF preset.
 *
 * <p>Mod is closed-source, so the inventory below was extracted from the
 * shipped jar (item classes + DeferredRegister names in
 * {@code BossesRiseItems}).
 *
 * <p>Weapon mapping (JSON in {@code data/block_factorys_bosses/capabilities/weapons/}):
 * <ul>
 *   <li>{@code warrior_sword} (AnimatedSwordItem -> SwordItem) -> {@code epicfight:sword}.</li>
 *   <li>{@code dagger} (AnimatedSwordItem -> SwordItem) -> {@code epicfight:dagger}.</li>
 *   <li>{@code knight_sword} (AnimatedSwordItem -> SwordItem) -> {@code epicfight:longsword}
 *       (medieval-knight kit fits the longsword moveset better than the generic sword one).</li>
 *   <li>{@code large_sword} (AnimatedSwordItem -> SwordItem) -> {@code epicfight:greatsword}.</li>
 *   <li>{@code pirate_saber} (SwordItem) -> {@code epicfight:sword}
 *       (no dedicated saber preset; mirrors {@code block_factorys_bosses} siblings).</li>
 *   <li>{@code kraken_trident} (TridentItem) -> {@code epicfight:trident}.</li>
 *   <li>{@code dragon_guard_shield}, {@code enhanced_shield} (both extend
 *       {@code ShieldItem}) -> {@code epicfight:shield} (explicit JSON;
 *       user-requested override of the class-hierarchy fallback, which would
 *       resolve to the same preset anyway).</li>
 * </ul>
 *
 * <p>Skipped weapons:
 * <ul>
 *   <li>{@code ice_gauntlet} (extends {@code ShieldItem}) -- handled by EF's
 *       class-hierarchy fallback ({@code ShieldItem} -> {@code epicfight:shield});
 *       no explicit JSON needed.</li>
 *   <li>{@code sandworm_gauntlet}, {@code undying_tentacle} -- plain {@code Item} +
 *       {@code GeoItem}, drive their own GeckoLib animations and have no EF
 *       analog. Leaving them vanilla preserves the mod's special-attack logic.</li>
 *   <li>{@code dragon_shank}, {@code dragon_bone}, {@code kraken_tooth} -- plain
 *       {@code Item}s used as crafting ingredients / quest items, not weapons.</li>
 * </ul>
 *
 * <p>Module stays a no-op: weapon compat is purely data-driven through the
 * capabilities JSONs.
 */
public final class BlockFactorysBossesModule implements CompatModule {
    private static final String MOD_ID = "block_factorys_bosses";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }
}
