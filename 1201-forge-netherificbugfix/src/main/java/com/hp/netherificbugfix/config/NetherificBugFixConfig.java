package com.hp.netherificbugfix.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Netherific Bug Fixes 通用与客户端配置定义。
 * 所有访问均通过安全封装方法在 SPEC 加载前提供合理默认值，防止类加载阶段或早于配置加载时抛异常。
 */
public final class NetherificBugFixConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ForgeConfigSpec.Builder commonBuilder = new ForgeConfigSpec.Builder();
        COMMON = new Common(commonBuilder);
        COMMON_SPEC = commonBuilder.build();

        ForgeConfigSpec.Builder clientBuilder = new ForgeConfigSpec.Builder();
        CLIENT = new Client(clientBuilder);
        CLIENT_SPEC = clientBuilder.build();
    }

    private NetherificBugFixConfig() {
    }

    public static boolean isCoreAndNetworkFixesEnabled() {
        return COMMON_SPEC.isLoaded() ? COMMON.coreAndNetworkFixesEnabled.get() : true;
    }

    public static boolean isSoulForgeAndToolsFixesEnabled() {
        return COMMON_SPEC.isLoaded() ? COMMON.soulForgeAndToolsFixesEnabled.get() : true;
    }

    public static boolean isNecroniumAndDeathFixesEnabled() {
        return COMMON_SPEC.isLoaded() ? COMMON.necroniumAndDeathFixesEnabled.get() : true;
    }

    public static boolean isBlockMapLightToolFixesEnabled() {
        return COMMON_SPEC.isLoaded() ? COMMON.blockMapLightToolFixesEnabled.get() : true;
    }

    public static boolean isWorldgenAndAshSpawnerFixesEnabled() {
        return COMMON_SPEC.isLoaded() ? COMMON.worldgenAndAshSpawnerFixesEnabled.get() : true;
    }

    public static boolean isClientRenderAndParticleFixesEnabled() {
        return CLIENT_SPEC.isLoaded() ? CLIENT.clientRenderAndParticleFixesEnabled.get() : true;
    }

    public static boolean isLocalizeHardcodedTextEnabled() {
        return CLIENT_SPEC.isLoaded() ? CLIENT.localizeHardcodedText.get() : true;
    }

    /**
     * 通用（服务端与单机）配置项。
     */
    public static final class Common {
        public final ForgeConfigSpec.BooleanValue coreAndNetworkFixesEnabled;
        public final ForgeConfigSpec.BooleanValue soulForgeAndToolsFixesEnabled;
        public final ForgeConfigSpec.BooleanValue necroniumAndDeathFixesEnabled;
        public final ForgeConfigSpec.BooleanValue blockMapLightToolFixesEnabled;
        public final ForgeConfigSpec.BooleanValue worldgenAndAshSpawnerFixesEnabled;

        Common(ForgeConfigSpec.Builder builder) {
            builder.push("core");
            coreAndNetworkFixesEnabled = builder
                    .comment("启用核心延迟队列、并行网络注册、玩家变量同步、容器权限与方块实体能力安全修复。")
                    .define("coreAndNetworkFixesEnabled", true);
            builder.pop();

            builder.push("gameplay");
            soulForgeAndToolsFixesEnabled = builder
                    .comment("启用灵魂熔炉防刷物/燃料修正、死灵斧锹锄真工具类与耐久/修复材料、疣猪兽肉挖掘速度与灵异猪排消耗修复。")
                    .define("soulForgeAndToolsFixesEnabled", true);
            necroniumAndDeathFixesEnabled = builder
                    .comment("启用死后图腾消费与死灵工具重生修复、死灵手持节流、静滞无重力/防飞行踢人保护、发光黑曜石/灵魂淤泥/耙取与奇异灵药修复。")
                    .define("necroniumAndDeathFixesEnabled", true);
            builder.pop();

            builder.push("blocks");
            blockMapLightToolFixesEnabled = builder
                    .comment("启用 83 方块标准标签挖掘、26 方块地图色补齐、20 方块光照修正、鬼魂花下界存活与平滑玄武岩硬度修正。")
                    .define("blockMapLightToolFixesEnabled", true);
            builder.pop();

            builder.push("worldgen");
            worldgenAndAshSpawnerFixesEnabled = builder
                    .comment("启用玄武岩灰烬生成器防级联区块生成卡顿、防下界基岩顶穿洞及 StructureFeature 模板与去重修复。")
                    .define("worldgenAndAshSpawnerFixesEnabled", true);
            builder.pop();
        }
    }

    /**
     * 客户端配置项。
     */
    public static final class Client {
        public final ForgeConfigSpec.BooleanValue clientRenderAndParticleFixesEnabled;
        public final ForgeConfigSpec.BooleanValue localizeHardcodedText;

        Client(ForgeConfigSpec.Builder builder) {
            builder.push("client");
            clientRenderAndParticleFixesEnabled = builder
                    .comment("启用灵魂熔炉界面纹理缓存、移除客户端重复按钮调用、静态状态清理与鬼魂花/火山灰/灵质粒子修复。")
                    .define("clientRenderAndParticleFixesEnabled", true);
            localizeHardcodedText = builder
                    .comment("将原模组硬编码英文工具提示与界面标题转换为标准可翻译键。")
                    .define("localizeHardcodedText", true);
            builder.pop();
        }
    }
}
