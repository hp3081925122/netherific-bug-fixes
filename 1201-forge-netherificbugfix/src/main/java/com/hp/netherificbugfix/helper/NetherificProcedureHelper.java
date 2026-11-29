package com.hp.netherificbugfix.helper;

import com.hp.netherificbugfix.NetherificBugFixMod;
import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.mixin.procedure.ServerGamePacketListenerAccessor;
import net.mcreator.nourishednether.init.NourishedNetherModBlocks;
import net.mcreator.nourishednether.init.NourishedNetherModItems;
import net.mcreator.nourishednether.init.NourishedNetherModMobEffects;
import net.mcreator.nourishednether.init.NourishedNetherModParticleTypes;
import net.mcreator.nourishednether.network.NourishedNetherModVariables;
import net.mcreator.nourishednether.world.inventory.TransmutationTableGuiMenu;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 丰饶下界玩法过程与静滞效果安全实现辅助类：
 * 集中承载所有 Mixin 委托逻辑与静态缓存，避免在 Mixin 类内声明公开静态成员。
 */
@Mod.EventBusSubscriber(modid = NetherificBugFixMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NetherificProcedureHelper {
    private static final TagKey<Item> TAG_TRANSMUTATABLE_ITEMS =
            ItemTags.create(new ResourceLocation("nourished_nether", "transmutatable_items"));
    private static final TagKey<Item> TAG_NECRONIUM_TOOLS =
            ItemTags.create(new ResourceLocation("nourished_nether", "necronium_tools"));
    private static final TagKey<Block> TAG_SOUL_WEED_VALID =
            BlockTags.create(new ResourceLocation("forge", "soul_weed_valid"));

    private static final ResourceLocation ADV_SOUL_FORGE =
            new ResourceLocation("nourished_nether", "soul_forge_advancement");
    private static final ResourceLocation ADV_POST_MORTEM =
            new ResourceLocation("nourished_nether", "post_mortem_advancement");
    private static final ResourceLocation ADV_TOP_LEVEL_NECRONIUM =
            new ResourceLocation("nourished_nether", "top_level_necronium");
    private static final ResourceLocation ADV_FULL_NECRONIUM_HOE =
            new ResourceLocation("nourished_nether", "full_necronium_hoe_advancement");
    private static final ResourceLocation ADV_SOUL_QUARTZ =
            new ResourceLocation("nourished_nether", "soul_quartz_advancement");

    // 标记当前实体的无重力状态是否由静滞效果施加，避免效果结束时破坏天然无重力实体
    private static final String NBT_STASIS_OWNED_NOGRAV = "netherificbugfix_stasis_nograv";

    private static final AtomicBoolean WARNED_DEAD_REACTOR = new AtomicBoolean(false);

    private NetherificProcedureHelper() {
    }

    /**
     * 以最低优先级接管玩家死亡事件，确保复活类或护身符模组先取消死亡，避免误缴械或覆写已存死灵工具。
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeathLowest(LivingDeathEvent event) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        if (event != null && event.getEntity() != null) {
            executeSafeSaveNecroOnDeath(event, event.getEntity());
        }
    }

    /**
     * 安全发放进度，进度被数据包移除或禁用时静默跳过，消除空指针崩溃。
     */
    public static void grantAdvancementSafely(ServerPlayer sp, ResourceLocation id) {
        if (sp == null || sp.server == null || id == null) {
            return;
        }
        Advancement advancement = sp.server.getAdvancements().getAdvancement(id);
        if (advancement == null) {
            return;
        }
        AdvancementProgress progress = sp.getAdvancements().getOrStartProgress(advancement);
        if (progress.isDone()) {
            return;
        }
        for (String criteria : progress.getRemainingCriteria()) {
            sp.getAdvancements().award(advancement, criteria);
        }
    }

    /**
     * 安全的灵魂熔炉炼成执行逻辑：
     * 仅服务端执行、校验菜单类型与有效性、修正燃料消耗、校验输出槽物品与堆叠上限、严禁修改空栈单例。
     */
    public static void executeSafeTransmutation(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (world == null || world.isClientSide() || !(entity instanceof ServerPlayer sp)) {
            return;
        }
        if (!(sp.containerMenu instanceof TransmutationTableGuiMenu menu) || !menu.stillValid(sp)) {
            return;
        }
        Map<Integer, Slot> slots = menu.get();
        if (slots == null) {
            return;
        }
        Slot fuelSlot = slots.get(0);
        Slot inputSlot = slots.get(1);
        Slot outputSlot = slots.get(2);
        if (fuelSlot == null || inputSlot == null || outputSlot == null) {
            return;
        }

        ItemStack fuelStack = fuelSlot.getItem();
        if (fuelStack.isEmpty()) {
            return;
        }
        int fuelCost;
        if (fuelStack.is(NourishedNetherModItems.SOUL_QUARTZ.get())) {
            fuelCost = 4;
        } else if (fuelStack.is(NourishedNetherModBlocks.SOUL_QUARTZ_BLOCK.get().asItem())) {
            fuelCost = 1;
        } else {
            return;
        }

        ItemStack inputStack = inputSlot.getItem();
        if (inputStack.isEmpty() || !inputStack.is(TAG_TRANSMUTATABLE_ITEMS)) {
            return;
        }

        ItemStack output = resolveTransmutationOutput(inputStack);
        // 数据包扩展标签若无对应产出配方必须直接返回，严禁对 ItemStack.EMPTY 调用 setCount
        if (output.isEmpty()) {
            return;
        }

        ItemStack existingOutput = outputSlot.getItem();
        int maxStack = Math.min(outputSlot.getMaxStackSize(), output.getMaxStackSize());
        int existingCount;
        if (existingOutput.isEmpty()) {
            existingCount = 0;
        } else {
            if (!ItemStack.isSameItemSameTags(existingOutput, output)) {
                return;
            }
            existingCount = existingOutput.getCount();
            if (existingCount >= maxStack) {
                return;
            }
        }

        int freeOutputSpace = maxStack - existingCount;
        int craftCount = Math.min(inputStack.getCount(), Math.min(fuelStack.getCount() / fuelCost, freeOutputSpace));
        if (craftCount <= 0) {
            return;
        }

        int remainingFuel = fuelStack.getCount() - craftCount * fuelCost;
        if (remainingFuel <= 0) {
            fuelSlot.set(ItemStack.EMPTY);
        } else {
            ItemStack nextFuel = fuelStack.copy();
            nextFuel.setCount(remainingFuel);
            fuelSlot.set(nextFuel);
        }

        int remainingInput = inputStack.getCount() - craftCount;
        if (remainingInput <= 0) {
            inputSlot.set(ItemStack.EMPTY);
        } else {
            ItemStack nextInput = inputStack.copy();
            nextInput.setCount(remainingInput);
            inputSlot.set(nextInput);
        }

        ItemStack nextOutput = output.copy();
        nextOutput.setCount(existingCount + craftCount);
        outputSlot.set(nextOutput);
        menu.broadcastChanges();

        if (world instanceof ServerLevel serverLevel) {
            ExperienceOrb.award(serverLevel, new Vec3(x + 0.5, y + 0.5, z + 0.5), craftCount);
        }

        if (output.is(NourishedNetherModItems.NECRONIUM_INGOT.get())) {
            grantAdvancementSafely(sp, ADV_SOUL_FORGE);
        }

        if (world instanceof Level level) {
            level.playSound(
                    null,
                    BlockPos.containing(x, y, z),
                    SoundEvents.FIRECHARGE_USE,
                    SoundSource.BLOCKS,
                    0.8F,
                    0.7F
            );
        }
    }

    /**
     * 匹配原模组 7 条灵魂熔炉配方，未命中时返回空物品栈。
     */
    private static ItemStack resolveTransmutationOutput(ItemStack inputStack) {
        Item item = inputStack.getItem();
        if (item == Blocks.SAND.asItem()) {
            return new ItemStack(Blocks.SOUL_SAND);
        }
        if (item == Items.GOLD_INGOT) {
            return new ItemStack(NourishedNetherModItems.NECRONIUM_INGOT.get());
        }
        if (item == Blocks.DIRT.asItem()) {
            return new ItemStack(Blocks.SOUL_SOIL);
        }
        if (item == Blocks.CLAY.asItem()) {
            return new ItemStack(NourishedNetherModBlocks.SOUL_SLUDGE.get());
        }
        if (item == Items.TOTEM_OF_UNDYING) {
            return new ItemStack(NourishedNetherModItems.TOTEM_OF_POST_MORTEM.get());
        }
        if (item == Items.COAL) {
            return new ItemStack(NourishedNetherModItems.SOUL_COAL.get());
        }
        if (item == Items.SLIME_BALL) {
            return new ItemStack(NourishedNetherModItems.ECTOPLASM.get());
        }
        return ItemStack.EMPTY;
    }

    /**
     * 安全的死亡保存死灵工具与死后图腾逻辑：
     * 仅服务端真实玩家执行、避开假人与已取消死亡事件、修正图腾消耗错误清空另一只手的致命漏洞。
     */
    public static void executeSafeSaveNecroOnDeath(@Nullable Event event, Entity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        if (event != null && event.isCancelable() && event.isCanceled()) {
            return;
        }
        if (!(entity instanceof ServerPlayer sp) || entity instanceof FakePlayer) {
            return;
        }

        sp.getCapability(NourishedNetherModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
            boolean dirty = false;
            boolean keepInventory = sp.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY);

            // 仅在未开启死亡不掉落且尚未存档工具时保存主手死灵工具，避免无端扣耐久或覆盖旧存档
            ItemStack mainHand = sp.getMainHandItem();
            if (!keepInventory
                    && !mainHand.isEmpty()
                    && mainHand.is(TAG_NECRONIUM_TOOLS)
                    && capability.necronomichand.isEmpty()) {
                capability.necronomichand = mainHand.copy();
                sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                sp.getInventory().setChanged();
                dirty = true;
            }

            // 死后图腾：消耗持握图腾的那一只手，绝不触碰另一只手装备
            if (!capability.postmortem) {
                Item totemItem = NourishedNetherModItems.TOTEM_OF_POST_MORTEM.get();
                ItemStack currentMain = sp.getMainHandItem();
                ItemStack currentOff = sp.getOffhandItem();
                if (!currentMain.isEmpty() && currentMain.is(totemItem)) {
                    currentMain.shrink(1);
                    if (currentMain.isEmpty()) {
                        sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    }
                    sp.getInventory().setChanged();
                    capability.postmortem = true;
                    dirty = true;
                } else if (!currentOff.isEmpty() && currentOff.is(totemItem)) {
                    currentOff.shrink(1);
                    if (currentOff.isEmpty()) {
                        sp.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                    }
                    sp.getInventory().setChanged();
                    capability.postmortem = true;
                    dirty = true;
                }
            }

            if (dirty) {
                capability.syncPlayerVariables(sp);
            }
        });
    }

    /**
     * 安全的重生返还死灵工具与发放死后图腾增益逻辑：
     * 忽略末地折跃返回、修正耐久归零反而复活为负一耐久与损坏不可破坏物品的漏洞、单次能力查询与安全进度发放。
     */
    public static void executeSafeRespawnWithNecro(Entity entity, boolean endConquered) {
        if (endConquered || !(entity instanceof ServerPlayer sp) || entity instanceof FakePlayer || sp.level().isClientSide()) {
            return;
        }

        sp.getCapability(NourishedNetherModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
            boolean dirty = false;

            if (!capability.necronomichand.isEmpty()) {
                ItemStack saved = capability.necronomichand.copy();
                capability.necronomichand = ItemStack.EMPTY;
                dirty = true;

                // 扣减 300 点耐久；不可破坏物品会自动返回 false 且不改损耗值，若已碎裂则不再返还
                boolean broke = saved.hurt(300, sp.getRandom(), sp);
                if (!broke && !saved.isEmpty()) {
                    ItemHandlerHelper.giveItemToPlayer(sp, saved);
                }
            }

            if (capability.postmortem) {
                capability.postmortem = false;
                dirty = true;

                grantAdvancementSafely(sp, ADV_POST_MORTEM);
                sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 3600, 2));
                sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1200, 0));
                sp.addEffect(new MobEffectInstance(MobEffects.JUMP, 3600, 1));
                sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2000, 1));
                sp.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200, 0));
                sp.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 600, 0));
            }

            if (dirty) {
                capability.syncPlayerVariables(sp);
            }
        });
    }

    /**
     * 安全的死灵工具手持每刻逻辑：
     * 仅服务端执行、无标签直接返回避免空 NBT 污染、节流施加 40 刻增益避免发包风暴、修正 600 击杀区间并安全发进度。
     */
    public static void executeSafeNecroniumToolInHandTick(Entity entity, ItemStack stack) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide() || stack == null || stack.isEmpty()) {
            return;
        }
        if (!stack.hasTag()) {
            return;
        }
        double slain = stack.getTag().getDouble("slain");

        MobEffect targetEffect;
        int targetAmp;
        if (stack.getItem() instanceof SwordItem) {
            if (slain < 80.0) {
                return;
            }
            targetEffect = MobEffects.DAMAGE_BOOST;
            if (slain < 250.0) {
                targetAmp = 0;
            } else if (slain < 600.0) {
                targetAmp = 1;
            } else {
                targetAmp = 2;
            }
        } else {
            if (slain < 125.0) {
                return;
            }
            targetEffect = MobEffects.DIG_SPEED;
            if (slain < 250.0) {
                targetAmp = 0;
            } else if (slain < 600.0) {
                targetAmp = 1;
            } else {
                targetAmp = 2;
            }
        }

        MobEffectInstance existing = living.getEffect(targetEffect);
        if (existing == null
                || existing.getAmplifier() < targetAmp
                || (existing.getAmplifier() == targetAmp && existing.getDuration() < 15)) {
            living.addEffect(new MobEffectInstance(targetEffect, 40, targetAmp, false, false));
        }

        if (slain >= 600.0 && living instanceof ServerPlayer sp) {
            grantAdvancementSafely(sp, ADV_TOP_LEVEL_NECRONIUM);
            if (stack.is(NourishedNetherModItems.NECRONIUM_HOE.get())) {
                grantAdvancementSafely(sp, ADV_FULL_NECRONIUM_HOE);
            }
        }
    }

    /**
     * 安全的死灵工具命中与击杀计数逻辑：仅服务端执行并复用世界随机源。
     */
    public static void executeSafeNecroniumHit(Entity target, ItemStack stack) {
        if (target == null || target.level().isClientSide() || stack == null || stack.isEmpty()) {
            return;
        }
        if (target instanceof LivingEntity living && target.level().getRandom().nextInt(4) == 0) {
            living.addEffect(new MobEffectInstance(NourishedNetherModMobEffects.STASIS.get(), 40, 0));
        }
        if (!target.isAlive()) {
            CompoundTag tag = stack.getOrCreateTag();
            tag.putDouble("slain", tag.getDouble("slain") + 1.0);
        }
    }

    /**
     * 静滞效果首次施加或属性重建时记录并启用受控无重力标记。
     */
    public static void onStasisStarted(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        if (!entity.isNoGravity()) {
            entity.getPersistentData().putBoolean(NBT_STASIS_OWNED_NOGRAV, true);
            entity.setNoGravity(true);
        }
    }

    /**
     * 静滞效果每刻激活逻辑：
     * 速度清零、仅在未具备无重力时接管无重力标记，并为服务端玩家重置浮空踢人计数器。
     */
    public static void executeSafeStasisTick(Entity entity) {
        if (entity == null) {
            return;
        }
        entity.setDeltaMovement(Vec3.ZERO);
        if (entity.level().isClientSide()) {
            return;
        }
        if (!entity.isNoGravity()) {
            entity.getPersistentData().putBoolean(NBT_STASIS_OWNED_NOGRAV, true);
            entity.setNoGravity(true);
        }
        if (entity instanceof ServerPlayer sp && sp.connection != null) {
            ServerGamePacketListenerAccessor accessor = (ServerGamePacketListenerAccessor) sp.connection;
            accessor.netherificbugfix$setAboveGroundTickCount(0);
            accessor.netherificbugfix$setAboveGroundVehicleTickCount(0);
        }
    }

    /**
     * 静滞效果移除逻辑：
     * 仅恢复由静滞自身施加的无重力标记，保护盔甲架、展示实体与浮空首领原本的无重力属性。
     */
    public static void executeSafeStasisExpires(Entity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        CompoundTag persistentData = entity.getPersistentData();
        if (persistentData.getBoolean(NBT_STASIS_OWNED_NOGRAV)) {
            entity.setNoGravity(false);
            persistentData.remove(NBT_STASIS_OWNED_NOGRAV);
        }
    }

    /**
     * 安全的发光黑曜石踩踏灼烧逻辑：
     * 仅服务端对未潜行、无冰霜行者且非创造模式的生物点燃，防止烧毁掉落物（含发光黑曜石自身掉落物）。
     */
    public static void executeSafeGlowingObsidianStep(LevelAccessor world, Entity entity) {
        if (world == null || world.isClientSide() || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (living.isSteppingCarefully()
                || EnchantmentHelper.hasFrostWalker(living)
                || (living instanceof Player player && player.getAbilities().instabuild)) {
            return;
        }
        living.setSecondsOnFire(5);
    }

    /**
     * 安全的富集灵魂淤泥耙取逻辑：
     * 兼容全部锄头动作与标签、服务端单次改块与单次播音、扣除生存耐久、修复时运 4 级以上零掉落并取消右键事件。
     */
    public static void executeSafeRakeEnrichedSoulSoil(
            @Nullable Event event,
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            InteractionHand hand
    ) {
        if (world == null || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (event != null && event.isCancelable() && event.isCanceled()) {
            return;
        }
        if (living instanceof Player player && (player.isSpectator() || !player.getAbilities().mayBuild)) {
            return;
        }

        InteractionHand actualHand = hand != null ? hand : InteractionHand.MAIN_HAND;
        ItemStack heldStack = living.getItemInHand(actualHand);
        if (!isHoeLike(heldStack)) {
            return;
        }

        BlockPos bp = BlockPos.containing(x, y, z);
        BlockState currentState = world.getBlockState(bp);
        if (!currentState.is(NourishedNetherModBlocks.RICH_SOUL_SLUDGE.get())) {
            return;
        }

        if (event instanceof PlayerInteractEvent.RightClickBlock rightClick) {
            rightClick.setCanceled(true);
            rightClick.setCancellationResult(InteractionResult.sidedSuccess(world.isClientSide()));
        }

        if (world.isClientSide()) {
            return;
        }

        if (event == null) {
            living.swing(actualHand, true);
        }

        if (living instanceof ServerPlayer sp) {
            grantAdvancementSafely(sp, ADV_SOUL_QUARTZ);
        }

        int fortune = Math.max(0, heldStack.getEnchantmentLevel(Enchantments.BLOCK_FORTUNE));
        if (world instanceof ServerLevel serverLevel) {
            int totalDrops = 1 + (fortune > 0 ? serverLevel.getRandom().nextInt(fortune + 1) : 0);
            Item soulQuartz = NourishedNetherModItems.SOUL_QUARTZ.get();
            int maxStackSize = Math.max(1, new ItemStack(soulQuartz).getMaxStackSize());
            int remaining = totalDrops;
            while (remaining > 0) {
                int count = Math.min(remaining, maxStackSize);
                ItemEntity drop = new ItemEntity(
                        serverLevel,
                        bp.getX() + 0.5,
                        bp.getY() + 1.0,
                        bp.getZ() + 0.5,
                        new ItemStack(soulQuartz, count)
                );
                drop.setPickUpDelay(10);
                serverLevel.addFreshEntity(drop);
                remaining -= count;
            }
        }

        if (world instanceof Level level) {
            level.playSound(null, bp, SoundEvents.SOUL_SOIL_BREAK, SoundSource.PLAYERS, 1.5F, 0.8F);
            level.playSound(null, bp, SoundEvents.SOUL_ESCAPE, SoundSource.BLOCKS, 1.5F, 0.8F);
        }

        BlockState targetState = copySharedBlockProperties(
                currentState,
                NourishedNetherModBlocks.SOUL_SLUDGE.get().defaultBlockState()
        );
        world.setBlock(bp, targetState, 3);

        if (living instanceof Player player) {
            if (!player.getAbilities().instabuild) {
                heldStack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(actualHand));
            }
        } else {
            heldStack.hurtAndBreak(1, living, e -> e.broadcastBreakEvent(actualHand));
        }
    }

    private static boolean isHoeLike(ItemStack stack) {
        return !stack.isEmpty() && (stack.canPerformAction(ToolActions.HOE_TILL) || stack.is(ItemTags.HOES));
    }

    /**
     * 安全的灵魂淤泥踩踏吸魂逻辑：
     * 仅在真正造成伤害后才允许转化富集灵魂淤泥，阻止盔甲架与无敌帧白嫖灵魂石英，并补全死亡提示参数。
     */
    public static void executeSafeSoulSludgeStep(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (living instanceof Player player && (player.getAbilities().instabuild || player.isSpectator())) {
            return;
        }
        if (living.getMobType() == MobType.UNDEAD || living.getHealth() <= 2.0F) {
            return;
        }
        if (living.level().dimension() != Level.NETHER || serverLevel.dimension() != Level.NETHER) {
            return;
        }

        BlockPos bp = BlockPos.containing(x, y, z);
        if (!serverLevel.getBlockState(bp).is(NourishedNetherModBlocks.SOUL_SLUDGE.get())) {
            return;
        }

        DamageSource soulSludgeDamage = new DamageSource(
                living.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC)
        ) {
            @Override
            public Component getLocalizedDeathMessage(LivingEntity msgEntity) {
                return Component.translatable("death.attack.soulsludge", msgEntity.getDisplayName());
            }
        };

        if (!living.hurt(soulSludgeDamage, 2.0F)) {
            return;
        }

        if (serverLevel.getRandom().nextFloat() < 0.2F) {
            BlockState latestState = serverLevel.getBlockState(bp);
            if (latestState.is(NourishedNetherModBlocks.SOUL_SLUDGE.get())) {
                serverLevel.sendParticles(
                        ParticleTypes.SOUL,
                        bp.getX() + 0.5,
                        bp.getY() + 1.0,
                        bp.getZ() + 0.5,
                        5,
                        0.4,
                        0.4,
                        0.4,
                        0.1
                );
                BlockState targetState = copySharedBlockProperties(
                        latestState,
                        NourishedNetherModBlocks.RICH_SOUL_SLUDGE.get().defaultBlockState()
                );
                serverLevel.setBlock(bp, targetState, 3);
            }
        }
    }

    /**
     * 安全的奇异灵药饮用逻辑：
     * 全维度通用（含模组维度）、循环外预计算抽签次数、每次迭代独立抽取正负面效果并使漂浮效果真正可达。
     */
    public static void executeSafeStrangeElixir(LevelAccessor world, Entity entity) {
        if (world == null || world.isClientSide() || !(entity instanceof LivingEntity living)) {
            return;
        }
        RandomSource random = living.getRandom();
        int rolls = Mth.nextInt(random, 2, 4);
        for (int i = 0; i < rolls; i++) {
            int goodRoll = Mth.nextInt(random, 1, 6);
            switch (goodRoll) {
                case 1 -> living.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, Mth.nextInt(random, 200, 2000), 2));
                case 2 -> living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, Mth.nextInt(random, 200, 2000), 2));
                case 3 -> living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Mth.nextInt(random, 200, 1000), 3));
                case 4 -> living.addEffect(new MobEffectInstance(MobEffects.JUMP, Mth.nextInt(random, 200, 2000), 2));
                case 5 -> living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, Mth.nextInt(random, 200, 1000), 1));
                case 6 -> living.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, Mth.nextInt(random, 200, 2000), 0));
                default -> {
                }
            }

            int badRoll = Mth.nextInt(random, 1, 6);
            switch (badRoll) {
                case 1 -> living.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, Mth.nextInt(random, 200, 2000), 2));
                case 2 -> living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Mth.nextInt(random, 200, 2000), 2));
                case 3 -> living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, Mth.nextInt(random, 200, 2000), 3));
                case 4 -> living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, Mth.nextInt(random, 200, 2000), 1));
                case 5 -> living.addEffect(new MobEffectInstance(MobEffects.POISON, Mth.nextInt(random, 200, 2000), 1));
                case 6 -> living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, Mth.nextInt(random, 200, 600), 0));
                default -> {
                }
            }
        }
    }

    /**
     * 覆灰玄武岩邻居更新逻辑：补充服务端守卫与方块类型校验，复用坐标对象。
     */
    public static void executeSafeAshyBasaltNeighborChange(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.isClientSide()) {
            return;
        }
        BlockPos bp = BlockPos.containing(x, y, z);
        BlockState currentState = world.getBlockState(bp);
        if (!currentState.is(NourishedNetherModBlocks.ASHY_BASALT.get())) {
            return;
        }
        BlockPos abovePos = bp.above();
        if (world.getBlockState(abovePos).isFaceSturdy(world, abovePos, Direction.DOWN)) {
            BlockState targetState = copySharedBlockProperties(currentState, Blocks.BASALT.defaultBlockState());
            world.setBlock(bp, targetState, 3);
        }
    }

    /**
     * 激活灵质块断电恢复逻辑：补充服务端守卫与当前方块类型校验。
     */
    public static void executeSafeEctoplasmRedstoneOff(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.isClientSide()) {
            return;
        }
        BlockPos bp = BlockPos.containing(x, y, z);
        BlockState currentState = world.getBlockState(bp);
        if (!currentState.is(NourishedNetherModBlocks.ECTOPLASM_BLOCK_ACTIVE.get())) {
            return;
        }
        BlockState targetState = copySharedBlockProperties(
                currentState,
                NourishedNetherModBlocks.ECTOPLASM_BLOCK.get().defaultBlockState()
        );
        world.setBlock(bp, targetState, 3);
    }

    /**
     * 灵质块通电激活逻辑：补充服务端守卫与当前方块类型校验。
     */
    public static void executeSafeEctoplasmRedstoneOn(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.isClientSide()) {
            return;
        }
        BlockPos bp = BlockPos.containing(x, y, z);
        BlockState currentState = world.getBlockState(bp);
        if (!currentState.is(NourishedNetherModBlocks.ECTOPLASM_BLOCK.get())) {
            return;
        }
        BlockState targetState = copySharedBlockProperties(
                currentState,
                NourishedNetherModBlocks.ECTOPLASM_BLOCK_ACTIVE.get().defaultBlockState()
        );
        world.setBlock(bp, targetState, 3);
    }

    /**
     * 发光黑曜石红石融化逻辑：保留刻意玩法并补充服务端守卫与方块类型校验，避免客户端产生幽灵岩浆。
     */
    public static void executeSafeGlowingObsidianRedstoneOn(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.isClientSide()) {
            return;
        }
        BlockPos bp = BlockPos.containing(x, y, z);
        if (!world.getBlockState(bp).is(NourishedNetherModBlocks.GLOWING_OBSIDIAN.get())) {
            return;
        }
        world.setBlock(bp, Blocks.LAVA.defaultBlockState(), 3);
    }

    /**
     * 下界反应堆核心放置初始化逻辑：合并两次冗余区块同步为单次 setChanged 与 sendBlockUpdated。
     */
    public static void executeSafeNetherReactorCoreAdded(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.isClientSide()) {
            return;
        }
        BlockPos bp = BlockPos.containing(x, y, z);
        BlockEntity blockEntity = world.getBlockEntity(bp);
        if (blockEntity != null) {
            CompoundTag persistent = blockEntity.getPersistentData();
            persistent.putDouble("swarm", 3.0);
            persistent.putDouble("potion", 0.0);
            blockEntity.setChanged();
            if (world instanceof Level level) {
                BlockState state = world.getBlockState(bp);
                level.sendBlockUpdated(bp, state, state, 3);
            }
        }
    }

    /**
     * 灵魂草生长基底校验：复用静态缓存标签避免频繁分配 BlockTags 与 ResourceLocation。
     */
    public static boolean executeSafeSoulWeedsCanPlace(LevelAccessor world, double x, double y, double z) {
        if (world == null) {
            return false;
        }
        return world.getBlockState(BlockPos.containing(x, y - 1.0, z)).is(TAG_SOUL_WEED_VALID);
    }

    /**
     * 灰烬块使用逻辑：按实际持握的手挥手，先施加冷却再消耗，防止副手使用时错挥主手。
     */
    public static void executeSafeAshLumpUse(LevelAccessor world, Entity entity, ItemStack itemstack) {
        if (entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (entity instanceof Player player && player.getCooldowns().isOnCooldown(itemstack.getItem())) {
            return;
        }

        if (world instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    (SimpleParticleType) NourishedNetherModParticleTypes.BASALT_DUST.get(),
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    30,
                    1.0,
                    1.0,
                    1.0,
                    0.1
            );
        }

        if (entity instanceof LivingEntity living) {
            InteractionHand hand = resolveUsedHand(living, itemstack);
            living.swing(hand, true);
        }

        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 200);
        }

        if (!(entity instanceof Player player) || !player.getAbilities().instabuild) {
            itemstack.shrink(1);
        }
    }

    private static InteractionHand resolveUsedHand(LivingEntity living, ItemStack stack) {
        if (living.getMainHandItem() == stack) {
            return InteractionHand.MAIN_HAND;
        }
        if (living.getOffhandItem() == stack) {
            return InteractionHand.OFF_HAND;
        }
        if (!living.getMainHandItem().is(stack.getItem()) && living.getOffhandItem().is(stack.getItem())) {
            return InteractionHand.OFF_HAND;
        }
        return InteractionHand.MAIN_HAND;
    }

    /**
     * 拦截废弃的 NetherReactorEffecstProcedure，防止外部误调用触发已删除进度空指针与空气物品刷出崩溃。
     */
    public static void guardDeadNetherReactorProcedure() {
        if (WARNED_DEAD_REACTOR.compareAndSet(false, true)) {
            NetherificBugFixMod.LOGGER.warn("Blocked execution of unfinished NetherReactorEffecstProcedure to prevent deleted advancement NPE and invalid loot tags.");
        }
    }

    /**
     * 复制两个方块状态之间的同名方块属性，兼容原模组块替换时保持朝向等状态。
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState copySharedBlockProperties(BlockState source, BlockState target) {
        BlockState result = target;
        for (Map.Entry<Property<?>, Comparable<?>> entry : source.getValues().entrySet()) {
            Property<?> targetProp = result.getBlock().getStateDefinition().getProperty(entry.getKey().getName());
            if (targetProp != null && result.hasProperty(targetProp)) {
                try {
                    result = result.setValue((Property) targetProp, (Comparable) entry.getValue());
                } catch (Exception ignored) {
                }
            }
        }
        return result;
    }
}
