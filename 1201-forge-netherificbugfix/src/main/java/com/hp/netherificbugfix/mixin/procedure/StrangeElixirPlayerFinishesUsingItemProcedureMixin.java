package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.StrangeElixirPlayerFinishesUsingItemProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 奇异灵药饮用过程修复 Mixin：
 * 支持全维度生效、在循环内逐轮独立抽取正负面效果、恢复漂浮效果并消除循环内随机截断。
 */
@Mixin(value = StrangeElixirPlayerFinishesUsingItemProcedure.class, remap = false)
public class StrangeElixirPlayerFinishesUsingItemProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeStrangeElixir(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        NetherificProcedureHelper.executeSafeStrangeElixir(world, entity);
        ci.cancel();
    }
}
