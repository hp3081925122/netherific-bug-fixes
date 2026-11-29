package com.hp.netherificbugfix.mixin.particle;

import com.hp.netherificbugfix.client.NetherificClientHelper;
import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.mcreator.nourishednether.procedures.GhoulflowerClientDisplayRandomTickProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复鬼魂花客户端随机刻粒子过程，改为在客户端本地生成灵魂粒子。
 */
@Mixin(value = GhoulflowerClientDisplayRandomTickProcedure.class, remap = false)
public abstract class GhoulflowerClientDisplayRandomTickProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void netherificbugfix$spawnClientSoulParticles(
            LevelAccessor world, double x, double y, double z, CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isClientRenderAndParticleFixesEnabled()) {
            return;
        }
        NetherificClientHelper.spawnGhoulflowerParticle(world, x, y, z);
        ci.cancel();
    }
}
