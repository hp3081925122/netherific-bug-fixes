package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificBlockHelper;
import net.mcreator.nourishednether.procedures.BasaltAshSpawnerBlockAddedProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 替换原版 32768 格跨区块同步扫描的玄武岩灰烬扩散过程，消除级联区块生成卡顿、客户端幽灵块与基岩误删风险。
 */
@Mixin(value = BasaltAshSpawnerBlockAddedProcedure.class, remap = false)
public abstract class BasaltAshSpawnerProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void netherificbugfix$runSafeAshSpawner(
            LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (NetherificBugFixConfig.isWorldgenAndAshSpawnerFixesEnabled()) {
            NetherificBlockHelper.runSafeAshSpawner(world, x, y, z);
            ci.cancel();
        }
    }
}
