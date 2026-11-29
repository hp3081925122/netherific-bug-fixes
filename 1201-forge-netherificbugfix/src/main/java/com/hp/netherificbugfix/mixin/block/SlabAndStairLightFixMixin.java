package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificBlockHelper;
import net.mcreator.nourishednether.block.NetherrackSlabBlock;
import net.mcreator.nourishednether.block.NetherrackStairsBlock;
import net.mcreator.nourishednether.block.ObsidianBrickSlabBlock;
import net.mcreator.nourishednether.block.ObsidianBrickStairsBlock;
import net.mcreator.nourishednether.block.QuartzBrickSlabBlock;
import net.mcreator.nourishednether.block.QuartzBrickStairsBlock;
import net.mcreator.nourishednether.block.SmoothBasaltSlabBlock;
import net.mcreator.nourishednether.block.SmoothBasaltStairsBlock;
import net.mcreator.nourishednether.block.SmoothSoulQuartzSlabBlock;
import net.mcreator.nourishednether.block.SmoothSoulQuartzStairsBlock;
import net.mcreator.nourishednether.block.SoulQuartzSlabBlock;
import net.mcreator.nourishednether.block.SoulQuartzStairsBlock;
import net.mcreator.nourishednether.block.SoulSandBrickSlabBlock;
import net.mcreator.nourishednether.block.SoulSandBrickStairsBlock;
import net.mcreator.nourishednether.block.WarpedBrickSlabBlock;
import net.mcreator.nourishednether.block.WarpedBrickStairsBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 8 个台阶与 8 个楼梯错误覆写 getLightBlock 恒返回 0 的缺陷，恢复原版双台阶实心遮光及含水光照衰减逻辑。
 */
@Mixin({
        // 8 个覆写 getLightBlock -> 0 的台阶方块
        NetherrackSlabBlock.class,
        ObsidianBrickSlabBlock.class,
        QuartzBrickSlabBlock.class,
        SmoothBasaltSlabBlock.class,
        SmoothSoulQuartzSlabBlock.class,
        SoulQuartzSlabBlock.class,
        SoulSandBrickSlabBlock.class,
        WarpedBrickSlabBlock.class,
        // 8 个覆写 getLightBlock -> 0 的楼梯方块
        NetherrackStairsBlock.class,
        ObsidianBrickStairsBlock.class,
        QuartzBrickStairsBlock.class,
        SmoothBasaltStairsBlock.class,
        SmoothSoulQuartzStairsBlock.class,
        SoulQuartzStairsBlock.class,
        SoulSandBrickStairsBlock.class,
        WarpedBrickStairsBlock.class
})
public abstract class SlabAndStairLightFixMixin {
    @Inject(
            method = "getLightBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$restoreVanillaSlabAndStairLightBlock(
            BlockState state, BlockGetter worldIn, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            cir.setReturnValue(NetherificBlockHelper.computeVanillaLightBlock(state, worldIn, pos));
        }
    }
}
