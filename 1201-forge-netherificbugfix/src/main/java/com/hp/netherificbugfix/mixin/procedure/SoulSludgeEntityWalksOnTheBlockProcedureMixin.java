package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.SoulSludgeEntityWalksOnTheBlockProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 灵魂淤泥踩踏吸魂过程修复 Mixin：
 * 校验伤害实际命中后再转化富集灵魂淤泥，阻止盔甲架与无敌帧刷灵魂石英并补全死亡提示参数。
 */
@Mixin(value = SoulSludgeEntityWalksOnTheBlockProcedure.class, remap = false)
public class SoulSludgeEntityWalksOnTheBlockProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeSoulSludgeStep(
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        NetherificProcedureHelper.executeSafeSoulSludgeStep(world, x, y, z, entity);
        ci.cancel();
    }
}
