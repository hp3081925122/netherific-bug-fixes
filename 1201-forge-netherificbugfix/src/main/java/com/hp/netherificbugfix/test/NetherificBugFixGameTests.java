package com.hp.netherificbugfix.test;

import com.hp.netherificbugfix.NetherificBugFixMod;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.mcreator.nourishednether.NourishedNetherMod;
import net.mcreator.nourishednether.block.entity.TransmutationTableBlockEntity;
import net.mcreator.nourishednether.init.NourishedNetherModBlocks;
import net.mcreator.nourishednether.init.NourishedNetherModItems;
import net.mcreator.nourishednether.init.NourishedNetherModMobEffects;
import net.mcreator.nourishednether.network.NourishedNetherModVariables;
import net.mcreator.nourishednether.network.TransmutationTableGuiButtonMessage;
import net.mcreator.nourishednether.procedures.AshSpawnerAdditionalGenerationConditionProcedure;
import net.mcreator.nourishednether.procedures.BasaltAshSpawnerBlockAddedProcedure;
import net.mcreator.nourishednether.procedures.NecroniumSwordToolInHandTickProcedure;
import net.mcreator.nourishednether.procedures.RakeEnrichedSoulSoilProcedure;
import net.mcreator.nourishednether.procedures.RespawnWithNecroProcedure;
import net.mcreator.nourishednether.procedures.SaveNecroOnDeathProcedure;
import net.mcreator.nourishednether.procedures.StrangeElixirPlayerFinishesUsingItemProcedure;
import net.mcreator.nourishednether.world.inventory.TransmutationTableGuiMenu;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.IntTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Netherific Bug Fixes 服务端自动化 GameTest 回归测试套件（共 10 项）。
 */
@GameTestHolder(NetherificBugFixMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NetherificBugFixGameTests {
    private NetherificBugFixGameTests() {
    }

    /**
     * 测试 1：执行 Mixin 运行期全量审计，确保所有服务端 Mixin 均正常织入且零错误。
     */
    @GameTest(template = "empty")
    public static void mixinEnvironmentAudit(GameTestHelper helper) {
        try {
            MixinEnvironment.getCurrentEnvironment().audit();
        } catch (Throwable t) {
            helper.fail("Mixin 全量审计失败: " + t.getMessage());
            return;
        }
        helper.succeed();
    }

    /**
     * 测试 2：验证 workQueue 零刻任务不泄漏、异常隔离，以及玩家变量 readNBT 对 null 与非法标签的安全防御。
     */
    @GameTest(template = "empty")
    public static void workQueueAndVariablesHardening(GameTestHelper helper) {
        // 验证 readNBT 对 null 与非 CompoundTag 均不抛异常
        NourishedNetherModVariables.PlayerVariables vars = new NourishedNetherModVariables.PlayerVariables();
        try {
            vars.readNBT(null);
            vars.readNBT(IntTag.valueOf(42));
        } catch (Throwable t) {
            helper.fail("PlayerVariables.readNBT 对非法输入未做防御: " + t.getMessage());
            return;
        }
        helper.assertTrue(vars.necronomichand.isEmpty(), "readNBT(null) 后 necronomichand 应保持为空");
        helper.assertFalse(vars.postmortem, "readNBT(null) 后 postmortem 应保持为 false");

        // 验证 0 刻队列任务与同刻异常隔离
        AtomicBoolean ranZeroTick = new AtomicBoolean(false);
        AtomicBoolean ranAfterException = new AtomicBoolean(false);

        NourishedNetherMod.queueServerWork(0, () -> ranZeroTick.set(true));
        NourishedNetherMod.queueServerWork(1, () -> {
            throw new RuntimeException("netherificbugfix_gametest_expected_exception");
        });
        NourishedNetherMod.queueServerWork(1, () -> ranAfterException.set(true));

        helper.runAfterDelay(5, () -> {
            helper.assertTrue(ranZeroTick.get(), "tick=0 的延迟任务应当被执行而不永久泄漏");
            helper.assertTrue(ranAfterException.get(), "前一个延迟任务抛异常不应中断后续同刻队列任务");
            helper.succeed();
        });
    }

    /**
     * 测试 3：验证死灵斧/锹/锄真工具父类、死灵锄耐久 956、全套工具铁砧修复、疣猪兽肉挖掘速度、幽灵猪排不留存及下界合金碎片块防火。
     */
    @GameTest(template = "empty")
    public static void necroniumTrueToolsDurabilityAndRepair(GameTestHelper helper) {
        Item axe = NourishedNetherModItems.NECRONIUM_AXE.get();
        Item shovel = NourishedNetherModItems.NECRONIUM_SHOVEL.get();
        Item hoe = NourishedNetherModItems.NECRONIUM_HOE.get();
        Item pickaxe = NourishedNetherModItems.NECRONIUM_PICKAXE.get();
        Item sword = NourishedNetherModItems.NECRONIUM_SWORD.get();

        helper.assertTrue(axe instanceof AxeItem, "死灵斧应继承 AxeItem");
        helper.assertTrue(shovel instanceof ShovelItem, "死灵锹应继承 ShovelItem");
        helper.assertTrue(hoe instanceof HoeItem, "死灵锄应继承 HoeItem");
        helper.assertTrue(hoe.getMaxDamage() == 956, "死灵锄最大耐久应为 956，实际为 " + hoe.getMaxDamage());

        ItemStack repairIngot = new ItemStack(NourishedNetherModItems.NECRONIUM_INGOT.get());
        Item[] allTools = {sword, pickaxe, axe, shovel, hoe};
        for (Item tool : allTools) {
            helper.assertTrue(
                    tool.isValidRepairItem(new ItemStack(tool), repairIngot),
                    "死灵工具应支持使用死灵金属锭在铁砧修复: " + tool
            );
        }

        Item rawHoglin = NourishedNetherModItems.RAW_HOGLIN.get();
        Item cookedHoglin = NourishedNetherModItems.COOKED_HOGLIN.get();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        helper.assertTrue(
                Float.compare(rawHoglin.getDestroySpeed(new ItemStack(rawHoglin), dirt), 1.0F) == 0,
                "生疣猪兽肉基础挖掘速度应为 1.0F"
        );
        helper.assertTrue(
                Float.compare(cookedHoglin.getDestroySpeed(new ItemStack(cookedHoglin), dirt), 1.0F) == 0,
                "熟疣猪兽肉基础挖掘速度应为 1.0F"
        );

        Item polterpork = NourishedNetherModItems.POLTERPORK.get();
        helper.assertFalse(polterpork.hasCraftingRemainingItem(), "幽灵猪排不应保留为合成剩余物品");
        helper.assertFalse(
                polterpork.hasCraftingRemainingItem(new ItemStack(polterpork)),
                "幽灵猪排 ItemStack 不应存在合成剩余物品"
        );

        helper.assertTrue(
                NourishedNetherModItems.NETHERITE_SCRAP_BLOCK.get().isFireResistant(),
                "下界合金碎片块物品应具备防火属性"
        );
        helper.succeed();
    }

    /**
     * 测试 4：验证灵魂熔炉燃料槽接受灵魂石英块、拦截跨物品覆写刷物、准确燃料扣除（4 / 1）、stillValid 距离与方块校验及漏斗自动化槽位规则。
     */
    @GameTest(template = "empty")
    public static void soulForgeAntiDupeFuelAndSecurity(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relPos = new BlockPos(2, 1, 2);
        BlockPos absPos = helper.absolutePos(relPos);
        helper.setBlock(relPos, NourishedNetherModBlocks.SOUL_FORGE.get());

        if (!(level.getBlockEntity(absPos) instanceof TransmutationTableBlockEntity be)) {
            helper.fail("灵魂熔炉方块实体未创建");
            return;
        }

        // 1. 校验方块实体漏斗输入/输出规则
        helper.assertTrue(
                be.canPlaceItem(0, new ItemStack(NourishedNetherModItems.SOUL_QUARTZ.get())),
                "灵魂熔炉燃料槽 0 应允许放入灵魂石英"
        );
        helper.assertTrue(
                be.canPlaceItem(0, new ItemStack(NourishedNetherModBlocks.SOUL_QUARTZ_BLOCK.get())),
                "灵魂熔炉燃料槽 0 应允许放入灵魂石英块"
        );
        helper.assertFalse(
                be.canPlaceItem(0, new ItemStack(Items.COBBLESTONE)),
                "灵魂熔炉燃料槽 0 应拒绝非燃料物品"
        );
        helper.assertFalse(
                be.canPlaceItem(2, new ItemStack(Items.GOLD_INGOT)),
                "灵魂熔炉输出槽 2 应拒绝漏斗塞入物品"
        );
        helper.assertTrue(
                be.canTakeItemThroughFace(2, new ItemStack(NourishedNetherModItems.NECRONIUM_INGOT.get()), Direction.DOWN),
                "灵魂熔炉输出槽 2 应允许漏斗抽出成品"
        );
        helper.assertFalse(
                be.canTakeItemThroughFace(0, new ItemStack(NourishedNetherModItems.SOUL_QUARTZ.get()), Direction.DOWN),
                "灵魂熔炉燃料槽 0 应禁止漏斗抽走燃料"
        );
        helper.assertFalse(
                be.canTakeItemThroughFace(1, new ItemStack(Items.GOLD_INGOT), Direction.DOWN),
                "灵魂熔炉原料槽 1 应禁止漏斗抽走未炼成原料"
        );

        // 2. 打开菜单并校验槽位与 stillValid
        ServerPlayer player = createTestServerPlayer(helper.getLevel());
        player.setPos(absPos.getX() + 0.5D, absPos.getY() + 1.0D, absPos.getZ() + 0.5D);
        TransmutationTableGuiMenu menu = (TransmutationTableGuiMenu) be.createMenu(1, player.getInventory());
        player.containerMenu = menu;

        Slot slot0 = menu.get().get(0);
        Slot slot1 = menu.get().get(1);
        Slot slot2 = menu.get().get(2);

        helper.assertTrue(
                slot0.mayPlace(new ItemStack(NourishedNetherModBlocks.SOUL_QUARTZ_BLOCK.get())),
                "灵魂熔炉容器槽位 0 应允许放入灵魂石英块"
        );
        helper.assertTrue(menu.stillValid(player), "玩家靠近完整灵魂熔炉时 stillValid 应为 true");

        player.setPos(absPos.getX() + 100.5D, absPos.getY() + 1.0D, absPos.getZ() + 0.5D);
        helper.assertFalse(menu.stillValid(player), "玩家远离灵魂熔炉后 stillValid 应返回 false");
        player.setPos(absPos.getX() + 0.5D, absPos.getY() + 1.0D, absPos.getZ() + 0.5D);

        // 3. 拦截跨物品覆写刷物漏洞（输出槽残留 63 灵魂沙 + 1 金锭不得变成 64 死灵金属锭）
        slot0.set(new ItemStack(NourishedNetherModItems.SOUL_QUARTZ.get(), 4));
        slot1.set(new ItemStack(Items.GOLD_INGOT, 1));
        slot2.set(new ItemStack(Blocks.SOUL_SAND, 63));
        TransmutationTableGuiButtonMessage.handleButtonAction(player, 0, absPos.getX(), absPos.getY(), absPos.getZ());

        helper.assertTrue(
                slot2.getItem().is(Blocks.SOUL_SAND.asItem()) && slot2.getItem().getCount() == 63,
                "输出槽已有不同物品时必须拒绝炼成，不得覆写刷物"
        );
        helper.assertTrue(
                slot1.getItem().is(Items.GOLD_INGOT) && slot1.getItem().getCount() == 1,
                "跨物品拦截后原料槽不应被扣除"
        );
        helper.assertTrue(
                slot0.getItem().is(NourishedNetherModItems.SOUL_QUARTZ.get()) && slot0.getItem().getCount() == 4,
                "跨物品拦截后燃料槽不应被扣除"
        );

        // 4. 校验伪造坐标发包被安全拒绝
        slot2.set(ItemStack.EMPTY);
        TransmutationTableGuiButtonMessage.handleButtonAction(player, 0, absPos.getX() + 40, absPos.getY(), absPos.getZ());
        helper.assertTrue(slot2.getItem().isEmpty(), "坐标与打开菜单不一致的按钮发包必须被服务端拒绝");

        // 5. 校验灵魂石英精确按 del=4 扣除（8 灵魂石英 + 3 金锭 -> 2 死灵金属锭，剩 1 金锭与 0 石英）
        slot0.set(new ItemStack(NourishedNetherModItems.SOUL_QUARTZ.get(), 8));
        slot1.set(new ItemStack(Items.GOLD_INGOT, 3));
        slot2.set(ItemStack.EMPTY);
        TransmutationTableGuiButtonMessage.handleButtonAction(player, 0, absPos.getX(), absPos.getY(), absPos.getZ());

        helper.assertTrue(
                slot2.getItem().is(NourishedNetherModItems.NECRONIUM_INGOT.get()) && slot2.getItem().getCount() == 2,
                "8 灵魂石英 + 3 金锭应准确产出 2 死灵金属锭，实际为 " + slot2.getItem()
        );
        helper.assertTrue(
                slot1.getItem().is(Items.GOLD_INGOT) && slot1.getItem().getCount() == 1,
                "8 灵魂石英 + 3 金锭炼成后应剩余 1 金锭，实际为 " + slot1.getItem()
        );
        helper.assertTrue(slot0.getItem().isEmpty(), "8 灵魂石英应全部消耗完毕");

        // 6. 校验灵魂石英块精确按 del=1 扣除（2 灵魂石英块 + 5 沙子 -> 2 灵魂沙，剩 3 沙子与 0 块）
        slot0.set(new ItemStack(NourishedNetherModBlocks.SOUL_QUARTZ_BLOCK.get(), 2));
        slot1.set(new ItemStack(Blocks.SAND, 5));
        slot2.set(ItemStack.EMPTY);
        TransmutationTableGuiButtonMessage.handleButtonAction(player, 0, absPos.getX(), absPos.getY(), absPos.getZ());

        helper.assertTrue(
                slot2.getItem().is(Blocks.SOUL_SAND.asItem()) && slot2.getItem().getCount() == 2,
                "2 灵魂石英块 + 5 沙子应准确产出 2 灵魂沙，实际为 " + slot2.getItem()
        );
        helper.assertTrue(
                slot1.getItem().is(Blocks.SAND.asItem()) && slot1.getItem().getCount() == 3,
                "2 灵魂石英块 + 5 沙子炼成后应剩余 3 沙子，实际为 " + slot1.getItem()
        );
        helper.assertTrue(slot0.getItem().isEmpty(), "2 灵魂石英块应全部消耗完毕");

        // 7. 破坏灵魂熔炉后 stillValid 必须返回 false
        helper.setBlock(relPos, Blocks.AIR);
        helper.assertFalse(menu.stillValid(player), "灵魂熔炉被破坏后 stillValid 应返回 false");
        player.containerMenu = player.inventoryMenu;
        helper.succeed();
    }

    /**
     * 测试 5：验证死后图腾消耗持有手而非另一只手、死灵工具碎裂不复活为 -1 耐久、Unbreakable 保留、假人不吞工具及手持无 NBT 污染。
     */
    @GameTest(template = "empty")
    public static void saveAndRespawnNecroniumAndTotemFixes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = createTestServerPlayer(helper.getLevel());
        NourishedNetherModVariables.PlayerVariables vars = player
                .getCapability(NourishedNetherModVariables.PLAYER_VARIABLES_CAPABILITY, null)
                .orElse(null);
        helper.assertTrue(vars != null, "测试服务端玩家应挂载 PLAYER_VARIABLES_CAPABILITY");
        if (vars == null) {
            return;
        }

        // 1. 主手持死后图腾、副手持钻石剑 -> 仅消耗主手图腾，副手钻石剑完好保留
        player.getInventory().clearContent();
        vars.postmortem = false;
        vars.necronomichand = ItemStack.EMPTY;
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NourishedNetherModItems.TOTEM_OF_POST_MORTEM.get()));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.DIAMOND_SWORD));
        MinecraftForge.EVENT_BUS.post(new LivingDeathEvent(player, level.damageSources().generic()));

        helper.assertTrue(player.getMainHandItem().isEmpty(), "主手持死后图腾死亡时应消耗主手图腾");
        helper.assertTrue(player.getOffhandItem().is(Items.DIAMOND_SWORD), "主手持死后图腾死亡时不得删除副手装备");
        helper.assertTrue(vars.postmortem, "死亡消耗死后图腾后应标记 postmortem=true");

        // 2. 副手持死后图腾、主手持钻石镐 -> 仅消耗副手图腾，主手钻石镐完好保留
        player.getInventory().clearContent();
        vars.postmortem = false;
        vars.necronomichand = ItemStack.EMPTY;
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(NourishedNetherModItems.TOTEM_OF_POST_MORTEM.get()));
        MinecraftForge.EVENT_BUS.post(new LivingDeathEvent(player, level.damageSources().generic()));

        helper.assertTrue(player.getOffhandItem().isEmpty(), "副手持死后图腾死亡时应消耗副手图腾");
        helper.assertTrue(player.getMainHandItem().is(Items.DIAMOND_PICKAXE), "副手持死后图腾死亡时不得删除主手装备");
        helper.assertTrue(vars.postmortem, "副手死亡消耗死后图腾后应标记 postmortem=true");

        // 3. 剩余耐久 <= 300 的死灵剑重生扣减 300 耐久后应彻底碎裂，不得以 -1 耐久复活
        player.getInventory().clearContent();
        vars.postmortem = false;
        ItemStack nearlyBrokenSword = new ItemStack(NourishedNetherModItems.NECRONIUM_SWORD.get());
        nearlyBrokenSword.setDamageValue(nearlyBrokenSword.getMaxDamage() - 100);
        vars.necronomichand = nearlyBrokenSword;
        RespawnWithNecroProcedure.onPlayerRespawned(new PlayerEvent.PlayerRespawnEvent(player, false));

        boolean foundBrokenRevived = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(NourishedNetherModItems.NECRONIUM_SWORD.get())) {
                foundBrokenRevived = true;
                break;
            }
        }
        helper.assertFalse(foundBrokenRevived, "剩余耐久不足 300 的死灵工具重生后应当碎裂消失，不得复活为负耐久");
        helper.assertTrue(vars.necronomichand.isEmpty(), "重生处理完成后 necronomichand 缓存应清空");

        // 4. 带有 Unbreakable:1b 的死灵剑重生后必须保留无损与 Unbreakable 标签
        player.getInventory().clearContent();
        vars.postmortem = false;
        ItemStack unbreakableSword = new ItemStack(NourishedNetherModItems.NECRONIUM_SWORD.get());
        unbreakableSword.getOrCreateTag().putBoolean("Unbreakable", true);
        vars.necronomichand = unbreakableSword;
        RespawnWithNecroProcedure.onPlayerRespawned(new PlayerEvent.PlayerRespawnEvent(player, false));

        ItemStack returnedUnbreakable = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(NourishedNetherModItems.NECRONIUM_SWORD.get())) {
                returnedUnbreakable = st;
                break;
            }
        }
        helper.assertFalse(returnedUnbreakable.isEmpty(), "带 Unbreakable 的死灵工具重生后应正常返还");
        helper.assertTrue(
                returnedUnbreakable.getDamageValue() == 0,
                "带 Unbreakable 的死灵工具重生后损伤值应仍为 0，实际为 " + returnedUnbreakable.getDamageValue()
        );
        helper.assertTrue(
                returnedUnbreakable.hasTag() && returnedUnbreakable.getTag().getBoolean("Unbreakable"),
                "带 Unbreakable 的死灵工具重生后必须保留 Unbreakable 标签"
        );

        // 5. FakePlayer 死亡不应吞掉手中的死灵工具
        FakePlayer fakePlayer = FakePlayerFactory.getMinecraft(level);
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NourishedNetherModItems.NECRONIUM_PICKAXE.get()));
        MinecraftForge.EVENT_BUS.post(new LivingDeathEvent(fakePlayer, level.damageSources().generic()));
        helper.assertTrue(
                fakePlayer.getMainHandItem().is(NourishedNetherModItems.NECRONIUM_PICKAXE.get()),
                "FakePlayer 触发死亡事件时不应清空其手持死灵工具"
        );
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

        // 6. 验证手持 tick 只读检查 slain 不调用 getOrCreateTag() 污染空 NBT（同时覆盖无标签栈与全新死灵剑）
        ItemStack taglessProbe = new ItemStack(Items.STICK);
        helper.assertFalse(taglessProbe.hasTag(), "无标签测试物品初始不应带有 NBT");
        NecroniumSwordToolInHandTickProcedure.execute(player, taglessProbe);
        helper.assertFalse(taglessProbe.hasTag(), "手持 tick 只读检查 slain 不得向无标签物品写入空 NBT");

        ItemStack freshSword = new ItemStack(NourishedNetherModItems.NECRONIUM_SWORD.get());
        NecroniumSwordToolInHandTickProcedure.execute(player, freshSword);
        helper.assertFalse(
                freshSword.hasTag() && freshSword.getTag().contains("slain"),
                "全新死灵剑触发手持 tick 不得凭空写入 slain NBT 键"
        );

        helper.succeed();
    }

    /**
     * 测试 6：验证 26 个修复方块的非 NONE 地图色、占位块保留 NONE、雕纹诡异砖蓝色、光照修复、平滑玄武岩防爆及鬼魂花下界存活。
     */
    @GameTest(template = "empty")
    public static void blockMapColorsLightingAndGhoulflowerSurvival(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos absPos = helper.absolutePos(new BlockPos(2, 2, 2));

        // 1. 全部 26 个缺失地图色的可见方块均应具备非 NONE 地图色
        List<RegistryObject<Block>> fixedMapColorBlocks = List.of(
                NourishedNetherModBlocks.ASH,
                NourishedNetherModBlocks.CRACKED_QUARTZ_BRICKS,
                NourishedNetherModBlocks.CRACKED_SMOOTH_BASALT_BRICKS,
                NourishedNetherModBlocks.CRACKED_SOUL_QUARTZ_BRICKS,
                NourishedNetherModBlocks.ECTOPLASM_BLOCK,
                NourishedNetherModBlocks.ECTOPLASM_BLOCK_ACTIVE,
                NourishedNetherModBlocks.RICH_SOUL_SLUDGE,
                NourishedNetherModBlocks.NECRONIUM_BLOCK,
                NourishedNetherModBlocks.NETHERRACK_SLAB,
                NourishedNetherModBlocks.NETHERRACK_STAIRS,
                NourishedNetherModBlocks.NETHERRACK_WALL,
                NourishedNetherModBlocks.NETHER_REACTOR_CORE,
                NourishedNetherModBlocks.NETHER_REACTOR_ROD,
                NourishedNetherModBlocks.QUARTZ_BRICK_SLAB,
                NourishedNetherModBlocks.QUARTZ_BRICK_STAIRS,
                NourishedNetherModBlocks.QUARTZ_BRICK_WALL,
                NourishedNetherModBlocks.QUARTZ_WALL,
                NourishedNetherModBlocks.SMOOTH_BASALT_BRICKS,
                NourishedNetherModBlocks.SMOOTH_BASALT_BRICK_SLAB,
                NourishedNetherModBlocks.SMOOTH_BASALT_BRICK_STAIRS,
                NourishedNetherModBlocks.SMOOTH_BASALT_BRICK_WALL,
                NourishedNetherModBlocks.SMOOTH_QUARTZ_WALL,
                NourishedNetherModBlocks.SOUL_SLUDGE,
                NourishedNetherModBlocks.SOUL_FORGE,
                NourishedNetherModBlocks.WARPED_BRICK_STAIRS,
                NourishedNetherModBlocks.WITHER_BONE_BLOCK
        );
        for (RegistryObject<Block> reg : fixedMapColorBlocks) {
            MapColor color = reg.get().defaultBlockState().getMapColor(level, absPos);
            helper.assertTrue(color != MapColor.NONE, "可见方块地图色不得为 MapColor.NONE: " + reg.getId());
        }

        // 2. 不可见技术占位方块保持 MapColor.NONE，雕纹诡异下界砖为 COLOR_BLUE
        helper.assertTrue(
                NourishedNetherModBlocks.BASALT_ASH_SPAWNER.get().defaultBlockState().getMapColor(level, absPos) == MapColor.NONE,
                "basalt_ash_spawner 不可见占位块应保持 MapColor.NONE"
        );
        helper.assertTrue(
                NourishedNetherModBlocks.CHISELED_WARPED_NETHER_BRICKS.get().defaultBlockState().getMapColor(level, absPos) == MapColor.COLOR_BLUE,
                "chiseled_warped_nether_bricks 地图色应修正为 MapColor.COLOR_BLUE"
        );

        // 3. 光照阻挡与透光修正
        BlockState crackedQuartz = NourishedNetherModBlocks.CRACKED_QUARTZ_BRICKS.get().defaultBlockState();
        BlockState crackedSoulQuartz = NourishedNetherModBlocks.CRACKED_SOUL_QUARTZ_BRICKS.get().defaultBlockState();
        helper.assertTrue(crackedQuartz.getLightBlock(level, absPos) == 15, "裂纹石英砖应阻挡全部光照 (15)");
        helper.assertFalse(crackedQuartz.propagatesSkylightDown(level, absPos), "裂纹石英砖不应向下透射天空光");
        helper.assertTrue(crackedSoulQuartz.getLightBlock(level, absPos) == 15, "裂纹灵魂石英砖应阻挡全部光照 (15)");
        helper.assertFalse(crackedSoulQuartz.propagatesSkylightDown(level, absPos), "裂纹灵魂石英砖不应向下透射天空光");
        helper.assertTrue(
                NourishedNetherModBlocks.ECTOPLASM_BLOCK.get().defaultBlockState().getLightBlock(level, absPos) == 0,
                "半透明灵质块 getLightBlock 应为 0"
        );

        // 4. 平滑玄武岩台阶/楼梯/墙爆炸抗性应修正为 4.2F
        helper.assertTrue(
                Math.abs(NourishedNetherModBlocks.SMOOTH_BASALT_SLAB.get().getExplosionResistance() - 4.2F) < 1.0E-4F,
                "smooth_basalt_slab 防爆值应为 4.2F"
        );
        helper.assertTrue(
                Math.abs(NourishedNetherModBlocks.SMOOTH_BASALT_STAIRS.get().getExplosionResistance() - 4.2F) < 1.0E-4F,
                "smooth_basalt_stairs 防爆值应为 4.2F"
        );
        helper.assertTrue(
                Math.abs(NourishedNetherModBlocks.SMOOTH_BASALT_WALL.get().getExplosionResistance() - 4.2F) < 1.0E-4F,
                "smooth_basalt_wall 防爆值应为 4.2F"
        );

        // 5. 鬼魂花应可在灵魂沙、灵魂土与灵魂淤泥上存活
        BlockPos relSoil = new BlockPos(2, 1, 2);
        BlockPos absFlower = helper.absolutePos(new BlockPos(2, 2, 2));
        BlockState flowerState = NourishedNetherModBlocks.GHOULFLOWER.get().defaultBlockState();

        helper.setBlock(relSoil, Blocks.SOUL_SAND);
        helper.assertTrue(flowerState.canSurvive(level, absFlower), "鬼魂花应能在灵魂沙上存活");

        helper.setBlock(relSoil, Blocks.SOUL_SOIL);
        helper.assertTrue(flowerState.canSurvive(level, absFlower), "鬼魂花应能在灵魂土上存活");

        helper.setBlock(relSoil, NourishedNetherModBlocks.SOUL_SLUDGE.get());
        helper.assertTrue(flowerState.canSurvive(level, absFlower), "鬼魂花应能在灵魂淤泥上存活");

        helper.succeed();
    }

    /**
     * 测试 7：验证非 PickaxeItem 自定义工具按标准标签采掘、钻石/铁挖掘等级标签生效、JSON 方块战利品表（含双台阶掉 2）与原版红色下界砖配方恢复。
     */
    @GameTest(template = "empty")
    public static void hardcodedHarvestTagsAndLootTables(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        BlockPos absPos = helper.absolutePos(new BlockPos(2, 1, 2));

        // 构造持有非 PickaxeItem 物品但按标准标签与 TierSortingRegistry 判定的自定义挖掘玩家，模拟 Tetra/匠魂工具
        Player diamondCustomTool = createCustomPickaxeTagPlayer(level, absPos, Tiers.DIAMOND);
        Player ironCustomTool = createCustomPickaxeTagPlayer(level, absPos, Tiers.IRON);
        Player stoneCustomTool = createCustomPickaxeTagPlayer(level, absPos, Tiers.STONE);

        BlockState scrapBlock = NourishedNetherModBlocks.NETHERITE_SCRAP_BLOCK.get().defaultBlockState();
        BlockState necroniumBlock = NourishedNetherModBlocks.NECRONIUM_BLOCK.get().defaultBlockState();
        BlockState soulForge = NourishedNetherModBlocks.SOUL_FORGE.get().defaultBlockState();
        BlockState basaltBricks = NourishedNetherModBlocks.BASALT_BRICKS.get().defaultBlockState();

        // 下界合金碎片块：钻石级自定义工具可挖、铁级不可挖
        helper.assertTrue(scrapBlock.canHarvestBlock(level, absPos, diamondCustomTool), "钻石级非镐类工具应可采掘下界合金碎片块");
        helper.assertTrue(ForgeHooks.isCorrectToolForDrops(scrapBlock, diamondCustomTool), "ForgeHooks 钻石级应允许采掘下界合金碎片块");
        helper.assertFalse(scrapBlock.canHarvestBlock(level, absPos, ironCustomTool), "铁级工具不得采掘下界合金碎片块");
        helper.assertFalse(ForgeHooks.isCorrectToolForDrops(scrapBlock, ironCustomTool), "ForgeHooks 铁级不得采掘下界合金碎片块");

        // 死灵金属块与灵魂熔炉：铁级自定义工具可挖、石级不可挖
        helper.assertTrue(necroniumBlock.canHarvestBlock(level, absPos, ironCustomTool), "铁级非镐类工具应可采掘死灵金属块");
        helper.assertTrue(ForgeHooks.isCorrectToolForDrops(necroniumBlock, ironCustomTool), "ForgeHooks 铁级应允许采掘死灵金属块");
        helper.assertFalse(necroniumBlock.canHarvestBlock(level, absPos, stoneCustomTool), "石级工具不得采掘死灵金属块");
        helper.assertFalse(ForgeHooks.isCorrectToolForDrops(necroniumBlock, stoneCustomTool), "ForgeHooks 石级不得采掘死灵金属块");

        helper.assertTrue(soulForge.canHarvestBlock(level, absPos, ironCustomTool), "铁级非镐类工具应可采掘灵魂熔炉");
        helper.assertTrue(ForgeHooks.isCorrectToolForDrops(soulForge, ironCustomTool), "ForgeHooks 铁级应允许采掘灵魂熔炉");
        helper.assertFalse(soulForge.canHarvestBlock(level, absPos, stoneCustomTool), "石级工具不得采掘灵魂熔炉");
        helper.assertFalse(ForgeHooks.isCorrectToolForDrops(soulForge, stoneCustomTool), "ForgeHooks 石级不得采掘灵魂熔炉");

        // 玄武岩砖：石级非镐类工具即可采掘
        helper.assertTrue(basaltBricks.canHarvestBlock(level, absPos, stoneCustomTool), "石级非镐类工具应可采掘玄武岩砖");

        // 验证 JSON 方块战利品表已加载且双层台阶掉落 2 个
        LootTable slabTable = server.getLootData().getLootTable(new ResourceLocation("nourished_nether", "blocks/soul_quartz_slab"));
        LootTable basaltTable = server.getLootData().getLootTable(new ResourceLocation("nourished_nether", "blocks/basalt_bricks"));
        LootTable activeEctoTable = server.getLootData().getLootTable(new ResourceLocation("nourished_nether", "blocks/ectoplasm_block_active"));
        helper.assertTrue(slabTable != LootTable.EMPTY, "soul_quartz_slab JSON 战利品表必须存在");
        helper.assertTrue(basaltTable != LootTable.EMPTY, "basalt_bricks JSON 战利品表必须存在");
        helper.assertTrue(activeEctoTable != LootTable.EMPTY, "ectoplasm_block_active JSON 战利品表必须存在");

        BlockState doubleSlab = NourishedNetherModBlocks.SOUL_QUARTZ_SLAB.get()
                .defaultBlockState()
                .setValue(SlabBlock.TYPE, SlabType.DOUBLE);
        List<ItemStack> slabDrops = Block.getDrops(doubleSlab, level, absPos, null, null, new ItemStack(Items.DIAMOND_PICKAXE));
        int slabTotal = 0;
        for (ItemStack st : slabDrops) {
            if (st.is(NourishedNetherModItems.SOUL_QUARTZ_SLAB.get())) {
                slabTotal += st.getCount();
            }
        }
        helper.assertTrue(slabTotal == 2, "双层灵魂石英台阶应通过战利品表掉落 2 个，实际掉落 " + slabTotal);

        List<ItemStack> activeEctoDrops = Block.getDrops(
                NourishedNetherModBlocks.ECTOPLASM_BLOCK_ACTIVE.get().defaultBlockState(),
                level, absPos, null, null, new ItemStack(Items.DIAMOND_HOE)
        );
        helper.assertTrue(
                activeEctoDrops.stream().anyMatch(st -> st.is(NourishedNetherModItems.ECTOPLASM_BLOCK.get())),
                "激活态灵质块应掉落普通灵质块"
        );

        // 验证原版红色下界砖配方恢复且模组替代配方并存
        Optional<? extends Recipe<?>> vanillaRecipe = server.getRecipeManager()
                .byKey(new ResourceLocation("minecraft", "red_nether_bricks"));
        helper.assertTrue(vanillaRecipe.isPresent(), "原版 minecraft:red_nether_bricks 配方必须存在");
        if (vanillaRecipe.isPresent()) {
            Recipe<?> r = vanillaRecipe.get();
            boolean hasNetherBrick = false;
            boolean hasNetherWart = false;
            for (Ingredient ing : r.getIngredients()) {
                if (ing.test(new ItemStack(Items.NETHER_BRICK))) {
                    hasNetherBrick = true;
                }
                if (ing.test(new ItemStack(Items.NETHER_WART))) {
                    hasNetherWart = true;
                }
            }
            helper.assertTrue(hasNetherBrick && hasNetherWart, "原版红色下界砖配方应恢复为下界砖+下界疣合成");
        }

        Optional<? extends Recipe<?>> modRecipe = server.getRecipeManager()
                .byKey(new ResourceLocation("nourished_nether", "red_nether_bricks_from_red_bricks"));
        helper.assertTrue(modRecipe.isPresent(), "模组 nourished_nether:red_nether_bricks_from_red_bricks 配方应并存");

        helper.succeed();
    }

    /**
     * 测试 8：验证静滞效果到期后保留天然 NoGravity 盔甲架并恢复普通生物重力，且发光黑曜石不点燃掉落物但仍点燃生存生物。
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void stasisNoGravityAndGlowingObsidianItemSafety(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        // 1. 发光黑曜石不点燃掉落物，但仍点燃生存生物
        BlockPos relObs = new BlockPos(2, 1, 3);
        BlockPos absObs = helper.absolutePos(relObs);
        helper.setBlock(relObs, NourishedNetherModBlocks.GLOWING_OBSIDIAN.get());
        BlockState obsState = level.getBlockState(absObs);

        ItemEntity droppedItem = helper.spawnItem(NourishedNetherModItems.GLOWING_OBSIDIAN.get(), 2.5F, 2.0F, 3.5F);
        NourishedNetherModBlocks.GLOWING_OBSIDIAN.get().stepOn(level, absObs, obsState, droppedItem);
        helper.assertFalse(
                droppedItem.isOnFire() || droppedItem.getRemainingFireTicks() > 0,
                "发光黑曜石 stepOn 不得引燃掉落物 ItemEntity"
        );

        Pig burnVictim = helper.spawnWithNoFreeWill(EntityType.PIG, 2, 2, 3);
        NourishedNetherModBlocks.GLOWING_OBSIDIAN.get().stepOn(level, absObs, obsState, burnVictim);
        helper.assertTrue(burnVictim.getRemainingFireTicks() > 0, "发光黑曜石 stepOn 应仍能引燃普通生存生物");

        // 2. 静滞效果保护天然无重力盔甲架，同时在普通生物到期后恢复重力
        ArmorStand floatingStand = helper.spawn(EntityType.ARMOR_STAND, 1, 2, 1);
        floatingStand.setNoGravity(true);
        boolean standAdded = floatingStand.addEffect(new MobEffectInstance(NourishedNetherModMobEffects.STASIS.get(), 4, 0));
        helper.assertTrue(standAdded, "盔甲架应能施加静滞效果以测试到期恢复逻辑");

        Pig normalPig = helper.spawnWithNoFreeWill(EntityType.PIG, 3, 2, 1);
        helper.assertFalse(normalPig.isNoGravity(), "普通猪初始应受重力影响");
        boolean pigAdded = normalPig.addEffect(new MobEffectInstance(NourishedNetherModMobEffects.STASIS.get(), 4, 0));
        helper.assertTrue(pigAdded, "普通猪应能施加静滞效果");

        helper.runAfterDelay(10, () -> {
            helper.assertFalse(floatingStand.hasEffect(NourishedNetherModMobEffects.STASIS.get()), "盔甲架的静滞效果应已到期");
            helper.assertTrue(floatingStand.isNoGravity(), "天然 NoGravity 盔甲架在静滞到期后必须保持无重力");
            helper.assertFalse(normalPig.hasEffect(NourishedNetherModMobEffects.STASIS.get()), "普通猪的静滞效果应已到期");
            helper.assertFalse(normalPig.isNoGravity(), "普通生物在静滞到期后必须恢复重力");
            helper.succeed();
        });
    }

    /**
     * 测试 9：验证死灵锄配合时运 IV 可正常耙取富集灵魂淤泥并至少掉落 1 个灵魂石英，且奇异灵药正常施加效果不崩溃。
     */
    @GameTest(template = "empty")
    public static void rakeFortuneAndStrangeElixirFixes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relPos = new BlockPos(2, 1, 2);
        BlockPos absPos = helper.absolutePos(relPos);
        helper.setBlock(relPos, NourishedNetherModBlocks.RICH_SOUL_SLUDGE.get());

        // 1. 死灵锄 + 时运 IV 耙取富集灵魂淤泥
        ServerPlayer player = createTestServerPlayer(helper.getLevel());
        ItemStack enchantedHoe = new ItemStack(NourishedNetherModItems.NECRONIUM_HOE.get());
        enchantedHoe.enchant(Enchantments.BLOCK_FORTUNE, 4);
        player.setItemInHand(InteractionHand.MAIN_HAND, enchantedHoe);

        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false);
        PlayerInteractEvent.RightClickBlock rightClick = new PlayerInteractEvent.RightClickBlock(
                player, InteractionHand.MAIN_HAND, absPos, hit
        );
        RakeEnrichedSoulSoilProcedure.onRightClickBlock(rightClick);

        helper.assertBlockPresent(NourishedNetherModBlocks.SOUL_SLUDGE.get(), relPos);
        List<ItemEntity> droppedQuartz = level.getEntitiesOfClass(
                ItemEntity.class,
                new AABB(absPos).inflate(2.5D),
                e -> e.getItem().is(NourishedNetherModItems.SOUL_QUARTZ.get())
        );
        int quartzCount = 0;
        for (ItemEntity itemEntity : droppedQuartz) {
            quartzCount += itemEntity.getItem().getCount();
        }
        helper.assertTrue(quartzCount >= 1, "死灵锄附魔时运 IV 耙取富集灵魂淤泥至少应掉落 1 个灵魂石英，实际为 " + quartzCount);

        // 2. 奇异灵药在当前世界安全施加随机药水效果且不崩溃
        Pig elixirTarget = helper.spawnWithNoFreeWill(EntityType.PIG, 3, 2, 3);
        StrangeElixirPlayerFinishesUsingItemProcedure.execute(level, elixirTarget);
        helper.assertFalse(elixirTarget.getActiveEffects().isEmpty(), "奇异灵药应当成功为目标施加药水效果");

        helper.succeed();
    }

    /**
     * 测试 10：验证玄武岩灰烬生成器生成条件在基岩顶 y=127 与实心方块处返回 false、自清理不破坏基岩，以及奇异灵药进度父节点有效。
     */
    @GameTest(template = "empty")
    public static void ashSpawnerBedrockSafetyAndDatapacks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relBase = new BlockPos(2, 1, 2);
        BlockPos relAbove = new BlockPos(2, 2, 2);
        BlockPos absBase = helper.absolutePos(relBase);
        BlockPos absAbove = helper.absolutePos(relAbove);

        // 1. 生成条件在 y=127（下界基岩顶高度）必须返回 false
        helper.assertFalse(
                AshSpawnerAdditionalGenerationConditionProcedure.execute(level, absBase.getX(), 127.0D, absBase.getZ()),
                "玄武岩灰烬生成器在 y=127 基岩顶高度必须拒绝生成"
        );

        // 2. 生成条件在实心方块位置（即使上方为空气）必须返回 false
        helper.setBlock(relBase, Blocks.STONE);
        helper.setBlock(relAbove, Blocks.AIR);
        helper.assertFalse(
                AshSpawnerAdditionalGenerationConditionProcedure.execute(level, absBase.getX(), absBase.getY(), absBase.getZ()),
                "玄武岩灰烬生成器在实心方块位置必须拒绝覆盖生成"
        );

        // 3. 放置玄武岩灰烬生成器能安全自清理，且不会破坏相邻或目标位置的基岩
        helper.setBlock(relBase, Blocks.BEDROCK);
        helper.setBlock(relAbove, NourishedNetherModBlocks.BASALT_ASH_SPAWNER.get());
        helper.assertBlockPresent(Blocks.AIR, relAbove);
        helper.assertBlockPresent(Blocks.BEDROCK, relBase);

        // 直接对基岩坐标调用过程也不得将基岩替换为空气
        BasaltAshSpawnerBlockAddedProcedure.execute(level, absBase.getX(), absBase.getY(), absBase.getZ());
        helper.assertBlockPresent(Blocks.BEDROCK, relBase);

        // 4. 校验 strange_elixir_advancement 数据包进度已正常加载且父节点有效
        Advancement strangeElixirAdv = level.getServer().getAdvancements()
                .getAdvancement(new ResourceLocation("nourished_nether", "strange_elixir_advancement"));
        helper.assertTrue(strangeElixirAdv != null, "strange_elixir_advancement 必须成功加载");
        if (strangeElixirAdv != null) {
            helper.assertTrue(strangeElixirAdv.getParent() != null, "strange_elixir_advancement 父节点不得为 null");
            if (strangeElixirAdv.getParent() != null) {
                helper.assertTrue(
                        strangeElixirAdv.getParent().getId().equals(new ResourceLocation("nourished_nether", "nourished_nether_root")),
                        "strange_elixir_advancement 父节点应指向 nourished_nether:nourished_nether_root"
                );
            }
        }

        helper.succeed();
    }

    /**
     * 创建手持非 PickaxeItem 物品、但按标准 MINEABLE_WITH_PICKAXE 标签与挖掘等级判定的测试玩家。
     */
    private static Player createCustomPickaxeTagPlayer(ServerLevel level, BlockPos pos, Tier simulatedTier) {
        Player player = new Player(level, pos, 0.0F, new GameProfile(UUID.randomUUID(), "nn-custom-tool-test")) {
            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return false;
            }

            @Override
            public boolean hasCorrectToolForDrops(BlockState state) {
                return state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                        && TierSortingRegistry.isCorrectTierForDrops(simulatedTier, state);
            }
        };
        // 刻意持有非 PickaxeItem 物品以验证硬编码 instanceof PickaxeItem 已被移除
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        return player;
    }

    /**
     * 创建挂载独立 EmbeddedChannel 的测试用真实 ServerPlayer，避开 Forge 1.20.1 makeMockServerPlayerInLevel 空通道缺陷。
     */
    private static ServerPlayer createTestServerPlayer(ServerLevel level) {
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "nn-gametest-sp"));
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        player.connection = new ServerGamePacketListenerImpl(level.getServer(), connection, player);
        return player;
    }
}
