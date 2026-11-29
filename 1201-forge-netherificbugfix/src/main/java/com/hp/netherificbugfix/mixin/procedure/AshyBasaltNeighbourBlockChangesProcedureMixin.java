package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.AshyBasaltNeighbourBlockChangesProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 覆灰玄武岩邻居方块变化过程修复 Mixin：
 * 补充服务端守卫与方块类型校验，保留覆盖退化为玄武岩的原始玩法。
 */
@Mixin(value = AshyBasaltNeighbourBlockChangesProcedure.class, remap = false)
public class AshyBasaltNeighbourBlockChangesProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeAshyBasaltNeighbor(
            LevelAccessor world,
            double x,
            double y,
            double z,
            CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        NetherificProcedureHelper.executeSafeAshyBasaltNeighborChange(world, x, y, z);
        ci.cancel();
    }
}
