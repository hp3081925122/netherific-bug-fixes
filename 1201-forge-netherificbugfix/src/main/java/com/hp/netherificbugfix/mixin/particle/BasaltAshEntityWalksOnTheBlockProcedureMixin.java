package com.hp.netherificbugfix.mixin.particle;

import com.hp.netherificbugfix.client.NetherificClientHelper;
import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.mcreator.nourishednether.procedures.BasaltAshEntityWalksOnTheBlockProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复玄武岩火山灰行走扬尘粒子过程，改为在客户端双向判定移动并本地生成粒子。
 */
@Mixin(value = BasaltAshEntityWalksOnTheBlockProcedure.class, remap = false)
public abstract class BasaltAshEntityWalksOnTheBlockProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void netherificbugfix$spawnClientBasaltDustParticles(
            LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isClientRenderAndParticleFixesEnabled()) {
            return;
        }
        NetherificClientHelper.spawnBasaltAshWalkParticle(world, x, y, z, entity);
        ci.cancel();
    }
}
