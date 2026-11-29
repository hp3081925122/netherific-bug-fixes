package com.hp.netherificbugfix.client;

import net.mcreator.nourishednether.init.NourishedNetherModParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * 丰饶下界客户端纹理常量缓存与粒子生成辅助类。
 * 本类仅引用双端通用的 Minecraft 类型，保证在专用服务端加载时不会触发客户端类缺失异常。
 */
public final class NetherificClientHelper {
    // 灵魂熔炉界面背景与覆盖层纹理缓存（避免每帧重复构造 ResourceLocation）
    public static final ResourceLocation TRANSMUTATION_TABLE_TEXTURE =
            new ResourceLocation("nourished_nether", "textures/screens/transmutation_table_gui.png");
    public static final ResourceLocation SOUL_FLAME_SMALL_TEXTURE =
            new ResourceLocation("nourished_nether", "textures/screens/soul_flame_small.png");
    public static final ResourceLocation SOUL_GAUGE_7_TEXTURE =
            new ResourceLocation("nourished_nether", "textures/screens/soul_gauge_7.png");
    public static final ResourceLocation GUI_ARROW_TEXTURE =
            new ResourceLocation("nourished_nether", "textures/screens/gui_arrow.png");
    public static final ResourceLocation SOUL_QUARTZ_OUTLINE_TEXTURE =
            new ResourceLocation("nourished_nether", "textures/screens/soul_quartz_outline.png");
    public static final ResourceLocation BUTTON_SOUL_CONVERSION_TEXTURE =
            new ResourceLocation("nourished_nether", "textures/screens/atlas/imagebutton_soul_conversion.png");

    private NetherificClientHelper() {
    }

    /**
     * 在客户端随机刻为鬼魂花生成本地灵魂粒子，修复原版误判 ServerLevel 导致粒子完全不显示的问题。
     */
    public static void spawnGhoulflowerParticle(LevelAccessor world, double x, double y, double z) {
        if (world == null || !world.isClientSide()) {
            return;
        }
        RandomSource random = world.getRandom();
        if (random.nextDouble() < 0.2D) {
            for (int i = 0; i < 3; i++) {
                double px = x + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
                double py = y + random.nextDouble() * 0.6D;
                double pz = z + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
                double vx = (random.nextDouble() - 0.5D) * 0.04D;
                double vy = 0.03D + random.nextDouble() * 0.05D;
                double vz = (random.nextDouble() - 0.5D) * 0.04D;
                world.addParticle(ParticleTypes.SOUL, px, py, pz, vx, vy, vz);
            }
        }
    }

    /**
     * 在客户端生成玄武岩火山灰扬尘粒子，修复原版仅检测正方向速度和服务端玩家速度恒为零的问题，同时消除无意义发包。
     */
    public static void spawnBasaltAshWalkParticle(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (world == null || !world.isClientSide() || entity == null) {
            return;
        }
        Vec3 motion = entity.getDeltaMovement();
        boolean moving = Math.abs(motion.x) > 1.0E-3D
                || Math.abs(motion.z) > 1.0E-3D
                || Math.abs(entity.walkDist - entity.walkDistO) > 1.0E-4F;
        if (!moving) {
            return;
        }
        RandomSource random = world.getRandom();
        if (random.nextDouble() < 0.2D) {
            double px = x + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
            double py = y + 1.0D + random.nextDouble() * 0.2D;
            double pz = z + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
            double vx = (random.nextDouble() - 0.5D) * 0.08D;
            double vy = 0.04D + random.nextDouble() * 0.06D;
            double vz = (random.nextDouble() - 0.5D) * 0.08D;
            world.addParticle(NourishedNetherModParticleTypes.BASALT_DUST.get(), px, py, pz, vx, vy, vz);
        }
    }

    /**
     * 在客户端为灵质块生成滴落粒子，复用世界随机源以消除频繁创建 RandomSource 的堆内存分配。
     */
    public static void spawnEctoplasmParticle(LevelAccessor world, double x, double y, double z) {
        if (world == null || !world.isClientSide()) {
            return;
        }
        RandomSource random = world.getRandom();
        if (random.nextInt(25) == 0 && world.isEmptyBlock(BlockPos.containing(x, y - 1.0D, z))) {
            world.addParticle(
                    NourishedNetherModParticleTypes.ECTOPLASM_DRIP.get(),
                    x + random.nextDouble(),
                    y + random.nextDouble(),
                    z + random.nextDouble(),
                    0.0D,
                    0.3D,
                    0.0D
            );
        }
    }
}
