package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.mcreator.nourishednether.block.AshyBasaltBlock;
import net.mcreator.nourishednether.block.BasaltBrickSlabBlock;
import net.mcreator.nourishednether.block.BasaltBrickStairsBlock;
import net.mcreator.nourishednether.block.BasaltBrickWallBlock;
import net.mcreator.nourishednether.block.BasaltBricksBlock;
import net.mcreator.nourishednether.block.BasaltSlabBlock;
import net.mcreator.nourishednether.block.BasaltStairsBlock;
import net.mcreator.nourishednether.block.BasaltWallBlock;
import net.mcreator.nourishednether.block.ChiseledBasaltBrickBlock;
import net.mcreator.nourishednether.block.ChiseledObsidianBricksBlock;
import net.mcreator.nourishednether.block.ChiseledRedNetherBricksBlock;
import net.mcreator.nourishednether.block.ChiseledSludgeBricksBlock;
import net.mcreator.nourishednether.block.ChiseledSoulQuartzBlock;
import net.mcreator.nourishednether.block.ChiseledWarpedNetherBricksBlock;
import net.mcreator.nourishednether.block.CrackedBasaltBricksBlock;
import net.mcreator.nourishednether.block.CrackedObsidianBricksBlock;
import net.mcreator.nourishednether.block.CrackedQuartzBricksBlock;
import net.mcreator.nourishednether.block.CrackedRedNetherBricksBlock;
import net.mcreator.nourishednether.block.CrackedSludgeBricksBlock;
import net.mcreator.nourishednether.block.CrackedSmoothBasaltBricksBlock;
import net.mcreator.nourishednether.block.CrackedSoulQuartzBricksBlock;
import net.mcreator.nourishednether.block.CrackedWarpedBricksBlock;
import net.mcreator.nourishednether.block.GildedBlackstoneBrickSlabBlock;
import net.mcreator.nourishednether.block.GildedBlackstoneBrickStairsBlock;
import net.mcreator.nourishednether.block.GildedBlackstoneBrickWallBlock;
import net.mcreator.nourishednether.block.GildedBlackstoneBricksBlock;
import net.mcreator.nourishednether.block.GlowingObsidianBlock;
import net.mcreator.nourishednether.block.NetherBrickFenceGateBlock;
import net.mcreator.nourishednether.block.NetheriteScrapBlockBlock;
import net.mcreator.nourishednether.block.NetherrackSlabBlock;
import net.mcreator.nourishednether.block.NetherrackStairsBlock;
import net.mcreator.nourishednether.block.NetherrackWallBlock;
import net.mcreator.nourishednether.block.ObsidianBrickSlabBlock;
import net.mcreator.nourishednether.block.ObsidianBrickStairsBlock;
import net.mcreator.nourishednether.block.ObsidianBrickWallBlock;
import net.mcreator.nourishednether.block.ObsidianBricksBlock;
import net.mcreator.nourishednether.block.ObsidianSlabBlock;
import net.mcreator.nourishednether.block.ObsidianStairsBlock;
import net.mcreator.nourishednether.block.ObsidianWallBlock;
import net.mcreator.nourishednether.block.PolishedBasaltSlabBlock;
import net.mcreator.nourishednether.block.PolishedBasaltStairsBlock;
import net.mcreator.nourishednether.block.PolishedBasaltWallBlock;
import net.mcreator.nourishednether.block.QuartzBrickSlabBlock;
import net.mcreator.nourishednether.block.QuartzBrickStairsBlock;
import net.mcreator.nourishednether.block.QuartzBrickWallBlock;
import net.mcreator.nourishednether.block.QuartzWallBlock;
import net.mcreator.nourishednether.block.RedNetherBrickFenceBlock;
import net.mcreator.nourishednether.block.RedNetherBrickFenceGateBlock;
import net.mcreator.nourishednether.block.SludgeBrickFenceBlock;
import net.mcreator.nourishednether.block.SludgeBrickFenceGateBlock;
import net.mcreator.nourishednether.block.SmoothBasaltBrickSlabBlock;
import net.mcreator.nourishednether.block.SmoothBasaltBrickStairsBlock;
import net.mcreator.nourishednether.block.SmoothBasaltBrickWallBlock;
import net.mcreator.nourishednether.block.SmoothBasaltBricksBlock;
import net.mcreator.nourishednether.block.SmoothBasaltSlabBlock;
import net.mcreator.nourishednether.block.SmoothBasaltStairsBlock;
import net.mcreator.nourishednether.block.SmoothBasaltWallBlock;
import net.mcreator.nourishednether.block.SmoothQuartzStairsBlock;
import net.mcreator.nourishednether.block.SmoothSoulQuartzBlock;
import net.mcreator.nourishednether.block.SmoothSoulQuartzSlabBlock;
import net.mcreator.nourishednether.block.SmoothSoulQuartzStairsBlock;
import net.mcreator.nourishednether.block.SmoothSoulQuartzWallBlock;
import net.mcreator.nourishednether.block.SoulQuartzBlockBlock;
import net.mcreator.nourishednether.block.SoulQuartzBrickSlabBlock;
import net.mcreator.nourishednether.block.SoulQuartzBrickStairsBlock;
import net.mcreator.nourishednether.block.SoulQuartzBrickWallBlock;
import net.mcreator.nourishednether.block.SoulQuartzBricksBlock;
import net.mcreator.nourishednether.block.SoulQuartzPillarBlock;
import net.mcreator.nourishednether.block.SoulQuartzSlabBlock;
import net.mcreator.nourishednether.block.SoulQuartzStairsBlock;
import net.mcreator.nourishednether.block.SoulQuartzWallBlock;
import net.mcreator.nourishednether.block.SoulSandBrickSlabBlock;
import net.mcreator.nourishednether.block.SoulSandBrickStairsBlock;
import net.mcreator.nourishednether.block.SoulSandBrickWallBlock;
import net.mcreator.nourishednether.block.SoulSandBricksBlock;
import net.mcreator.nourishednether.block.TransmutationTableBlock;
import net.mcreator.nourishednether.block.WarpedBrickFenceBlock;
import net.mcreator.nourishednether.block.WarpedBrickFenceGateBlock;
import net.mcreator.nourishednether.block.WarpedBrickSlabBlock;
import net.mcreator.nourishednether.block.WarpedBrickStairsBlock;
import net.mcreator.nourishednether.block.WarpedBrickWallBlock;
import net.mcreator.nourishednether.block.WarpedBricksBlock;
import net.mcreator.nourishednether.block.WitherBoneBlockBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复全部 83 个丰饶下界方块硬编码 canHarvestBlock 检查 instanceof PickaxeItem 的缺陷，
 * 统一交回 Forge 原生标签挖掘判定 ForgeHooks#isCorrectToolForDrops，兼容匠魂、Tetra 与各类模组工具。
 */
@Mixin(value = {
        AshyBasaltBlock.class,
        BasaltBrickSlabBlock.class,
        BasaltBrickStairsBlock.class,
        BasaltBrickWallBlock.class,
        BasaltBricksBlock.class,
        BasaltSlabBlock.class,
        BasaltStairsBlock.class,
        BasaltWallBlock.class,
        ChiseledBasaltBrickBlock.class,
        ChiseledObsidianBricksBlock.class,
        ChiseledRedNetherBricksBlock.class,
        ChiseledSludgeBricksBlock.class,
        ChiseledSoulQuartzBlock.class,
        ChiseledWarpedNetherBricksBlock.class,
        CrackedBasaltBricksBlock.class,
        CrackedObsidianBricksBlock.class,
        CrackedQuartzBricksBlock.class,
        CrackedRedNetherBricksBlock.class,
        CrackedSludgeBricksBlock.class,
        CrackedSmoothBasaltBricksBlock.class,
        CrackedSoulQuartzBricksBlock.class,
        CrackedWarpedBricksBlock.class,
        GildedBlackstoneBrickSlabBlock.class,
        GildedBlackstoneBrickStairsBlock.class,
        GildedBlackstoneBrickWallBlock.class,
        GildedBlackstoneBricksBlock.class,
        GlowingObsidianBlock.class,
        NetherBrickFenceGateBlock.class,
        NetheriteScrapBlockBlock.class,
        NetherrackSlabBlock.class,
        NetherrackStairsBlock.class,
        NetherrackWallBlock.class,
        ObsidianBrickSlabBlock.class,
        ObsidianBrickStairsBlock.class,
        ObsidianBrickWallBlock.class,
        ObsidianBricksBlock.class,
        ObsidianSlabBlock.class,
        ObsidianStairsBlock.class,
        ObsidianWallBlock.class,
        PolishedBasaltSlabBlock.class,
        PolishedBasaltStairsBlock.class,
        PolishedBasaltWallBlock.class,
        QuartzBrickSlabBlock.class,
        QuartzBrickStairsBlock.class,
        QuartzBrickWallBlock.class,
        QuartzWallBlock.class,
        RedNetherBrickFenceBlock.class,
        RedNetherBrickFenceGateBlock.class,
        SludgeBrickFenceBlock.class,
        SludgeBrickFenceGateBlock.class,
        SmoothBasaltBrickSlabBlock.class,
        SmoothBasaltBrickStairsBlock.class,
        SmoothBasaltBrickWallBlock.class,
        SmoothBasaltBricksBlock.class,
        SmoothBasaltSlabBlock.class,
        SmoothBasaltStairsBlock.class,
        SmoothBasaltWallBlock.class,
        SmoothQuartzStairsBlock.class,
        SmoothSoulQuartzBlock.class,
        SmoothSoulQuartzSlabBlock.class,
        SmoothSoulQuartzStairsBlock.class,
        SmoothSoulQuartzWallBlock.class,
        SoulQuartzBlockBlock.class,
        SoulQuartzBrickSlabBlock.class,
        SoulQuartzBrickStairsBlock.class,
        SoulQuartzBrickWallBlock.class,
        SoulQuartzBricksBlock.class,
        SoulQuartzPillarBlock.class,
        SoulQuartzSlabBlock.class,
        SoulQuartzStairsBlock.class,
        SoulQuartzWallBlock.class,
        SoulSandBrickSlabBlock.class,
        SoulSandBrickStairsBlock.class,
        SoulSandBrickWallBlock.class,
        SoulSandBricksBlock.class,
        TransmutationTableBlock.class,
        WarpedBrickFenceBlock.class,
        WarpedBrickFenceGateBlock.class,
        WarpedBrickSlabBlock.class,
        WarpedBrickStairsBlock.class,
        WarpedBrickWallBlock.class,
        WarpedBricksBlock.class,
        WitherBoneBlockBlock.class
}, remap = false)
public abstract class BlockHarvestToolFixMixin {
    @Inject(method = "canHarvestBlock", at = @At("HEAD"), cancellable = true, remap = false)
    private void netherificbugfix$delegateStandardHarvestCheck(
            BlockState state, BlockGetter world, BlockPos pos, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            cir.setReturnValue(ForgeHooks.isCorrectToolForDrops(state, player));
        }
    }
}
