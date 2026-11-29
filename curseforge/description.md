**Netherific Bug Fixes** is a non-invasive bug-fix and compatibility addon for **Netherific** (Phantasmic / Nourished Nether), fixing dupes, broken tools, missing worldgen, map visibility, and server issues while preserving the original experience.

## What It Fixes
- **Soul Forge & Anti-Dupe**: Fixes output-slot overwrite dupes, stack overflows, reversed Soul Quartz Block fuel consumption, Shift-click transfer checks, container range validation, and packet spoofing.
- **Necronium Tools & Death Protection**: Replaces fake Pickaxe-based Necronium Axe/Shovel/Hoe with true tool classes, fixes Totem hand-wiping/dupes, stops broken tools reviving at `-1` durability, preserves `Unbreakable`, and prevents End-portal dupes.
- **Blocks, Maps & Worldgen**: Restores map colors for 27 blocks (Xaero & vanilla), removes hardcoded Pickaxe locks on 83 blocks for modded tools (Tetra, Tinkers', etc.), fixes lighting and Smooth Basalt blast resistance, fixes Ghoulflowers failing to spawn, and stops Basalt Ash Spawners breaking the Nether Bedrock roof.
- **Gameplay & Effects**: Fixes Hoglin Meat blocking block breaking while held, protects natural zero-gravity entities from Stasis and prevents flight-kick disconnects, stops Glowing Obsidian from burning dropped items, and fixes Enriched Soul Soil Fortune IV+ and Strange Elixir.
- **Loot, Recipes & Translations**: Migrates 95 blocks to JSON loot tables, restores the overwritten vanilla Red Nether Bricks recipe, adds 29 standard tags, fixes the Strange Elixir advancement, and includes full `en_us` / `zh_cn` localization.

Configurable in `netherificbugfix-common.toml` and `netherificbugfix-client.toml`.  
Source Code: https://github.com/hp3081925122/netherific-bug-fixes

---

**Netherific Bug Fixes（丰饶下界漏洞修复）** 是面向 **丰饶下界（Netherific / Phantasmic）** 的非侵入式漏洞修复补丁模组，在保留原模组玩法的前提下修复高危漏洞与兼容性缺陷。

## 修复内容
- **灵魂熔炉与防刷物**：修复产出槽覆写刷物、堆叠越界、灵魂石英块燃料扣减倒置与无法入槽，补全 Shift 快捷移物、交互距离校验与网络包防伪造。
- **死灵工具与防掉落**：将误继承镐类的死灵斧/锹/锄修复为对应真工具，修复图腾清空另一只手或刷物、碎裂工具复活变 `-1` 耐久、损毁 `Unbreakable` 与过末地门复制。
- **方块、地图与生成**：补齐 27 个方块地图色（Xaero/原版），移除 83 个方块的硬编码镐限制以兼容匠魂/Tetra 等工具，修复透光、平滑玄武岩抗爆与鬼魂花 0% 生成率，并阻止灰烬生成器击穿下界基岩顶。
- **玩法与效果**：修复手持疣猪兽肉无法挖碎方块，修复静滞清除天然无重力与飞行检测踢线，阻止发光黑曜石烧毁掉落物，修复富集灵魂土时运 IV+ 与奇异灵药。
- **战利品、配方与汉化**：95 个方块迁回 JSON 战利品表，恢复原版红下界砖配方，补全 29 个标准标签与断链进度，内置完整中英文（`en_us` / `zh_cn`）本地化。

可在 `netherificbugfix-common.toml` 与 `netherificbugfix-client.toml` 中独立开关。  
源码仓库：https://github.com/hp3081925122/netherific-bug-fixes
