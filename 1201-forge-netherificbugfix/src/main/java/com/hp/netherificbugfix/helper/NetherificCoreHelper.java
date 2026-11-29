package com.hp.netherificbugfix.helper;

import com.hp.netherificbugfix.NetherificBugFixMod;
import com.hp.netherificbugfix.client.NetherificClientVariablesBridge;
import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.item.FixedNecroniumAxeItem;
import com.hp.netherificbugfix.item.FixedNecroniumHoeItem;
import com.hp.netherificbugfix.item.FixedNecroniumShovelItem;
import net.mcreator.nourishednether.NourishedNetherMod;
import net.mcreator.nourishednether.init.NourishedNetherModBlocks;
import net.mcreator.nourishednether.init.NourishedNetherModItems;
import net.mcreator.nourishednether.init.NourishedNetherModParticleTypes;
import net.mcreator.nourishednether.network.NourishedNetherModVariables;
import net.mcreator.nourishednether.procedures.TransmutationProcedure;
import net.mcreator.nourishednether.world.inventory.TransmutationTableGuiMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

/**
 * 核心框架、玩家变量、灵魂熔炉容器安全、方块实体与工具物品的公共辅助实现。
 * 所有供 Mixin 调用的静态逻辑与常量均集中于此，避免在 Mixin 类内声明公开静态成员。
 */
public final class NetherificCoreHelper {
    // 串行化网络消息 ID 递增与注册的同步锁
    public static final Object NETWORK_LOCK = new Object();

    // 灵魂熔炉固定槽位数组缓存，避免漏斗每 tick 触发 IntStream 堆分配
    public static final int[] SOUL_FORGE_SLOTS = {0, 1, 2};

    // 下界反应堆核心零槽位数组缓存
    public static final int[] EMPTY_SLOTS = {};

    // 灵魂熔炉可炼成原料标签缓存
    public static final TagKey<Item> TRANSMUTATABLE_ITEMS_TAG = ItemTags.create(
            new ResourceLocation("nourished_nether", "transmutatable_items")
    );

    // 修复后的死灵金属工具等级定义（统一 956 耐久并支持死灵金属锭修复）
    public static final Tier NECRONIUM_TIER = new Tier() {
        @Override
        public int getUses() {
            return 956;
        }

        @Override
        public float getSpeed() {
            return 7.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 2.0F;
        }

        @Override
        public int getLevel() {
            return 3;
        }

        @Override
        public int getEnchantmentValue() {
            return 2;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return NourishedNetherModItems.NECRONIUM_INGOT.isPresent()
                    ? Ingredient.of(NourishedNetherModItems.NECRONIUM_INGOT.get())
                    : Ingredient.EMPTY;
        }
    };

    // 跨线程安全入队缓冲与服务端主线程活动任务列表
    private static final ConcurrentLinkedQueue<ScheduledTask> INCOMING_WORK_QUEUE = new ConcurrentLinkedQueue<>();
    private static final List<ScheduledTask> ACTIVE_WORK_TASKS = new ArrayList<>();

    static {
        NetherificBugFixMod.registerServerStopHook(NetherificCoreHelper::clearServerWorkQueue);
    }

    private NetherificCoreHelper() {
    }

    /**
     * 安全登记延迟服务端任务：严格校验服务端线程组、下限钳制为 1 tick，防止永久泄漏与跨线程污染。
     */
    public static void queueServerWork(int tick, Runnable action) {
        if (action == null) {
            return;
        }
        if (Thread.currentThread().getThreadGroup() != SidedThreadGroups.SERVER) {
            NetherificBugFixMod.LOGGER.debug("Ignored NourishedNether queueServerWork call from non-server thread: {}", Thread.currentThread().getName());
            return;
        }
        int safeTicks = Math.max(1, tick);
        INCOMING_WORK_QUEUE.add(new ScheduledTask(action, safeTicks));
    }

    /**
     * 以 O(N) 原地压缩方式推进并执行到期服务端任务，单任务异常独立隔离，不阻断服务端主循环。
     */
    public static void tickServerWorkQueue(TickEvent.ServerTickEvent event) {
        if (event == null || event.phase != TickEvent.Phase.END) {
            return;
        }
        List<Runnable> readyActions = null;
        synchronized (ACTIVE_WORK_TASKS) {
            ScheduledTask incoming;
            while ((incoming = INCOMING_WORK_QUEUE.poll()) != null) {
                ACTIVE_WORK_TASKS.add(incoming);
            }
            if (ACTIVE_WORK_TASKS.isEmpty()) {
                return;
            }
            int writeIndex = 0;
            for (int readIndex = 0; readIndex < ACTIVE_WORK_TASKS.size(); readIndex++) {
                ScheduledTask task = ACTIVE_WORK_TASKS.get(readIndex);
                task.remainingTicks--;
                if (task.remainingTicks <= 0) {
                    if (readyActions == null) {
                        readyActions = new ArrayList<>();
                    }
                    readyActions.add(task.action);
                } else {
                    if (writeIndex != readIndex) {
                        ACTIVE_WORK_TASKS.set(writeIndex, task);
                    }
                    writeIndex++;
                }
            }
            if (writeIndex < ACTIVE_WORK_TASKS.size()) {
                ACTIVE_WORK_TASKS.subList(writeIndex, ACTIVE_WORK_TASKS.size()).clear();
            }
        }
        if (readyActions != null) {
            for (Runnable action : readyActions) {
                try {
                    action.run();
                } catch (Throwable t) {
                    NetherificBugFixMod.LOGGER.error("Exception while executing queued NourishedNether server work", t);
                }
            }
        }
    }

    /**
     * 停服时彻底清空延迟任务队列，避免单人切档时残留旧世界引用。
     */
    public static void clearServerWorkQueue() {
        INCOMING_WORK_QUEUE.clear();
        synchronized (ACTIVE_WORK_TASKS) {
            ACTIVE_WORK_TASKS.clear();
        }
    }

    /**
     * 将并行阶段的 FMLCommonSetupEvent 网络包注册封装到主线程队列并加锁串行执行。
     */
    public static void enqueueNetworkRegistration(FMLCommonSetupEvent event, Runnable registrationTask) {
        if (event == null || registrationTask == null) {
            return;
        }
        event.enqueueWork(() -> {
            synchronized (NETWORK_LOCK) {
                registrationTask.run();
            }
        });
    }

    /**
     * 安全复制死亡相关的玩家变量：使用 reviveCaps/invalidateCaps，仅在真正死亡克隆时深拷贝物品栈。
     */
    public static void clonePlayerVariables(PlayerEvent.Clone event) {
        if (event == null) {
            return;
        }
        Player originalPlayer = event.getOriginal();
        Player newPlayer = event.getEntity();
        if (originalPlayer == null || newPlayer == null
                || originalPlayer instanceof FakePlayer
                || newPlayer instanceof FakePlayer) {
            return;
        }
        // necronomichand 与 postmortem 均为死亡重生专属状态，非死亡克隆（如从末地传送门返回）不沿用
        if (!event.isWasDeath()) {
            return;
        }
        originalPlayer.reviveCaps();
        try {
            originalPlayer.getCapability(NourishedNetherModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(original ->
                    newPlayer.getCapability(NourishedNetherModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(clone -> {
                        clone.necronomichand = original.necronomichand == null || original.necronomichand.isEmpty()
                                ? ItemStack.EMPTY
                                : original.necronomichand.copy();
                        clone.postmortem = original.postmortem;
                    })
            );
        } finally {
            originalPlayer.invalidateCaps();
        }
    }

    /**
     * 安全向真实服务端玩家同步玩家变量，过滤 FakePlayer 及尚未建立连接的对象。
     */
    public static void syncPlayerVariables(NourishedNetherModVariables.PlayerVariables variables, Entity entity) {
        if (variables == null) {
            return;
        }
        if (entity instanceof ServerPlayer serverPlayer
                && !(serverPlayer instanceof FakePlayer)
                && serverPlayer.connection != null
                && serverPlayer.connection.connection != null
                && serverPlayer.connection.connection.channel() != null
                && serverPlayer.connection.connection.isConnected()) {
            NourishedNetherMod.PACKET_HANDLER.send(
                    PacketDistributor.PLAYER.with(() -> serverPlayer),
                    new NourishedNetherModVariables.PlayerVariablesSyncMessage(variables)
            );
        }
    }

    /**
     * 带类型与空值保护的玩家变量 NBT 反序列化逻辑。
     */
    public static void readPlayerVariablesNBT(NourishedNetherModVariables.PlayerVariables variables, Tag tag) {
        if (variables == null) {
            return;
        }
        if (!(tag instanceof CompoundTag nbt)) {
            variables.necronomichand = ItemStack.EMPTY;
            variables.postmortem = false;
            return;
        }
        variables.necronomichand = nbt.contains("necronomichand", Tag.TAG_COMPOUND)
                ? ItemStack.of(nbt.getCompound("necronomichand"))
                : ItemStack.EMPTY;
        variables.postmortem = nbt.getBoolean("postmortem");
    }

    /**
     * 安全处理客户端玩家变量同步包，经由 DistExecutor 隔离客户端类并校验本地玩家非空。
     */
    public static void handlePlayerVariablesSync(
            NourishedNetherModVariables.PlayerVariablesSyncMessage message,
            Supplier<NetworkEvent.Context> contextSupplier
    ) {
        if (contextSupplier == null) {
            return;
        }
        NetworkEvent.Context context = contextSupplier.get();
        if (context == null) {
            return;
        }
        context.enqueueWork(() -> {
            if (message != null
                    && message.data != null
                    && !context.getDirection().getReceptionSide().isServer()) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                        NetherificClientVariablesBridge.applySyncedPlayerVariables(message.data));
            }
        });
        context.setPacketHandled(true);
    }

    /**
     * 服务端严格校验灵魂熔炉按钮发包权限：核对发送者、容器类型、绑定坐标与有效交互距离。
     */
    public static void handleSoulForgeButtonAction(Player entity, int buttonID, int x, int y, int z) {
        if (!(entity instanceof ServerPlayer serverPlayer)
                || serverPlayer instanceof FakePlayer
                || serverPlayer.isSpectator()) {
            return;
        }
        if (buttonID != 0) {
            return;
        }
        if (!(serverPlayer.containerMenu instanceof TransmutationTableGuiMenu menu)) {
            return;
        }
        if (menu.x != x || menu.y != y || menu.z != z) {
            return;
        }
        if (!menu.stillValid(serverPlayer)) {
            return;
        }
        Level world = serverPlayer.level();
        BlockPos pos = new BlockPos(x, y, z);
        if (!world.hasChunkAt(pos) || !world.getBlockState(pos).is(NourishedNetherModBlocks.SOUL_FORGE.get())) {
            return;
        }
        if (serverPlayer.distanceToSqr(x + 0.5D, y + 0.5D, z + 0.5D) > 64.0D) {
            return;
        }
        TransmutationProcedure.execute(world, (double) x, (double) y, (double) z, serverPlayer);
    }

    /**
     * 校验灵魂熔炉容器界面是否仍处于有效可交互状态（同维度、绑定、方块存在且距离不超过 8 格）。
     */
    public static boolean isSoulForgeMenuStillValid(TransmutationTableGuiMenu menu, boolean bound, Player player) {
        if (menu == null || player == null || !player.isAlive() || !bound) {
            return false;
        }
        Level level = menu.world;
        if (level == null || player.level() != level) {
            return false;
        }
        BlockPos pos = new BlockPos(menu.x, menu.y, menu.z);
        if (!level.hasChunkAt(pos)) {
            return false;
        }
        if (!level.getBlockState(pos).is(NourishedNetherModBlocks.SOUL_FORGE.get())) {
            return false;
        }
        return player.distanceToSqr(menu.x + 0.5D, menu.y + 0.5D, menu.z + 0.5D) <= 64.0D;
    }

    /**
     * 判断物品是否为灵魂熔炉合法燃料（灵魂石英或灵魂石英块）。
     */
    public static boolean isValidSoulForgeFuel(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.is(NourishedNetherModItems.SOUL_QUARTZ.get())
                || stack.is(NourishedNetherModBlocks.SOUL_QUARTZ_BLOCK.get().asItem());
    }

    /**
     * 灵魂熔炉各槽位允许放入物品规则：0 为燃料槽、1 为可炼成原料槽、2 为纯输出槽。
     */
    public static boolean canPlaceInSoulForge(int index, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (index == 0) {
            return isValidSoulForgeFuel(stack);
        }
        if (index == 1) {
            return stack.is(TRANSMUTATABLE_ITEMS_TAG);
        }
        return false;
    }

    /**
     * 当灵魂熔炉容器处于未绑定临时库存状态关闭时，返还全部残留槽位（补齐原版漏返的 0/1 号槽）。
     */
    public static void returnUnboundSlots(ServerPlayer serverPlayer, IItemHandler internal) {
        if (serverPlayer == null || internal == null) {
            return;
        }
        boolean keepInInventory = serverPlayer.isAlive() && !serverPlayer.hasDisconnected();
        for (int i = 0; i < internal.getSlots(); i++) {
            ItemStack existing = internal.getStackInSlot(i);
            if (existing.isEmpty()) {
                continue;
            }
            ItemStack extracted = internal.extractItem(i, existing.getCount(), false);
            if (extracted.isEmpty()) {
                continue;
            }
            if (keepInInventory) {
                serverPlayer.getInventory().placeItemBackInInventory(extracted);
            } else {
                serverPlayer.drop(extracted, false);
            }
        }
    }

    /**
     * 在物品注册阶段将死灵斧、死灵锹、死灵锄重定向为真正对应工具基类的修复实现。
     */
    public static Supplier<? extends Item> wrapItemSupplier(String name, Supplier<? extends Item> original) {
        if ("necronium_axe".equals(name)) {
            return () -> NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()
                    ? new FixedNecroniumAxeItem()
                    : original.get();
        }
        if ("necronium_shovel".equals(name)) {
            return () -> NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()
                    ? new FixedNecroniumShovelItem()
                    : original.get();
        }
        if ("necronium_hoe".equals(name)) {
            return () -> NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()
                    ? new FixedNecroniumHoeItem()
                    : original.get();
        }
        return original;
    }

    /**
     * 为需要防火属性的方块物品（下界合金碎片块）补充 fireResistant 属性。
     */
    public static RegistryObject<Item> tryRegisterSpecialBlockItem(
            DeferredRegister<Item> registry,
            RegistryObject<Block> block
    ) {
        if (registry == null || block == null || block.getId() == null) {
            return null;
        }
        String path = block.getId().getPath();
        if ("netherite_scrap_block".equals(path)) {
            return registry.register(path, () -> {
                Item.Properties properties = new Item.Properties();
                if (NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
                    properties = properties.fireResistant();
                }
                return new BlockItem(block.get(), properties);
            });
        }
        return null;
    }

    /**
     * 修复灰烬团右键使用：使用实际交互手挥手并按端返回 sidedSuccess，阻止穿透触发副手或方块交互。
     */
    public static InteractionResultHolder<ItemStack> useAshLump(Level world, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (world instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    NourishedNetherModParticleTypes.BASALT_DUST.get(),
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    30,
                    1.0D,
                    1.0D,
                    1.0D,
                    0.1D
            );
            player.swing(hand, false);
        }
        player.getCooldowns().addCooldown(itemstack.getItem(), 200);
        if (!player.getAbilities().instabuild) {
            itemstack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(itemstack, world.isClientSide());
    }

    /**
     * 返回死灵工具“Afterlife”可本地化提示文本，关闭本地化开关时回退原模组字面量。
     */
    public static MutableComponent afterlifeTooltip() {
        if (NetherificBugFixConfig.isLocalizeHardcodedTextEnabled()) {
            return Component.translatable("tooltip.nourished_nether.afterlife");
        }
        return Component.literal("§bAfterlife");
    }

    /**
     * 返回灵魂熔炉可本地化标题文本，关闭本地化开关时回退原模组字面量。
     */
    public static MutableComponent soulForgeTitle() {
        if (NetherificBugFixConfig.isLocalizeHardcodedTextEnabled()) {
            return Component.translatable("container.nourished_nether.soul_forge");
        }
        return Component.literal("Soul Forge");
    }

    /**
     * 返回下界反应堆核心可本地化标题文本，关闭本地化开关时回退原模组字面量。
     */
    public static MutableComponent netherReactorTitle() {
        if (NetherificBugFixConfig.isLocalizeHardcodedTextEnabled()) {
            return Component.translatable("container.nourished_nether.nether_reactor_core");
        }
        return Component.literal("Nether Reactor Core");
    }

    /**
     * 服务端延迟任务条目。
     */
    private static final class ScheduledTask {
        final Runnable action;
        int remainingTicks;

        ScheduledTask(Runnable action, int remainingTicks) {
            this.action = action;
            this.remainingTicks = remainingTicks;
        }
    }
}
