package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.GlowingObsidianEntityWalksOnTheBlockProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 发光黑曜石踩踏灼烧过程修复 Mixin：
 * 仅在服务端灼烧未潜行、无冰霜行者且非创造模式的生物，避免烧毁掉落物。
 */
@Mixin(value = GlowingObsidianEntityWalksOnTheBlockProcedure.class, remap = false)
public class GlowingObsidianEntityWalksOnTheBlockProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeGlowingObsidianStep(Entity entity, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        NetherificProcedureHelper.executeSafeGlowingObsidianStep(entity != null ? entity.level() : null, entity);
        ci.cancel();
    }
}
