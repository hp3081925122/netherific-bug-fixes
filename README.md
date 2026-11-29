# Netherific Bug Fixes

Non-invasive bug-fix, anti-dupe, and compatibility patch mod for **Netherific** (`nourished_nether` / Phantasmic `0.2.5`, Minecraft 1.20.1 Forge).

## Highlights
- **Soul Forge & Anti-Dupe**: Fixes output-slot overwrite dupes, reversed Soul Quartz Block fuel math, Shift-click transfer validation (`MCR-61`), packet coordinate spoofing, and `stillValid` distance/dimension checks.
- **Necronium Tools & Death Protection**: Replaces fake Pickaxe-based Necronium Axe/Shovel/Hoe with genuine `AxeItem`/`ShovelItem`/`HoeItem` subclasses; fixes Totem hand-wiping/dupes, `<= 300` broken tool `-1` durability revival, `Unbreakable` destruction, and End-portal dupes.
- **Blocks, Maps & Worldgen**: Restores 27 block `MapColor`s, removes 83 hardcoded `PickaxeItem` harvest checks (`MCR-08`), fixes 20 lighting/occlusion defects, fixes Smooth Basalt blast resistance, fixes `Ghoulflower` 0% spawn survival on soul blocks, disables duplicate `AshSpawner2Feature` / broken `ecto_biome_modifier`, and protects the Nether bedrock roof (`y < 120`).
- **Gameplay, Effects & Items**: Fixes `Raw/Cooked Hoglin Meat` `getDestroySpeed -> 0.0F` (`MCR-62`), protects natural `NoGravity` entities & resets flight-kick timers during Stasis, stops Glowing Obsidian from burning `ItemEntity`s, fixes Enriched Soul Soil hoe tags & Fortune IV+, and repairs Strange Elixir rolls.
- **Datapacks & Localization**: 95 JSON block loot tables, 29 standard block/item tags, restored vanilla `minecraft:red_nether_bricks` recipe, fixed `strange_elixir_advancement` parent, and a `Pack.Position.TOP` built-in resource pack with full 153-key `en_us` / `zh_cn` translations.

See [扫描与修复记录.md](扫描与修复记录.md) for the complete 62-item MCreator audit log and dual-side verification report.

## Build
```bash
cd 1201-forge-netherificbugfix
./gradlew clean build
```
