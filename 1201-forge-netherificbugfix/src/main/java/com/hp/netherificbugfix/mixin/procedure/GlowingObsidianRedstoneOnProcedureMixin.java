package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.GlowingObsidianRedstoneOnProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 发光黑曜石红石融化过程修复 Mixin：
 * 保留通电融化为岩浆的原版设计，仅补充服务端守卫与方块类型校验防止幽灵岩浆。
 */
@Mixin(value = GlowingObsidianRedstoneOnProcedure.class, remap = false)
public class GlowingObsidianRedstoneOnProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeGlowingObsidianRedstoneOn(
            LevelAccessor world,
            double x,
            double y,
            double z,
            CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        NetherificProcedureHelper.executeSafeGlowingObsidianRedstoneOn(world, x, y, z);
        ci.cancel();
    }
}
