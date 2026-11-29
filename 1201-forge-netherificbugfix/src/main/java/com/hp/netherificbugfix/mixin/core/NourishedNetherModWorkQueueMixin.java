package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.NourishedNetherMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.network.NetworkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 修复原模组主类延迟队列泄漏、非服务端线程污染、异常中断主循环与网络消息注册竞态（MCR-01 / MCR-02）。
 */
@Mixin(value = NourishedNetherMod.class, remap = false)
public abstract class NourishedNetherModWorkQueueMixin {
    @Shadow
    private static int messageID;

    @Inject(
            method = "addNetworkMessage(Ljava/lang/Class;Ljava/util/function/BiConsumer;Ljava/util/function/Function;Ljava/util/function/BiConsumer;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static <T> void netherificbugfix$synchronizeAddNetworkMessage(
            Class<T> messageType,
            BiConsumer<T, FriendlyByteBuf> encoder,
            Function<FriendlyByteBuf, T> decoder,
            BiConsumer<T, Supplier<NetworkEvent.Context>> messageConsumer,
            CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        synchronized (NetherificCoreHelper.NETWORK_LOCK) {
            NourishedNetherMod.PACKET_HANDLER.registerMessage(messageID, messageType, encoder, decoder, messageConsumer);
            messageID++;
        }
        ci.cancel();
    }

    @Inject(
            method = "queueServerWork(ILjava/lang/Runnable;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void netherificbugfix$safeQueueServerWork(int tick, Runnable action, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        NetherificCoreHelper.queueServerWork(tick, action);
        ci.cancel();
    }

    @Inject(
            method = "tick(Lnet/minecraftforge/event/TickEvent$ServerTickEvent;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$safeTickWorkQueue(TickEvent.ServerTickEvent event, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        NetherificCoreHelper.tickServerWorkQueue(event);
        ci.cancel();
    }
}
