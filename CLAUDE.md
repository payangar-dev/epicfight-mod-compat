# Epic Fight Compat — Principes du projet

Mod Forge 1.20.1 qui rend les **entités** et les **armes** d'autres mods compatibles avec **Epic Fight** quand un mapping vers un preset vanilla déjà pris en charge par EF a du sens.

## Objectif

Pour chaque mod cible, deux scopes possibles :

**Entités** :
- Si une entité du mod ressemble fonctionnellement à une entité vanilla déjà patchée par Epic Fight (zombie, skeleton, piglin, etc.) → on la rattache au même patch via le système data-driven d'EF.
- Sinon (mob exotique, boss original, créature avec ses propres animations) → **on ne fait rien**. L'entité conserve son comportement et ses animations d'origine, hors Epic Fight. Forcer une compat foireuse est pire que pas de compat.

**Armes** :
- Si une arme du mod hérite d'une classe vanilla déjà gérée par EF (`SwordItem`, `AxeItem`, `BowItem`, `CrossbowItem`, etc.) et qu'un preset EF colle à son archétype (sword, greatsword, longsword, dagger, spear, tachi…) → on lui assigne explicitement ce preset via le datapack `capabilities/weapons/`.
- Si l'arme n'a pas d'équivalent EF naturel (scythe, staff/wand de spell-casting, arme exotique) → **on ne fait rien**. Soit elle reste vanilla (cas des `CastingItem`), soit elle tombe sur le fallback class-hierarchy d'EF (les `SwordItem` deviennent `epicfight:sword` par défaut sur 1.20.1). Mieux vaut un défaut neutre qu'une animation incohérente.

## Comment Epic Fight expose la compat (faits vérifiés)

Source : `~/Minecraft/mods/.sources/epic-fight/` branche `1.20.1` (gradle.properties = `20.14.17`, qui correspond exactement à la release Modrinth `20.14.17-mc1.20.1-forge` ciblée au runtime).

> **Branche divergente.** Cette branche cible Forge 1.20.1 ; `main`/`1.21.1` cible NeoForge 1.21.1. Les deux ne doivent pas être mergées : le loader, les packages d'Epic Fight, les versions des mods cibles et une partie des mappings diffèrent. Les écarts sont recensés dans « Écarts avec la branche 1.21.1 » en fin de document.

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

Epic Fight n'ajoute ses attributs custom (`IMPACT`, `ARMOR_NEGATION`, `STUN_ARMOR`, `MAX_STRIKES`, `WEIGHT`, plus variantes `OFFHAND_*` pour les humanoïdes) qu'aux EntityTypes vanilla codés en dur dans `yesman.epicfight.world.entity.ai.attribute.EpicFightAttributes#entityAttributeModificationEvent`. Pour qu'un patch fonctionne réellement sur une entité externe, **on doit subscribe `EntityAttributeModificationEvent` (mod bus Forge) côté mod et appeler `event.add(entityType, EpicFightAttributes.IMPACT.get())` etc. nous-mêmes** (les attributs sont des `RegistryObject<Attribute>` en 1.20.1, d'où le `.get()`). C'est l'unique partie qui ne peut pas être 100 % datapack.

Helpers à mimer (privés dans EF, dupliqués chez nous dans `EpicFightAttributeHelper`) :
- `common(entityType, event)` → attributs de base : `WEIGHT`, `ARMOR_NEGATION`, `IMPACT`, `MAX_STRIKES`, `STUN_ARMOR`.
- `humanoid(entityType, event)` → `common` + offhand : `OFFHAND_ATTACK_SPEED`, `OFFHAND_MAX_STRIKES`, `OFFHAND_ARMOR_NEGATION`, `OFFHAND_IMPACT`.

### API Java alternative (cas avancés)

`yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent` (mod bus Forge) permet d'enregistrer un patch programmatiquement. Il expose la map brute `Map<EntityType<?>, Function<Entity, Supplier<EntityPatch<?>>>>` via `getTypeEntry()` ; on passe par le wrapper maison `EpicFightPatchHelper.registerEntityPatch(...)`. Les constructeurs de patch EF sont **sans argument** sur cette version (l'entité arrive via `EntityPatch#onConstructed`). Utile si :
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
- Presets builtin (cf. `WeaponTypeReloadListener#registerDefaultWeaponTypes` + `WeaponCapabilityPresets`) :
  `epicfight:{axe, fist, hoe, pickaxe, shovel, sword, spear, greatsword, uchigatana, tachi, longsword, dagger, bow, crossbow, trident, shield}`.
  **Pas de `bokken` en 1.20.1** (preset introduit plus tard) : ne pas le référencer dans un JSON ni dans un `item_keyword`.
- Champs optionnels supportés : `attributes` (par style : `one_hand`, `two_hand`, `common`, etc., avec `impact`, `armor_negation`, `max_strikes`, `damage_bonus`, `speed_bonus`), `swing_sound`, `hit_sound`, `hit_particle`, `custom_tags`, `collider`, `variations`, `custom_data`.

### Cascade de résolution

`CommonItemCapabilityProvider#addDefaultItems` applique cet ordre :
1. **JSON explicite** (`capabilities/weapons/<item>.json`) — priorité max.
2. **Regex de path** (`capabilities/weapons/item_keyword/<type>.json`). Les regexes EF par défaut sont `.*_sword`, `.*_dagger`, `.*_longsword`, `.*_greatsword`, `.*_spear`, `.*_tachi`, `.*_uchigatana`, `.*_axe`, `.*_bow`, `.*_crossbow`, `.*_pickaxe`, `.*_shovel`, `.*_hoe`, `.*_fist`. Le matching est ancré (équivalent `String.matches()` Java) et s'applique à la **resource location complète** (`<namespace>:<path>`), ce qui permet de scoper des regexes à un mod précis (cf. section "Stratégie regex" ci-dessous).
3. **Fallback par classe** (`registerWeaponTypesByClass`) :
   - `SwordItem` → `epicfight:sword` (en 1.21.1 le défaut est `bokken`)
   - `AxeItem` → `axe`, `PickaxeItem` → `pickaxe`, `ShovelItem` → `shovel`, `HoeItem` → `hoe`
   - `BowItem` → `bow`, `CrossbowItem` → `crossbow`, `ShieldItem` → `shield`, `ArmorItem` → `armor`, `MapItem` → `map`

Conséquence importante : **un item qui n'hérite d'aucune de ces classes (ex : `CastingItem`) n'obtient aucune capability EF** et reste vanilla. Inversement, un `SwordItem` aura toujours au moins le preset SWORD — il n'y a pas de mécanisme pour opt-out d'une capability tout en restant un `SwordItem`.

### Stratégie regex pour mods à grand catalogue

Quand un mod cible expose des dizaines d'armes suivant un pattern régulier (`<material>_<type>` : Simply Swords, Simply More…), écrire un JSON par item ne passe pas à l'échelle. On exploite alors le merge additif d'`ItemKeywordReloadListener.apply()` : plusieurs datapacks contribuant au **même** path `data/epicfight/capabilities/weapons/item_keyword/<type>.json` voient leurs listes `regexes` fusionnées via `regexMap.computeIfAbsent(...).addAll(...)`.

Conséquences pratiques :
- Nos fichiers `item_keyword/<type>.json` vivent obligatoirement sous le namespace `epicfight:` (le path-as-RL doit matcher un weapon type existant via `WeaponTypeReloadListener.get(rl)`).
- Les regexes EF par défaut ne sont **pas écrasées** ; les nôtres viennent en plus.
- On scope chaque regex au namespace du mod cible (ex : `simplyswords:[^_]+_cutlass`) pour éviter les cross-mod accidents.
- Le pattern `[^_]+_<type>` matche `<material>_<type>` exactement (un seul segment matériau sans underscore) ; il ne capture pas les uniques composites comme `magiscythe` (pas de séparateur) — ces uniques restent à mapper par JSON explicite.

Exception au principe "un sous-package par mod cible" : ces fichiers `item_keyword` sont **cross-cutting** (regexes de plusieurs mods cibles concaténées par EF weapon type). On les héberge sous `data/epicfight/capabilities/weapons/item_keyword/` à la racine des resources, séparés des sous-arbres `data/<targetmodid>/` qui restent dédiés aux JSONs explicites du mod cible.

### API Java alternative (cas avancés)

`yesman.epicfight.api.forgeevent.WeaponCapabilityPresetRegistryEvent` permet d'enregistrer un nouveau preset (nouveau type d'arme) programmatiquement. Utile uniquement si on veut créer un preset custom (animations dédiées). Inutile pour assigner un preset existant à une arme externe — le datapack suffit.

## Architecture du mod

```
com.payangar.epicfightcompat
├─ EpicFightCompat                        # Main class, dispatche les events EF
├─ compat
│  ├─ CompatModule                        # Interface contrat d'un module par mod
│  ├─ CompatRegistry                      # Liste les modules + active selon ModList
│  ├─ EpicFightAttributeHelper            # Réplique common/humanoid d'EF
│  ├─ EpicFightPatchHelper                # Wrappe la map brute d'EntityPatchRegistryEvent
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
4. **Pas de mixin gratuit.** On s'appuie sur les hooks officiels d'Epic Fight (datapack + `EntityAttributeModificationEvent` + éventuellement `EntityPatchRegistryEvent` / `PatchedRenderersEvent.Add`). Pas de mixin tant que ces hooks suffisent.
5. **Dépendances optional.** Dans `mods.toml`, tout mod cible est déclaré `mandatory = false` avec `ordering = "AFTER"` (Forge 1.20.1 utilise `mandatory`, pas `type`). Seul `epicfight` est `mandatory = true`.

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
7. **Déclarer la dépendance optionnelle** dans `src/main/resources/META-INF/mods.toml` + `gradle.properties` (version range) + `build.gradle` (`replaceProperties`).
   Si le module a besoin du mod cible à la compilation, l'ajouter en `modCompileOnly` + `modRuntimeOnly` (jamais `compileOnly` : les jars 1.20.1 sont en SRG et doivent passer par le remap de MDG legacyForge).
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

## Écarts avec la branche 1.21.1

Recensés pendant le portage ; à connaître avant de transposer un changement d'une branche à l'autre.

### Loader et build
- `net.neoforged.moddev.legacyforge` (même MDG 2.x, mode legacy) au lieu du plugin NeoForge, Java 17, Gradle 8.14.4 (Gradle 9 casse : `JvmVendorSpec.IBM_SEMERU` a disparu).
- `META-INF/mods.toml` (clé `mandatory`) au lieu de `neoforge.mods.toml` (clé `type`), `pack_format` 15.
- `@Mod` avec un constructeur `EpicFightCompat(FMLJavaModLoadingContext context)` ; les hooks passent par le mod bus Forge.
- **Access transformers en noms SRG** (`f_104212_` pour `ModelPart.cubes`, etc.), pas en noms Mojang.
- Forge 47.4.4 rétroporte `ResourceLocation.parse` / `fromNamespaceAndPath`, donc ces appels compilent tels quels.
- Dépendances toutes servies par le maven Modrinth. **Piège** : un numéro de version Modrinth peut exister pour plusieurs versions MC (It Takes a Pillage `1.0.3` résout vers la build 1.16.5) — dans ce cas, épingler l'**ID de version** Modrinth.

### API Epic Fight
| 1.21.1 | 1.20.1 |
|---|---|
| `EpicFightEventHooks.Registry.ENTITY_PATCH` | `api.forgeevent.EntityPatchRegistryEvent` (map brute, cf. `EpicFightPatchHelper`) |
| `RegisterPatchedRenderersEvent.AddEntity` | `api.client.forgeevent.PatchedRenderersEvent.Add` |
| `registry.entries.EpicFightAttributes` (Holder) | `world.entity.ai.attribute.EpicFightAttributes` (`RegistryObject`, `.get()`) |
| `registry.entries.EpicFightSounds` | `gameasset.EpicFightSounds` |
| Constructeurs de patch `XPatch(entity)` | constructeurs **sans argument** |
| `PartTransformer.triangluatePolygon` public | package-private → réimplémenté dans `ClayGolemMeshBaker.IndexCounter` |
| `LivingEntityPatch#isMainhandItemValid()` | inexistant (EF teste juste une stack non vide) |
| `RenderEngine.getInstance()` | `ClientEngine.getInstance().renderEngine` |

`PHumanoidRenderer`, `PatchedLayer`, `SkinnedMesh#draw`, `Meshes`, `AssetAccessor`, `animated_layers` et les trois systèmes datapack sont **identiques** entre les deux versions.

### Modules
- **ReArm** : pas de version 1.20.1 (mod 1.21.1+) → module et JSON absents de cette branche.
- **Supplementaries** : le Plunderer n'existe pas en 1.20-3.1.43 → module absent de cette branche.
- **Eternal Nether → Bygone Nether** : en 1.20.1 le mod est l'original izofar, mod ID `bygonenether`, package `com.izofar.bygonenether.*`. Le sous-package Java est `bygonenether`, le namespace datapack aussi, et les textures vivent sous d'autres chemins (`textures/entity/warped_enderman/`, `textures/entity/wither/`).
- **It Takes a Pillage** : la continuation Faboslav est Fabric-only en 1.20.1 ; on cible l'original izofar (`com.izofar.takesapillage.*`, même mod ID `takesapillage`). Ses renderers n'utilisent pas de `ModelLayerLocation` custom : Archer/Legioner rebakent `ModelLayers.EVOKER` / `ModelLayers.PILLAGER`, Skirmisher et ClayGolem passent par `XModel.createBodyLayer().bakeRoot()`.
- **Illager Invasion** : registre `fuzs.illagerinvasion.init.ModRegistry` (et non `ModEntityTypes`), accès `.get()` ; ses `RegistryReference` imposent **Puzzles Lib** sur le compile classpath.
- **Quark** : source sur la branche `origin/1.20` (`origin/1.20.1/xplat` ne peut pas être checkout sous Windows, un fichier de resources finit par une espace).
- **Simply More** : la 1.20.1 ajoute la famille `mimicry_<type>` reprenant les archétypes Simply Swords, absente en 1.21.1 → regexes `simplymore:` ajoutées dans les `item_keyword` correspondants.
- **Simply Swords** : `chompolotl` et `wraithfang` n'existent pas en 1.20.1 → JSON supprimés.
- **Iron's Spellbooks** : en 3.4.0.11, `boreal_blade`, `decrepit_scythe`, `hellrazor`, `legionnaire_flamberge` et `twilight_gale` n'existent pas encore → JSON supprimés.
- **Bygone Nether** : pas de `cutlass` en 1.20.1 → JSON supprimé.
