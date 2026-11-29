package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.TransmutationProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 灵魂熔炉炼成过程安全修复 Mixin：
 * 拦截原始炼成过程并委托给安全批处理实现，修复刷物、燃料错扣、空栈污染、缺判空崩溃与双倍音效。
 */
@Mixin(value = TransmutationProcedure.class, remap = false)
public class TransmutationProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeTransmutation(
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()) {
            return;
        }
        NetherificProcedureHelper.executeSafeTransmutation(world, x, y, z, entity);
        ci.cancel();
    }
}
