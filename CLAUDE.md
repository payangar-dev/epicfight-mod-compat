# Epic Fight Compat — Principes du projet

Mod NeoForge 1.21.1 qui rend les **entités** et les **armes** d'autres mods compatibles avec **Epic Fight** quand un mapping vers un preset vanilla déjà pris en charge par EF a du sens.

## Objectif

Pour chaque mod cible, deux scopes possibles :

**Entités** :
- Si une entité du mod ressemble fonctionnellement à une entité vanilla déjà patchée par Epic Fight (zombie, skeleton, piglin, etc.) → on la rattache au même patch via le système data-driven d'EF.
- Sinon (mob exotique, boss original, créature avec ses propres animations) → **on ne fait rien**. L'entité conserve son comportement et ses animations d'origine, hors Epic Fight. Forcer une compat foireuse est pire que pas de compat.

**Armes** :
- Si une arme du mod hérite d'une classe vanilla déjà gérée par EF (`SwordItem`, `AxeItem`, `BowItem`, `CrossbowItem`, etc.) et qu'un preset EF colle à son archétype (sword, greatsword, longsword, dagger, spear, tachi…) → on lui assigne explicitement ce preset via le datapack `capabilities/weapons/`.
- Si l'arme n'a pas d'équivalent EF naturel (scythe, staff/wand de spell-casting, arme exotique) → **on ne fait rien**. Soit elle reste vanilla (cas des `CastingItem`), soit elle tombe sur le fallback class-hierarchy d'EF (les `SwordItem` deviennent `epicfight:bokken` par défaut). Mieux vaut un défaut neutre qu'une animation incohérente.

## Comment Epic Fight expose la compat (faits vérifiés)

Source : `~/Minecraft/mods/.sources/epic-fight/` branche `1.21.1` (libs.versions.toml = `21.17.3` au moment de la dernière analyse, le runtime cible la release Modrinth `21.17.3.1` qui inclut un patch de build post-source).

### Système data-driven

- `yesman.epicfight.api.data.reloader.MobPatchReloadListener` charge tout JSON sous le répertoire datapack `epicfight_mobpatch/`.
- Chemin attendu : `data/<target_modid>/epicfight_mobpatch/<entity_path>.json` — le **namespace doit être celui du mod cible**, pas le nôtre. La resource location de l'EntityType est dérivée de `<namespace>:<path-sans-extension>`.
- Format minimal pour réutiliser un patch existant :
  ```json
  { "preset": "minecraft:zombie" }
  ```
- Le `preset` est une resource location d'EntityType vanilla. Epic Fight applique :
  - La même factory de patch (donc les mêmes combat behaviors)
  - La même armature et le même renderer (via `Armatures.registerEntityTypeArmatureByPreset`)
- Le patch datapack a priorité sur les patches Java par défaut (`CommonEntityPatchProvider#getCapability`).

### Attributs EF — point Java incontournable

Epic Fight n'ajoute ses attributs custom (`IMPACT`, `ARMOR_NEGATION`, `STUN_ARMOR`, `MAX_STRIKES`, `WEIGHT`, plus variantes `OFFHAND_*` pour les humanoïdes) qu'aux EntityTypes vanilla codés en dur dans `yesman.epicfight.registry.entries.EpicFightAttributes.Attributes#entityAttributeModificationEvent`. Pour qu'un patch fonctionne réellement sur une entité externe, **on doit subscribe `EntityAttributeModificationEvent` côté mod et appeler `event.add(entityType, EpicFightAttributes.IMPACT)` etc. nous-mêmes**. C'est l'unique partie qui ne peut pas être 100 % datapack.

Helpers à mimer (privés dans EF, dupliqués chez nous dans `EpicFightAttributeHelper`) :
- `common(entityType, event)` → attributs de base : `WEIGHT`, `ARMOR_NEGATION`, `IMPACT`, `MAX_STRIKES`, `STUN_ARMOR`.
- `humanoid(entityType, event)` → `common` + offhand : `OFFHAND_ATTACK_SPEED`, `OFFHAND_MAX_STRIKES`, `OFFHAND_ARMOR_NEGATION`, `OFFHAND_IMPACT`.

### API Java alternative (cas avancés)

`EpicFightEventHooks.Registry.ENTITY_PATCH` permet d'enregistrer un patch programmatiquement. Utile si :
- On veut écrire un `EntityPatch` custom (animations spécifiques, comportements particuliers).
- Une entité ne correspond à aucun preset vanilla mais qu'on veut quand même la patcher.

Inutile pour le cas standard "même chose qu'un zombie vanilla mais avec une autre texture", où le datapack suffit.

## Comment Epic Fight expose la compat armes (faits vérifiés)

### Système data-driven

- `yesman.epicfight.api.data.reloader.ItemCapabilityReloadListener` charge tout JSON sous `data/<modid>/capabilities/{weapons,armors}/<item_path>.json`.
- Le **namespace est celui du mod cible**, le path correspond à la `ResourceLocation` de l'`Item` (sans extension).
- Le payload est parsé en SNBT (`TagParser`), donc le JSON strict est accepté. Format minimal pour assigner un preset :
  ```json
  { "type": "epicfight:greatsword" }
  ```
- Presets builtin (cf. `yesman.epicfight.registry.entries.EpicFightItemCapabilityPresets`) :
  `epicfight:{axe, sword, greatsword, longsword, uchigatana, dagger, trident, shield, pickaxe, shovel, hoe, bokken, spear, tachi, fist, bow, crossbow}`.
- Champs optionnels supportés : `attributes` (par style : `one_hand`, `two_hand`, `common`, etc., avec `impact`, `armor_negation`, `max_strikes`, `damage_bonus`, `speed_bonus`), `swing_sound`, `hit_sound`, `hit_particle`, `custom_tags`, `collider`, `variations`, `custom_data`.

### Cascade de résolution

`CommonItemCapabilityProvider#addDefaultItems` applique cet ordre :
1. **JSON explicite** (`capabilities/weapons/<item>.json`) — priorité max.
2. **Regex de path** (`capabilities/weapons/item_keyword/<type>.json`). Les regexes EF par défaut sont `.*_sword`, `.*_dagger`, `.*_longsword`, `.*_greatsword`, `.*_spear`, `.*_tachi`, `.*_uchigatana`, `.*_axe`, `.*_bow`, `.*_crossbow`, `.*_pickaxe`, `.*_shovel`, `.*_hoe`, `.*_fist`. Le matching est ancré (équivalent `String.matches()` Java) et s'applique à la **resource location complète** (`<namespace>:<path>`), ce qui permet de scoper des regexes à un mod précis (cf. section "Stratégie regex" ci-dessous).
3. **Fallback par classe** (`registerWeaponTypesByClass`) :
   - `SwordItem` → `epicfight:bokken` (le sword preset générique)
   - `AxeItem` → `axe`, `PickaxeItem` → `pickaxe`, `ShovelItem` → `shovel`, `HoeItem` → `hoe`
   - `BowItem` → `bow`, `CrossbowItem` → `crossbow`, `ShieldItem` → `shield`, `ArmorItem` → `armor`, `MapItem` → `map`

Conséquence importante : **un item qui n'hérite d'aucune de ces classes (ex : `CastingItem`) n'obtient aucune capability EF** et reste vanilla. Inversement, un `SwordItem` aura toujours au moins le preset BOKKEN — il n'y a pas de mécanisme pour opt-out d'une capability tout en restant un `SwordItem`.

### Stratégie regex pour mods à grand catalogue

Quand un mod cible expose des dizaines d'armes suivant un pattern régulier (`<material>_<type>` : Simply Swords, Simply More…), écrire un JSON par item ne passe pas à l'échelle. On exploite alors le merge additif d'`ItemKeywordReloadListener.apply()` : plusieurs datapacks contribuant au **même** path `data/epicfight/capabilities/weapons/item_keyword/<type>.json` voient leurs listes `regexes` fusionnées via `regexMap.computeIfAbsent(...).addAll(...)`.

Conséquences pratiques :
- Nos fichiers `item_keyword/<type>.json` vivent obligatoirement sous le namespace `epicfight:` (le path-as-RL doit matcher un weapon type existant via `WeaponTypeReloadListener.get(rl)`).
- Les regexes EF par défaut ne sont **pas écrasées** ; les nôtres viennent en plus.
- On scope chaque regex au namespace du mod cible (ex : `simplyswords:[^_]+_cutlass`) pour éviter les cross-mod accidents.
- Le pattern `[^_]+_<type>` matche `<material>_<type>` exactement (un seul segment matériau sans underscore) ; il ne capture pas les uniques composites comme `magiscythe` (pas de séparateur) — ces uniques restent à mapper par JSON explicite.

Exception au principe "un sous-package par mod cible" : ces fichiers `item_keyword` sont **cross-cutting** (regexes de plusieurs mods cibles concaténées par EF weapon type). On les héberge sous `data/epicfight/capabilities/weapons/item_keyword/` à la racine des resources, séparés des sous-arbres `data/<targetmodid>/` qui restent dédiés aux JSONs explicites du mod cible.

### API Java alternative (cas avancés)

`EpicFightEventHooks.Registry.WEAPON_CAPABILITY_PRESET` permet d'enregistrer un nouveau preset (nouveau type d'arme) programmatiquement. Utile uniquement si on veut créer un preset custom (animations dédiées). Inutile pour assigner un preset existant à une arme externe — le datapack suffit.

## Architecture du mod

```
com.payangar.epicfightcompat
├─ EpicFightCompat                        # Main class, dispatche les events EF
├─ compat
│  ├─ CompatModule                        # Interface contrat d'un module par mod
│  ├─ CompatRegistry                      # Liste les modules + active selon ModList
│  ├─ EpicFightAttributeHelper            # Réplique common/humanoid d'EF
│  └─ <targetmodid>
│     └─ <TargetMod>Module                # Implémentation par mod cible
└─ resources
   └─ data/
      ├─ <targetmodid>/
      │  ├─ epicfight_mobpatch/*.json                  # patches d'entités
      │  └─ capabilities/weapons/*.json                # presets d'armes (JSON par item)
      └─ epicfight/
         └─ capabilities/weapons/item_keyword/*.json   # regexes cross-cutting
```

### Principes

1. **Un sous-package par mod cible.** Pas de logique partagée enfouie dans un dieu-objet.
2. **Activation conditionnelle.** Chaque module déclare son `requiredModId()`. Le registry n'appelle un module que si `ModList.get().isLoaded(modId)`.
3. **Échec silencieux non-bloquant.** Si un module crashe, on log l'erreur et on continue les autres modules — la compat d'un mod ne doit pas casser celle des autres.
4. **Pas de mixin gratuit.** On s'appuie sur les hooks officiels d'Epic Fight (datapack + `EntityAttributeModificationEvent` + éventuellement `EpicFightEventHooks.Registry.ENTITY_PATCH`). Pas de mixin tant que ces hooks suffisent.
5. **Dépendances optional.** Dans `neoforge.mods.toml`, tout mod cible est déclaré `type = "optional"` avec `ordering = "AFTER"`. Seul `epicfight` est `required`.

## Procédure pour ajouter un nouveau mod cible

1. **Ajouter la source du mod cible** au repo central :
   ```
   /add-mc-mod-source <url-github>
   ```
2. **Inventaire** : selon le scope visé, lister soit les EntityTypes (`<mod>EntityTypes.java` ou équivalent), soit les `Item` enregistrés (`<mod>ItemRegistry.java` ou équivalent), avec leur classe parente.
3. **Mapping** :
   - **Entité** : si elle hérite d'une entité vanilla déjà patchée par EF (cf. `CommonEntityPatchProvider#registerVanillaEntityPatches`) → preset. Sinon → on ne fait rien.
   - **Arme** : si elle hérite d'une classe vanilla supportée (`SwordItem`, `AxeItem`, `BowItem`, `CrossbowItem`…) et qu'un preset EF colle à son archétype → assigner explicitement le preset. Sinon → on ne fait rien (laisser au défaut class-hierarchy).
4. **Créer le module Java** `compat/<targetmodid>/<TargetMod>Module.java` :
   - `requiredModId()` retourne le mod ID cible.
   - Pour les entités : `registerAttributes(event)` appelle `EpicFightAttributeHelper.common(et, event)` ou `.humanoid(et, event)` pour chaque entité mappée. Le choix `common` vs `humanoid` dépend du preset : preset humanoïde (zombie, skeleton, piglin, vindicator, witch, drowned, husk, pillager, wither_skeleton, stray) → `humanoid` ; le reste → `common`.
   - Pour les armes : le module peut rester un no-op (juste `requiredModId()`). La compat armes est purement data-driven, aucun code Java requis pour assigner un preset existant.
5. **Créer les JSON** :
   - Entités : `data/<targetmodid>/epicfight_mobpatch/<entity_path>.json`.
   - Armes : `data/<targetmodid>/capabilities/weapons/<item_path>.json`.
6. **Référencer le module** dans `CompatRegistry.MODULES`.
7. **Déclarer la dépendance optionnelle** dans `src/main/resources/META-INF/neoforge.mods.toml` + `gradle.properties` (version range) + `build.gradle` (`replaceProperties`).
8. **Tester** en runtime : lancer le client avec EF + le mod cible, et selon le scope :
   - Entités : spawn une entité, vérifier animations EF + attributs (barre de stun, impact damage).
   - Armes : équiper l'arme, vérifier que le moveset EF correspondant s'applique (combos, hit-stop, collider).

## Conventions

- Code et messages de commit en anglais, documentation en français.
- Les noms de classes de module suivent le pattern `<DisplayName>Module` (`VariantsAndVenturesModule`, `AlexsMobsModule`...).
- Les sous-packages utilisent le `modId` du mod cible en minuscules, **underscores supprimés** pour rester idiomatique Java (`variantsandventures`, `alexsmobs`, `ironsspellbooks` pour le modId `irons_spellbooks`...).
- Aucun commentaire dans le code sauf si le "pourquoi" n'est pas évident (invariant subtil, workaround documenté).

## Points connus / à surveiller

- **Bruit de log si mod cible absent** : nos JSONs sont chargés inconditionnellement par le datapack du mod, donc EF logguera `Mob Patch Exception: No Entity named variantsandventures:gelid` (entités) ou `Item Capability Exception: No item named irons_spellbooks:claymore` (armes) quand le mod n'est pas installé. C'est un warning, pas une erreur — comportement informatif. À traiter si ça devient gênant.
- **Comportements vanilla préservés** : `MobPatch#selectGoalToRemove` ne supprime que `MeleeAttackGoal`, `RangedAttackGoal`, `AnimatedAttackGoal`, `TargetChasingGoal`. Les goals custom qui héritent directement de `Goal` (ex : `GelidSnowballRangedAttackGoal` chez V&V) survivent au patch EF. Bien pour préserver les capacités spéciales, mais peut produire des comportements composites parfois étranges.
