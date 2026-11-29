package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.mcreator.nourishednether.block.EctoplasmBlockActiveBlock;
import net.mcreator.nourishednether.block.EctoplasmBlockBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复未激活与激活态灵质块作为半透明发光方块却错误设置 getLightBlock = 15 的缺陷。
 */
@Mixin({
        EctoplasmBlockBlock.class,
        EctoplasmBlockActiveBlock.class
})
public abstract class EctoplasmBlockFixMixin {
    @Inject(
            method = "getLightBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$fixEctoplasmLightBlock(
            BlockState state, BlockGetter worldIn, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            cir.setReturnValue(0);
        }
    }
}
