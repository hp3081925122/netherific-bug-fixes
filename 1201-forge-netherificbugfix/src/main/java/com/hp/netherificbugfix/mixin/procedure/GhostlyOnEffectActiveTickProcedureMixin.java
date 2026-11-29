package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.GhostlyOnEffectActiveTickProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 静滞效果每刻过程修复 Mixin：
 * 复用零向量、记录受控无重力归属，并为服务端玩家清零浮空计时以防专用服反飞行误踢。
 */
@Mixin(value = GhostlyOnEffectActiveTickProcedure.class, remap = false)
public class GhostlyOnEffectActiveTickProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeStasisTick(Entity entity, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        NetherificProcedureHelper.executeSafeStasisTick(entity);
        ci.cancel();
    }
}
