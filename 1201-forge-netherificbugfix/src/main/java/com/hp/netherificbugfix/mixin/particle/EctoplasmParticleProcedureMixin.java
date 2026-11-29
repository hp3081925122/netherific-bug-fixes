package com.hp.netherificbugfix.mixin.particle;

import com.hp.netherificbugfix.client.NetherificClientHelper;
import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.mcreator.nourishednether.procedures.EctoplasmParticleProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 优化灵质块滴落粒子过程，复用世界随机源消除反复创建 RandomSource 的开销。
 */
@Mixin(value = EctoplasmParticleProcedure.class, remap = false)
public abstract class EctoplasmParticleProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void netherificbugfix$spawnEctoplasmParticlesOptimized(
            LevelAccessor world, double x, double y, double z, CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isClientRenderAndParticleFixesEnabled()) {
            return;
        }
        NetherificClientHelper.spawnEctoplasmParticle(world, x, y, z);
        ci.cancel();
    }
}
