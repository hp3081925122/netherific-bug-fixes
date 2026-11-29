package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.mcreator.nourishednether.block.CrackedQuartzBricksBlock;
import net.mcreator.nourishednether.block.CrackedSoulQuartzBricksBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复裂纹石英砖与裂纹灵魂石英砖两个实心整块异常透光的缺陷，恢复为标准不透光实心方块行为。
 */
@Mixin({
        CrackedQuartzBricksBlock.class,
        CrackedSoulQuartzBricksBlock.class
})
public abstract class SolidBlocksLightFixMixin {
    @Inject(
            method = "propagatesSkylightDown(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$blockSkylightOnSolidBricks(
            BlockState state, BlockGetter reader, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "getLightBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$restoreSolidLightBlocking(
            BlockState state, BlockGetter worldIn, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            cir.setReturnValue(worldIn != null ? worldIn.getMaxLightLevel() : 15);
        }
    }
}
