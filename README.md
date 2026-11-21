# GearSets

Standalone Paper 26.2 plugin for Java 25. A set is active only when the helmet, chestplate, leggings
and boots slots all contain items with the same `gearsets:set` tag, the matching `gearsets:piece`
slot tag (head/chest/legs/feet), and the material configured for that slot. Lore, names and dye do
not count.

## Commands

`/gearsets info [set]` is available to everyone; every other subcommand requires `gearsets.admin`,
granted to operators by default.

- `/gearsets info [set]` — show each configured set's name and full bonus list in chat (`set` limits
  it to one set).
- `/gearsets give <player> <set> [all|head|chest|legs|feet]` — give an online player a tagged set
  (default `all`) or one piece. If the inventory is full, overflow drops at the player and the
  sender is told how many pieces dropped.
- `/gearsets list` — list loaded set IDs and combat bonuses.
- `/gearsets reload` — reload `sets.yml` and re-evaluate online players.
- `/gearsets debug` — show your four armour slots, their tags and the directly detected set.

## Configuration

The plugin creates `plugins/GearSets/sets.yml` with six presets. The two new sets are:

- **Grinder** (`grinder`, copper orange `#F07824`): +25% damage against mobs, double dropped mob XP and
  double eligible common loot. The reward bonuses require a kill credited directly to the wearer and
  work on spawner mobs too; automated kills that no player credits are excluded. Only selected plain
  vanilla loot is doubled;
  rare and metadata-customised items are not. Plain plugin rewards identical to vanilla drops
  cannot be distinguished.
- **Ranger** (`ranger`, forest green `#4E9B40`): +30% damage with arrows fired from a bow (not a
  crossbow), 5% less damage from entity hits, and Speed IV. For arrows, the set must be worn when
  the shot hits. Environmental damage is unaffected.

Existing installations keep their own `sets.yml`. Copy the `grinder:` and `ranger:` entries from the
[bundled configuration](src/main/resources/sets.yml) into the existing `sets:` section and run
`/gearsets reload` on the updated plugin.

- `sets.<id>.name`: display name. Use the ID in commands.
- `pieces`: exactly four entries with `slot`, `material` and optional `name`. The material must be
  valid for its slot.
- `effects.damage-dealt`, `effects.damage-taken`, `effects.knockback`: percentage points, not
  fractions (`15` means 15%). Dealt and taken compose multiplicatively for PvP hits. Cancelled hits
  are ignored; a player projectile uses its shooter.
- `effects.mob-damage-dealt` and `effects.bow-damage-dealt`: extra damage percentages for qualifying hits.
- `effects.mob-xp-multiplier` and `effects.mob-drops-multiplier`: multipliers for eligible mob rewards.
- `effects.potion-effects`: optional `TYPE:level` list such as `"SPEED:1"`.
- `display.color`: quoted hex colour for the aura, item name and leather tint.
- `display.particles`: `enabled` (default `true`), `type` (`DUST`), `count` (`8`) and
  `interval-ticks` (`10`, minimum 10; the periodic task runs every 10 ticks). DUST uses the set's
  exact hex.
- `display.leather-tint` (default `false`) and `display.item-name-color` (default `true`).

Malformed entries are logged and skipped. Reload keeps the previous configuration if the file
cannot be loaded or every listed set is invalid. Use `sets: {}` to clear all sets.

Set pieces keep their configured leather material, so set tints still work, but their vanilla leather
armor values are replaced at issue time with a netherite-plus baseline: armor 4/9/7/4, toughness 4,
knockback resistance 0.15, and durability 480/680/640/560 for head/chest/legs/feet. Durability is
real and finite — pieces are not unbreakable. These stats are fixed in code, not configurable, and
are not affected by `sets.yml`.

Newly issued pieces show a set-colored, bold-named tooltip listing their configured full-set
bonuses. Changing `sets.yml` requires reissuing pieces for tooltips and colors; the stats above
apply only to pieces issued by this plugin version, so upgrade the jar and reissue.

## PvP and CrazyEnchantments

Damage and knockback listeners run at `HIGHEST`; cancelled hits are ignored. CrazyEnchantments also
registers `HIGHEST` damage handlers and maintains its own outgoing-damage budget. GearSets does not
patch CE or use `MONITOR`; its percentage is a separate step on the event's current damage. Which
plugin runs first at the same priority depends on registration order, so the combined live result
cannot be proven by unit tests.

## Potion pulse timing and ownership

Set potions are not infinite. Each pulse lasts 6 seconds (120 ticks) and is refreshed every 2
seconds while the set stays complete. Removing the set stops refreshes, so the last pulse expires
naturally; GearSets never removes a potion on unequip. A stronger effect is never overwritten. An
equal-amplifier external effect is left alone unless GearSets previously applied that type at that
amplifier and it is still inside the 6-second pulse window. Paper does not expose an effect's
source, so an external equal-amplifier effect shorter than 6 seconds can be mistaken for ours.
Milk and other external removals simply let the next pulse reapply. There is no scoreboard glow;
it is intentionally omitted to avoid team conflicts.

## Build and local validation

Requires Java 25. From this directory:

```powershell
.\gradlew.bat --no-daemon test
.\gradlew.bat --no-daemon clean build
```

The jar is written to `build/libs/`. Unit tests cover set resolution (full, partial, mixed, wrong
slot tags), damage maths, potion-pulse ownership decisions and config validation/reload. There is
no live-server test: aura visuals, event ordering with other plugins, and Paper runtime API
behaviour still need a server smoke test.

Smoke steps: install the jar on the Paper/Sakura 26.2 test server, run `/gearsets give <you> yeti`,
confirm four coloured leather pieces with bold names and the DUST aura, and hover one piece: the
tooltip must read `+4 Armor` (not `+5`, which would mean the leather base stacked) plus
`+4 Armor Toughness` and durability 480. Wearing the full set must total 24 armour points, and a
piece must break after its durability runs out. Then verify one PvP hit in each direction against
a second player, test Phantom's Speed pulse and its expiry after unequipping one piece, then
`/gearsets reload` and `/gearsets debug`. Do not deploy from this workspace.
