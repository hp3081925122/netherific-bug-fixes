package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.network.NourishedNetherModVariables;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复玩家克隆事件误调 revive() 清空 RemovalReason、共享 ItemStack 引用及未过滤非死亡克隆的问题（MCR-04）。
 */
@Mixin(value = NourishedNetherModVariables.EventBusVariableHandlers.class, remap = false)
public abstract class NourishedNetherModVariablesHandlersMixin {
    @Inject(
            method = "clonePlayer(Lnet/minecraftforge/event/entity/player/PlayerEvent$Clone;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void netherificbugfix$safeClonePlayer(PlayerEvent.Clone event, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        NetherificCoreHelper.clonePlayerVariables(event);
        ci.cancel();
    }
}
