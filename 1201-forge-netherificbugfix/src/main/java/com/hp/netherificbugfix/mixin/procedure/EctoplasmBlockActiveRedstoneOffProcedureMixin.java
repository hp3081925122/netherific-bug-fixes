package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.EctoplasmBlockActiveRedstoneOffProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 激活灵质块断电恢复过程修复 Mixin：
 * 补充服务端守卫与当前方块类型校验，避免客户端产生幽灵方块。
 */
@Mixin(value = EctoplasmBlockActiveRedstoneOffProcedure.class, remap = false)
public class EctoplasmBlockActiveRedstoneOffProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeEctoplasmRedstoneOff(
            LevelAccessor world,
            double x,
            double y,
            double z,
            CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        NetherificProcedureHelper.executeSafeEctoplasmRedstoneOff(world, x, y, z);
        ci.cancel();
    }
}
