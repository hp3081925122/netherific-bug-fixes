package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 使半透明的未激活态与激活态灵质块允许天光穿透（原模组未覆写 propagatesSkylightDown，故在基类 Block 中安全拦截）。
 */
@Mixin(Block.class)
public abstract class EctoplasmBlockSkylightMixin {
    @Inject(
            method = "propagatesSkylightDown(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$allowEctoplasmSkylight(
            BlockState state, BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        // 按类名精确匹配，避免在原版启动缓存初始化阶段提前加载模组类或配置类
        String className = this.getClass().getName();
        if (("net.mcreator.nourishednether.block.EctoplasmBlockBlock".equals(className)
                || "net.mcreator.nourishednether.block.EctoplasmBlockActiveBlock".equals(className))
                && NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            cir.setReturnValue(true);
        }
    }
}
