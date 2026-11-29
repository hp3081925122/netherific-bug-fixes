package com.hp.netherificbugfix;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Netherific（丰饶下界）外部漏洞修复与性能优化补丁模组入口。
 */
@Mod(NetherificBugFixMod.MOD_ID)
public class NetherificBugFixMod {
    public static final String MOD_ID = "netherificbugfix";
    public static final Logger LOGGER = LogUtils.getLogger();

    // 停服时供队列清理回调登记，避免主类硬耦合具体辅助类初始化顺序
    private static final CopyOnWriteArrayList<Runnable> SERVER_STOP_HOOKS = new CopyOnWriteArrayList<>();

    public NetherificBugFixMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, NetherificBugFixConfig.COMMON_SPEC, "netherificbugfix-common.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, NetherificBugFixConfig.CLIENT_SPEC, "netherificbugfix-client.toml");

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::onAddPackFinders);

        MinecraftForge.EVENT_BUS.addListener(this::onServerStopped);
    }

    /**
     * 注册停服清理回调（用于清空延迟队列等运行期状态）。
     */
    public static void registerServerStopHook(Runnable hook) {
        if (hook != null && !SERVER_STOP_HOOKS.contains(hook)) {
            SERVER_STOP_HOOKS.add(hook);
        }
    }

    private void onServerStopped(ServerStoppedEvent event) {
        for (Runnable hook : SERVER_STOP_HOOKS) {
            try {
                hook.run();
            } catch (Throwable t) {
                LOGGER.error("Error running server stop cleanup hook", t);
            }
        }
    }

    /**
     * 在 Forge 1.20.1 注册高优先级（Pack.Position.TOP）内置客户端覆盖资源包，确保语言与修复资源优先于原模组生效。
     */
    private void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        ModList.get().getModContainerById(MOD_ID).ifPresent(container -> {
            Path packPath = container.getModInfo().getOwningFile().getFile()
                    .findResource("resourcepacks/netherificbugfix_overrides");
            if (!Files.exists(packPath)) {
                LOGGER.warn("Built-in client override resource pack path missing: {}", packPath);
                return;
            }
            String packId = MOD_ID + ":client_overrides";
            Pack pack = Pack.readMetaAndCreate(
                    packId,
                    Component.literal("Netherific Bug Fixes Overrides"),
                    true,
                    id -> new PathPackResources(id, packPath, true),
                    PackType.CLIENT_RESOURCES,
                    Pack.Position.TOP,
                    PackSource.BUILT_IN
            );
            if (pack != null) {
                event.addRepositorySource(consumer -> consumer.accept(pack));
            }
        });
    }
}
