package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.SoulWeedsAdditionalPlacinggrowthConditionProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 灵魂草放置生长条件优化 Mixin：
 * 复用静态缓存方块标签，消除每次放置与存活校验时的临时标签和资源路径对象分配。
 */
@Mixin(value = SoulWeedsAdditionalPlacinggrowthConditionProcedure.class, remap = false)
public class SoulWeedsAdditionalPlacinggrowthConditionProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeSoulWeedsCanPlace(
            LevelAccessor world,
            double x,
            double y,
            double z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        cir.setReturnValue(NetherificProcedureHelper.executeSafeSoulWeedsCanPlace(world, x, y, z));
    }
}
