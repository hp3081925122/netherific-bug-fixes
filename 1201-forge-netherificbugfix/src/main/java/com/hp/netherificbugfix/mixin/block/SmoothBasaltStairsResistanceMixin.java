package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificBlockHelper;
import net.mcreator.nourishednether.block.SmoothBasaltStairsBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修正平滑玄武岩楼梯显式覆写的 getExplosionResistance() 返回值（由写反的 1.25F 恢复为标准 4.2F）。
 */
@Mixin(SmoothBasaltStairsBlock.class)
public abstract class SmoothBasaltStairsResistanceMixin {
    @Inject(method = "getExplosionResistance()F", at = @At("HEAD"), cancellable = true)
    private void netherificbugfix$fixSmoothBasaltStairsResistance(CallbackInfoReturnable<Float> cir) {
        if (NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            cir.setReturnValue(NetherificBlockHelper.SMOOTH_BASALT_EXPLOSION_RESISTANCE);
        }
    }
}
