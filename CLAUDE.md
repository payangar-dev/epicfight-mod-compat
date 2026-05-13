# Epic Fight Compat — Principes du projet

Mod NeoForge 1.21.1 qui rend des entités d'autres mods compatibles avec **Epic Fight** quand un mapping vers une entité vanilla déjà prise en charge par EF a du sens.

## Objectif

Pour chaque mod cible :
- Si une entité du mod ressemble fonctionnellement à une entité vanilla déjà patchée par Epic Fight (zombie, skeleton, piglin, etc.) → on la rattache au même patch via le système data-driven d'EF.
- Sinon (mob exotique, boss original, créature avec ses propres animations) → **on ne fait rien**. L'entité conserve son comportement et ses animations d'origine, hors Epic Fight. Forcer une compat foireuse est pire que pas de compat.

## Comment Epic Fight expose la compat (faits vérifiés)

Source : `~/Minecraft/mods/.sources/epic-fight/` branche `1.21.1`, version `21.16.4+`.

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

## Architecture du mod

```
io.fruggr.epicfightcompat
├─ EpicFightCompat                        # Main class, dispatche les events EF
├─ compat
│  ├─ CompatModule                        # Interface contrat d'un module par mod
│  ├─ CompatRegistry                      # Liste les modules + active selon ModList
│  ├─ EpicFightAttributeHelper            # Réplique common/humanoid d'EF
│  └─ <targetmodid>
│     └─ <TargetMod>Module                # Implémentation par mod cible
└─ resources
   └─ data/<targetmodid>/epicfight_mobpatch/*.json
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
2. **Inventaire** : lister les EntityTypes ajoutés (`<mod>EntityTypes.java` ou équivalent) et leur classe parente.
3. **Mapping** pour chaque entité :
   - Si elle hérite d'une entité vanilla déjà patchée par EF (cf. `CommonEntityPatchProvider#registerVanillaEntityPatches`) → preset.
   - Sinon → on ne fait rien pour cette entité.
4. **Créer le module Java** `compat/<targetmodid>/<TargetMod>Module.java` :
   - `requiredModId()` retourne le mod ID cible.
   - `registerAttributes(event)` appelle `EpicFightAttributeHelper.common(et, event)` ou `.humanoid(et, event)` pour chaque entité mappée. Le choix `common` vs `humanoid` dépend du preset : preset humanoïde (zombie, skeleton, piglin, vindicator, witch, drowned, husk, pillager, wither_skeleton, stray) → `humanoid` ; le reste → `common`.
5. **Créer les JSON** sous `data/<targetmodid>/epicfight_mobpatch/<entity_path>.json`.
6. **Référencer le module** dans `CompatRegistry.MODULES`.
7. **Déclarer la dépendance optionnelle** dans `src/main/resources/META-INF/neoforge.mods.toml`.
8. **Tester** en runtime : lancer le client avec EF + le mod cible, spawn une entité, vérifier que les animations EF s'appliquent et que les attributs (barre de stun, impact damage) fonctionnent.

## Conventions

- Code en anglais, documentation et commits en français.
- Les noms de classes de module suivent le pattern `<DisplayName>Module` (`VariantsAndVenturesModule`, `AlexsMobsModule`...).
- Les sous-packages utilisent le `modId` du mod cible en minuscules (`variantsandventures`, `alexsmobs`...).
- Aucun commentaire dans le code sauf si le "pourquoi" n'est pas évident (invariant subtil, workaround documenté).

## Points connus / à surveiller

- **Bruit de log si mod cible absent** : nos JSONs sont chargés inconditionnellement par le datapack du mod, donc EF logguera `Mob Patch Exception: No Entity named variantsandventures:gelid` quand V&V n'est pas installé. C'est un warning, pas une erreur — comportement informatif. À traiter si ça devient gênant.
- **Comportements vanilla préservés** : `MobPatch#selectGoalToRemove` ne supprime que `MeleeAttackGoal`, `RangedAttackGoal`, `AnimatedAttackGoal`, `TargetChasingGoal`. Les goals custom qui héritent directement de `Goal` (ex : `GelidSnowballRangedAttackGoal` chez V&V) survivent au patch EF. Bien pour préserver les capacités spéciales, mais peut produire des comportements composites parfois étranges.
