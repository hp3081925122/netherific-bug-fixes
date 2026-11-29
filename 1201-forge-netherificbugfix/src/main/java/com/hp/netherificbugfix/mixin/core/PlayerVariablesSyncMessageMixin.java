package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.network.NourishedNetherModVariables;
import net.minecraftforge.network.NetworkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

/**
 * 修复玩家变量同步网络包处理器的客户端类隔离与登录竞态空指针问题（MCR-04）。
 */
@Mixin(value = NourishedNetherModVariables.PlayerVariablesSyncMessage.class, remap = false)
public abstract class PlayerVariablesSyncMessageMixin {
    @Inject(
            method = "handler(Lnet/mcreator/nourishednether/network/NourishedNetherModVariables$PlayerVariablesSyncMessage;Ljava/util/function/Supplier;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void netherificbugfix$safeHandlePlayerVariablesSync(
            NourishedNetherModVariables.PlayerVariablesSyncMessage message,
            Supplier<NetworkEvent.Context> contextSupplier,
            CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        NetherificCoreHelper.handlePlayerVariablesSync(message, contextSupplier);
        ci.cancel();
    }
}
