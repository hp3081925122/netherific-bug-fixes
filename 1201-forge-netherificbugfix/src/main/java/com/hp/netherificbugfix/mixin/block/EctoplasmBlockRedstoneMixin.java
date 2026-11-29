package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.mcreator.nourishednether.block.EctoplasmBlockBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 为未激活态灵质块补齐红石粉连接能力，使其与激活态灵质块保持一致，防止通断电瞬间红石连接反复抖动。
 */
@Mixin(value = EctoplasmBlockBlock.class, remap = false)
public abstract class EctoplasmBlockRedstoneMixin extends Block {
    private EctoplasmBlockRedstoneMixin(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter world, BlockPos pos, Direction side) {
        if (NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            return true;
        }
        return state.isSignalSource() && side != null;
    }
}
