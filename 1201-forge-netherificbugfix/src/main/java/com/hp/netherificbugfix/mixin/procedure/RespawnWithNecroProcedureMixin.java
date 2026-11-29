package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.RespawnWithNecroProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * 玩家重生返还死灵工具与死后图腾增益修复 Mixin：
 * 过滤末地折跃重生、修复碎裂工具复活为负一耐久与损坏不可破坏物品的问题，并消除进度空指针崩溃。
 */
@Mixin(value = RespawnWithNecroProcedure.class, remap = false)
public class RespawnWithNecroProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeRespawnWithNecro(@Nullable Event event, Entity entity, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        boolean endConquered = event instanceof PlayerEvent.PlayerRespawnEvent respawnEvent && respawnEvent.isEndConquered();
        NetherificProcedureHelper.executeSafeRespawnWithNecro(entity, endConquered);
        ci.cancel();
    }
}
