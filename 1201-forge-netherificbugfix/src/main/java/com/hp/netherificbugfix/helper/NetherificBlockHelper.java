package com.hp.netherificbugfix.helper;

import net.mcreator.nourishednether.block.BasaltAshBlock;
import net.mcreator.nourishednether.block.ChiseledWarpedNetherBricksBlock;
import net.mcreator.nourishednether.block.CrackedQuartzBricksBlock;
import net.mcreator.nourishednether.block.CrackedSmoothBasaltBricksBlock;
import net.mcreator.nourishednether.block.CrackedSoulQuartzBricksBlock;
import net.mcreator.nourishednether.block.EctoplasmBlockActiveBlock;
import net.mcreator.nourishednether.block.EctoplasmBlockBlock;
import net.mcreator.nourishednether.block.GhostlySoulSludgeBlock;
import net.mcreator.nourishednether.block.NecroniumBlockBlock;
import net.mcreator.nourishednether.block.NetherReactorCoreBlock;
import net.mcreator.nourishednether.block.NetherReactorRodBlock;
import net.mcreator.nourishednether.block.NetherrackSlabBlock;
import net.mcreator.nourishednether.block.NetherrackStairsBlock;
import net.mcreator.nourishednether.block.NetherrackWallBlock;
import net.mcreator.nourishednether.block.QuartzBrickSlabBlock;
import net.mcreator.nourishednether.block.QuartzBrickStairsBlock;
import net.mcreator.nourishednether.block.QuartzBrickWallBlock;
import net.mcreator.nourishednether.block.QuartzWallBlock;
import net.mcreator.nourishednether.block.SmoothBasaltBrickSlabBlock;
import net.mcreator.nourishednether.block.SmoothBasaltBrickStairsBlock;
import net.mcreator.nourishednether.block.SmoothBasaltBrickWallBlock;
import net.mcreator.nourishednether.block.SmoothBasaltBricksBlock;
import net.mcreator.nourishednether.block.SmoothBasaltSlabBlock;
import net.mcreator.nourishednether.block.SmoothBasaltStairsBlock;
import net.mcreator.nourishednether.block.SmoothBasaltWallBlock;
import net.mcreator.nourishednether.block.SmoothQuartzStairsBlock;
import net.mcreator.nourishednether.block.SoulSludgeBlock;
import net.mcreator.nourishednether.block.TransmutationTableBlock;
import net.mcreator.nourishednether.block.WarpedBrickStairsBlock;
import net.mcreator.nourishednether.block.WitherBoneBlockBlock;
import net.mcreator.nourishednether.init.NourishedNetherModBlocks;
import net.mcreator.nourishednether.procedures.AshSpawnerAdditionalGenerationConditionProcedure;
import net.mcreator.nourishednether.procedures.AshSpawnerOnStructureInstanceGeneratedProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.MapColor;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 丰饶下界方块属性、地图色、光照、鬼魂花存活条件与玄武岩灰烬安全世界生成辅助工具类。
 * 供各 Mixin 类统一调用，避免在 Mixin 类内暴露公共静态成员或引入早于注册阶段的静态依赖。
 */
public final class NetherificBlockHelper {
    /** 平滑玄武岩台阶、楼梯、墙修正后的标准硬度（原版平滑玄武岩为 1.25F）。 */
    public static final float SMOOTH_BASALT_DESTROY_TIME = 1.25F;
    /** 平滑玄武岩台阶、楼梯、墙修正后的标准防爆抗性（原版平滑玄武岩为 4.2F）。 */
    public static final float SMOOTH_BASALT_EXPLOSION_RESISTANCE = 4.2F;

    /** 玄武岩灰烬安全扩散扫描半径（严格限制在已加载区块内，避免 32768 格级联生成卡顿）。 */
    private static final int ASH_SPAWNER_RADIUS_XZ = 12;
    private static final int ASH_SPAWNER_RADIUS_Y = 12;
    /** 下界安全高度边界，避免触及底部基岩层与顶部基岩屋顶。 */
    private static final int SAFE_SPAWNER_MIN_Y = 5;
    private static final int SAFE_SPAWNER_MAX_Y = 120;

    private static final TagKey<Block> TAG_SOUL_WEED_VALID =
            BlockTags.create(new ResourceLocation("forge", "soul_weed_valid"));
    private static final TagKey<Block> TAG_ASH_REPLACEABLE =
            BlockTags.create(new ResourceLocation("forge", "ash_replaceable"));
    private static final ResourceLocation ASH_SPAWNER_TEMPLATE_ID =
            new ResourceLocation("nourished_nether", "basalt_ash_spawner");

    /**
     * 全部 26 个缺失地图色的可见方块 + 1 个地图色错配方块（雕纹诡异下界砖）的精确映射表。
     * 刻意排除透明不可见占位方块 BasaltAshSpawnerBlock，使其保持 MapColor.NONE。
     */
    private static final Map<Class<?>, MapColor> MAP_COLOR_OVERRIDES = buildMapColorOverrides();

    private NetherificBlockHelper() {
    }

    private static Map<Class<?>, MapColor> buildMapColorOverrides() {
        Map<Class<?>, MapColor> map = new IdentityHashMap<>(32);
        // 火山灰
        map.put(BasaltAshBlock.class, MapColor.CLAY);
        // 石英砖与石英建筑方块
        map.put(CrackedQuartzBricksBlock.class, MapColor.QUARTZ);
        map.put(QuartzBrickSlabBlock.class, MapColor.QUARTZ);
        map.put(QuartzBrickStairsBlock.class, MapColor.QUARTZ);
        map.put(QuartzBrickWallBlock.class, MapColor.QUARTZ);
        map.put(QuartzWallBlock.class, MapColor.QUARTZ);
        // 注意：SmoothQuartzStairsBlock 在原模组中实际继承 WallBlock 并注册为 smooth_quartz_wall
        map.put(SmoothQuartzStairsBlock.class, MapColor.QUARTZ);
        // 玄武岩系、灵魂熔炉与凋灵骨块
        map.put(CrackedSmoothBasaltBricksBlock.class, MapColor.COLOR_BLACK);
        map.put(SmoothBasaltBricksBlock.class, MapColor.COLOR_BLACK);
        map.put(SmoothBasaltBrickSlabBlock.class, MapColor.COLOR_BLACK);
        map.put(SmoothBasaltBrickStairsBlock.class, MapColor.COLOR_BLACK);
        map.put(SmoothBasaltBrickWallBlock.class, MapColor.COLOR_BLACK);
        map.put(TransmutationTableBlock.class, MapColor.COLOR_BLACK);
        map.put(WitherBoneBlockBlock.class, MapColor.COLOR_BLACK);
        // 灵魂石英与灵质块
        map.put(CrackedSoulQuartzBricksBlock.class, MapColor.DIAMOND);
        map.put(EctoplasmBlockBlock.class, MapColor.DIAMOND);
        map.put(EctoplasmBlockActiveBlock.class, MapColor.DIAMOND);
        // 灵魂淤泥与富集灵魂淤泥
        map.put(GhostlySoulSludgeBlock.class, MapColor.COLOR_BROWN);
        map.put(SoulSludgeBlock.class, MapColor.COLOR_BROWN);
        // 死灵金属块
        map.put(NecroniumBlockBlock.class, MapColor.COLOR_CYAN);
        // 下界岩衍生方块与下界反应堆核心
        map.put(NetherrackSlabBlock.class, MapColor.NETHER);
        map.put(NetherrackStairsBlock.class, MapColor.NETHER);
        map.put(NetherrackWallBlock.class, MapColor.NETHER);
        map.put(NetherReactorCoreBlock.class, MapColor.NETHER);
        // 下界反应堆柱
        map.put(NetherReactorRodBlock.class, MapColor.COLOR_GRAY);
        // 诡异砖楼梯与地图色错配的雕纹诡异下界砖
        map.put(WarpedBrickStairsBlock.class, MapColor.COLOR_BLUE);
        map.put(ChiseledWarpedNetherBricksBlock.class, MapColor.COLOR_BLUE);
        return Collections.unmodifiableMap(map);
    }

    /**
     * 获取指定方块推荐补齐或修正后的地图色；无需修改时返回 null。
     */
    public static MapColor getRecommendedMapColor(BlockBehaviour block) {
        return block == null ? null : MAP_COLOR_OVERRIDES.get(block.getClass());
    }

    /**
     * 判断方块是否属于硬度与爆炸抗性写反的平滑玄武岩台阶、楼梯或墙。
     */
    public static boolean shouldFixSmoothBasaltStrength(BlockBehaviour block) {
        return block instanceof SmoothBasaltSlabBlock
                || block instanceof SmoothBasaltStairsBlock
                || block instanceof SmoothBasaltWallBlock;
    }

    /**
     * 判断方块是否应补齐 requiresCorrectToolForDrops（死灵金属块）。
     */
    public static boolean shouldRequireCorrectTool(BlockBehaviour block) {
        return block instanceof NecroniumBlockBlock;
    }

    /**
     * 判断方块是否应移除无意义的随机刻标记（灵魂淤泥未覆写 randomTick）。
     */
    public static boolean shouldDisableRandomTicks(BlockBehaviour block) {
        return block instanceof SoulSludgeBlock;
    }

    /**
     * 按原版 BlockBehaviour#getLightBlock 逻辑计算方块遮光等级，恢复双半砖与楼梯的正确遮光。
     */
    public static int computeVanillaLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        if (state.isSolidRender(level, pos)) {
            return level != null ? level.getMaxLightLevel() : 15;
        }
        return state.propagatesSkylightDown(level, pos) ? 0 : 1;
    }

    /**
     * 判断鬼魂花能否种植或自然生成在指定底部方块上。
     * 兼容 #forge:soul_weed_valid、灵魂沙、灵魂土、灵魂淤泥、富集灵魂淤泥以及原版泥土与耕地。
     */
    public static boolean canGhoulflowerSurviveOn(BlockState groundState) {
        if (groundState == null) {
            return false;
        }
        if (groundState.is(TAG_SOUL_WEED_VALID)
                || groundState.is(Blocks.SOUL_SAND)
                || groundState.is(Blocks.SOUL_SOIL)
                || groundState.is(BlockTags.DIRT)
                || groundState.is(Blocks.FARMLAND)) {
            return true;
        }
        if (NourishedNetherModBlocks.SOUL_SLUDGE.isPresent()
                && groundState.is(NourishedNetherModBlocks.SOUL_SLUDGE.get())) {
            return true;
        }
        return NourishedNetherModBlocks.RICH_SOUL_SLUDGE.isPresent()
                && groundState.is(NourishedNetherModBlocks.RICH_SOUL_SLUDGE.get());
    }

    /**
     * 校验玄武岩灰烬生成器结构的安全生成条件：
     * 必须处于下界安全高度 (5, 120) 内，且目标格与上方一格均为空气，防止破坏基岩屋顶或实心方块。
     */
    public static boolean canGenerateAshSpawnerAt(LevelAccessor world, double x, double y, double z) {
        if (world == null || y <= SAFE_SPAWNER_MIN_Y || y >= SAFE_SPAWNER_MAX_Y) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        int py = pos.getY();
        if (py <= SAFE_SPAWNER_MIN_Y || py >= SAFE_SPAWNER_MAX_Y) {
            return false;
        }
        return world.isEmptyBlock(pos) && world.isEmptyBlock(pos.above());
    }

    /**
     * 安全执行玄武岩灰烬扩散生成：
     * 仅在服务端运行，严格限制于已加载区块内，避免级联区块加载、基岩破坏、客户端幽灵块与大规模落沙雪崩。
     */
    public static void runSafeAshSpawner(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.isClientSide()) {
            return;
        }
        BlockPos center = BlockPos.containing(x, y, z);
        if (!world.hasChunk(center.getX() >> 4, center.getZ() >> 4)) {
            return;
        }
        WorldGenRegion genRegion = world instanceof WorldGenRegion region ? region : null;
        if (genRegion != null && !genRegion.ensureCanWrite(center)) {
            return;
        }

        Block ashyBasaltBlock = NourishedNetherModBlocks.ASHY_BASALT.isPresent()
                ? NourishedNetherModBlocks.ASHY_BASALT.get() : null;
        Block ashBlock = NourishedNetherModBlocks.ASH.isPresent()
                ? NourishedNetherModBlocks.ASH.get() : null;
        Block spawnerBlock = NourishedNetherModBlocks.BASALT_ASH_SPAWNER.isPresent()
                ? NourishedNetherModBlocks.BASALT_ASH_SPAWNER.get() : null;
        if (ashyBasaltBlock == null || ashBlock == null) {
            return;
        }

        BlockState ashyBasaltState = ashyBasaltBlock.defaultBlockState();
        BlockState ashState = ashBlock.defaultBlockState();
        RandomSource random = world.getRandom();

        int cx = center.getX();
        int cy = center.getY();
        int cz = center.getZ();

        // 限制扫描纵坐标在 (1, 120) 且距世界建筑上下界各保留至少 1 格余量
        int minY = Math.max(cy - ASH_SPAWNER_RADIUS_Y, Math.max(world.getMinBuildHeight() + 2, 2));
        int maxY = Math.min(cy + ASH_SPAWNER_RADIUS_Y, Math.min(world.getMaxBuildHeight() - 2, SAFE_SPAWNER_MAX_Y - 1));

        if (minY <= maxY) {
            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
            int lastChunkX = Integer.MIN_VALUE;
            int lastChunkZ = Integer.MIN_VALUE;
            boolean chunkLoaded = false;

            for (int dx = -ASH_SPAWNER_RADIUS_XZ; dx <= ASH_SPAWNER_RADIUS_XZ; dx++) {
                int bx = cx + dx;
                int chunkX = bx >> 4;
                for (int dz = -ASH_SPAWNER_RADIUS_XZ; dz <= ASH_SPAWNER_RADIUS_XZ; dz++) {
                    int bz = cz + dz;
                    int chunkZ = bz >> 4;

                    // 每列按区块缓存加载状态，绝不触碰未加载区块
                    if (chunkX != lastChunkX || chunkZ != lastChunkZ) {
                        lastChunkX = chunkX;
                        lastChunkZ = chunkZ;
                        chunkLoaded = world.hasChunk(chunkX, chunkZ);
                    }
                    if (!chunkLoaded) {
                        continue;
                    }

                    for (int by = minY; by <= maxY; by++) {
                        mutable.set(bx, by, bz);
                        if (genRegion != null && !genRegion.ensureCanWrite(mutable)) {
                            continue;
                        }
                        BlockState state = world.getBlockState(mutable);
                        if (state.isAir()) {
                            continue;
                        }

                        boolean isBasalt = state.is(Blocks.BASALT);
                        boolean isAshReplaceable = !isBasalt && state.is(TAG_ASH_REPLACEABLE);
                        if (!isBasalt && !isAshReplaceable) {
                            continue;
                        }
                        // 绝不替换任何不可破坏方块
                        if (state.getDestroySpeed(world, mutable) < 0.0F) {
                            continue;
                        }
                        // 维持原版 1/3 的随机分布密度
                        if (random.nextInt(3) != 0) {
                            continue;
                        }

                        // 仅替换顶部暴露在空气下的表层方块
                        mutable.set(bx, by + 1, bz);
                        if (!world.isEmptyBlock(mutable)) {
                            continue;
                        }

                        if (isBasalt) {
                            mutable.set(bx, by, bz);
                            // 使用 flag = 2 同步客户端并避免大规模邻居更新风暴
                            world.setBlock(mutable.immutable(), ashyBasaltState, Block.UPDATE_CLIENTS);
                        } else {
                            // 火山灰为重力方块，仅在正下方具备稳固支撑时放置，防止大面积坠落卡顿
                            mutable.set(bx, by - 1, bz);
                            BlockState belowState = world.getBlockState(mutable);
                            if (FallingBlock.isFree(belowState) || !belowState.isFaceSturdy(world, mutable, Direction.UP)) {
                                continue;
                            }
                            mutable.set(bx, by, bz);
                            world.setBlock(mutable.immutable(), ashState, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }

        // 仅当中心仍为占位方块自身时才清除，绝不误删基岩或其他方块
        if (spawnerBlock != null && world.getBlockState(center).is(spawnerBlock)) {
            world.setBlock(center, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /**
     * 安全执行 AshSpawnerFeature 世界生成：
     * 移除过期的实例级模板缓存与 getOrCreate，使用完整镜像/旋转与 WorldGenRegion 3x3 区块裁剪边界，
     * 并严格确保 spawnTo 处于安全高度且不覆盖基岩或实心方块。
     */
    public static boolean placeSafeAshSpawner(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel world = context.level();
        if (!Level.NETHER.equals(world.getLevel().dimension())) {
            return false;
        }

        Optional<StructureTemplate> optionalTemplate = world.getLevel().getStructureManager().get(ASH_SPAWNER_TEMPLATE_ID);
        if (optionalTemplate.isEmpty()) {
            return false;
        }
        StructureTemplate template = optionalTemplate.get();

        // 在 WorldGenRegion 场景下按 3x3 区块裁剪写入边界（防止越界写入触发警告或崩溃）
        WorldGenRegion genRegion = world instanceof WorldGenRegion region ? region : null;
        BoundingBox clampBox = null;
        if (genRegion != null) {
            ChunkPos centerChunk = genRegion.getCenter();
            int minX = (centerChunk.x - 1) << 4;
            int maxX = ((centerChunk.x + 1) << 4) + 15;
            int minZ = (centerChunk.z - 1) << 4;
            int maxZ = ((centerChunk.z + 1) << 4) + 15;
            clampBox = new BoundingBox(minX, world.getMinBuildHeight(), minZ, maxX, world.getMaxBuildHeight() - 1, maxZ);
        }

        RandomSource random = context.random();
        Mirror[] mirrors = Mirror.values();
        Rotation[] rotations = Rotation.values();
        int minBuildHeight = world.getMinBuildHeight();
        int minJ = Math.max(8 + minBuildHeight, SAFE_SPAWNER_MIN_Y - 4);
        int maxAllowedJ = SAFE_SPAWNER_MAX_Y - 6;

        boolean anyPlaced = false;
        int count = random.nextInt(5) + 2;
        BlockPos origin = context.origin();

        for (int a = 0; a < count; a++) {
            int i = origin.getX() + random.nextInt(16);
            int k = origin.getZ() + random.nextInt(16);
            int height = world.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, i, k);
            int maxJ = Math.min(Math.max(height, 9 + minBuildHeight), maxAllowedJ);
            if (maxJ < minJ) {
                continue;
            }

            int j = Mth.nextInt(random, minJ, maxJ);
            BlockPos basePos = new BlockPos(i, j, k);
            if (genRegion != null && !genRegion.ensureCanWrite(basePos)) {
                continue;
            }
            if (!world.getBlockState(basePos).is(Blocks.BASALT)) {
                continue;
            }

            BlockPos spawnTo = new BlockPos(i, j + 5, k);
            int spawnY = spawnTo.getY();
            if (spawnY <= SAFE_SPAWNER_MIN_Y || spawnY >= SAFE_SPAWNER_MAX_Y) {
                continue;
            }
            if (genRegion != null && !genRegion.ensureCanWrite(spawnTo)) {
                continue;
            }

            // 仅在目标点本身为空气或可替换方块时生成，绝不覆写基岩、远古残骸或实心方块
            BlockState existingAtSpawn = world.getBlockState(spawnTo);
            if (!existingAtSpawn.isAir() && !existingAtSpawn.canBeReplaced()) {
                continue;
            }

            double x = spawnTo.getX();
            double y = spawnY;
            double z = spawnTo.getZ();
            if (!AshSpawnerAdditionalGenerationConditionProcedure.execute(world, x, y, z)) {
                continue;
            }

            StructurePlaceSettings settings = new StructurePlaceSettings()
                    .setMirror(mirrors[random.nextInt(mirrors.length)])
                    .setRotation(rotations[random.nextInt(rotations.length)])
                    .setRandom(random)
                    .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK)
                    .setIgnoreEntities(false);
            if (clampBox != null) {
                settings.setBoundingBox(clampBox);
            }

            if (template.placeInWorld(world, spawnTo, spawnTo, settings, random, Block.UPDATE_CLIENTS)) {
                AshSpawnerOnStructureInstanceGeneratedProcedure.execute(world, x, y, z);
                anyPlaced = true;
            }
        }

        return anyPlaced;
    }
}
