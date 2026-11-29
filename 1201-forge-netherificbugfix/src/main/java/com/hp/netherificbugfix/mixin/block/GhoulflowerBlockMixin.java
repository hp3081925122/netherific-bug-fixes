package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificBlockHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复鬼魂花（GhoulflowerBlock）未覆写 mayPlaceOn 与 canSurvive 导致的下界种植及自然生成异常。
 * 在基类 BushBlock 中按类名精确拦截，确保在开发与混淆运行环境下均可稳定生效。
 */
@Mixin(BushBlock.class)
public abstract class GhoulflowerBlockMixin {
    @Inject(
            method = "mayPlaceOn(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$ghoulflowerMayPlaceOn(
            BlockState state, BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if ("net.mcreator.nourishednether.block.GhoulflowerBlock".equals(this.getClass().getName())
                && NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            cir.setReturnValue(NetherificBlockHelper.canGhoulflowerSurviveOn(state));
        }
    }

    @Inject(
            method = "canSurvive(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$ghoulflowerCanSurvive(
            BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if ("net.mcreator.nourishednether.block.GhoulflowerBlock".equals(this.getClass().getName())
                && NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            BlockPos below = pos.below();
            BlockState groundState = level.getBlockState(below);
            cir.setReturnValue(NetherificBlockHelper.canGhoulflowerSurviveOn(groundState));
        }
    }
}
