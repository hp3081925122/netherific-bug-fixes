package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.mcreator.nourishednether.block.AshyBasaltBlock;
import net.mcreator.nourishednether.block.BasaltAshSpawnerBlock;
import net.mcreator.nourishednether.block.BasaltBricksBlock;
import net.mcreator.nourishednether.block.BasaltBrickSlabBlock;
import net.mcreator.nourishednether.block.BasaltBrickStairsBlock;
import net.mcreator.nourishednether.block.BasaltBrickWallBlock;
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
import net.mcreator.nourishednether.block.EctoplasmBlockActiveBlock;
import net.mcreator.nourishednether.block.EctoplasmBlockBlock;
import net.mcreator.nourishednether.block.GhoulflowerBlock;
import net.mcreator.nourishednether.block.GildedBlackstoneBricksBlock;
import net.mcreator.nourishednether.block.GildedBlackstoneBrickSlabBlock;
import net.mcreator.nourishednether.block.GildedBlackstoneBrickStairsBlock;
import net.mcreator.nourishednether.block.GildedBlackstoneBrickWallBlock;
import net.mcreator.nourishednether.block.HoglinHideBlockBlock;
import net.mcreator.nourishednether.block.NecroniumBlockBlock;
import net.mcreator.nourishednether.block.NetherBrickFenceGateBlock;
import net.mcreator.nourishednether.block.NetheriteScrapBlockBlock;
import net.mcreator.nourishednether.block.NetherrackSlabBlock;
import net.mcreator.nourishednether.block.NetherrackStairsBlock;
import net.mcreator.nourishednether.block.NetherrackWallBlock;
import net.mcreator.nourishednether.block.NetherReactorCoreBlock;
import net.mcreator.nourishednether.block.NetherReactorRodBlock;
import net.mcreator.nourishednether.block.ObsidianBricksBlock;
import net.mcreator.nourishednether.block.ObsidianBrickSlabBlock;
import net.mcreator.nourishednether.block.ObsidianBrickStairsBlock;
import net.mcreator.nourishednether.block.ObsidianBrickWallBlock;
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
import net.mcreator.nourishednether.block.SmoothBasaltBricksBlock;
import net.mcreator.nourishednether.block.SmoothBasaltBrickSlabBlock;
import net.mcreator.nourishednether.block.SmoothBasaltBrickStairsBlock;
import net.mcreator.nourishednether.block.SmoothBasaltBrickWallBlock;
import net.mcreator.nourishednether.block.SmoothBasaltSlabBlock;
import net.mcreator.nourishednether.block.SmoothBasaltStairsBlock;
import net.mcreator.nourishednether.block.SmoothBasaltWallBlock;
import net.mcreator.nourishednether.block.SmoothQuartzStairsBlock;
import net.mcreator.nourishednether.block.SmoothSoulQuartzBlock;
import net.mcreator.nourishednether.block.SmoothSoulQuartzSlabBlock;
import net.mcreator.nourishednether.block.SmoothSoulQuartzStairsBlock;
import net.mcreator.nourishednether.block.SmoothSoulQuartzWallBlock;
import net.mcreator.nourishednether.block.SoulQuartzBlockBlock;
import net.mcreator.nourishednether.block.SoulQuartzBricksBlock;
import net.mcreator.nourishednether.block.SoulQuartzBrickSlabBlock;
import net.mcreator.nourishednether.block.SoulQuartzBrickStairsBlock;
import net.mcreator.nourishednether.block.SoulQuartzBrickWallBlock;
import net.mcreator.nourishednether.block.SoulQuartzPillarBlock;
import net.mcreator.nourishednether.block.SoulQuartzSlabBlock;
import net.mcreator.nourishednether.block.SoulQuartzStairsBlock;
import net.mcreator.nourishednether.block.SoulQuartzWallBlock;
import net.mcreator.nourishednether.block.SoulSandBricksBlock;
import net.mcreator.nourishednether.block.SoulSandBrickSlabBlock;
import net.mcreator.nourishednether.block.SoulSandBrickStairsBlock;
import net.mcreator.nourishednether.block.SoulSandBrickWallBlock;
import net.mcreator.nourishednether.block.SoulWeedsBlock;
import net.mcreator.nourishednether.block.TransmutationTableBlock;
import net.mcreator.nourishednether.block.WarpedBrickFenceBlock;
import net.mcreator.nourishednether.block.WarpedBrickFenceGateBlock;
import net.mcreator.nourishednether.block.WarpedBricksBlock;
import net.mcreator.nourishednether.block.WarpedBrickSlabBlock;
import net.mcreator.nourishednether.block.WarpedBrickStairsBlock;
import net.mcreator.nourishednether.block.WarpedBrickWallBlock;
import net.mcreator.nourishednether.block.WitherBoneBlockBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 将原模组硬编码 getDrops() 统一交由补丁补齐的标准 JSON 方块战利品表处理，
 * 使爆炸衰减（survives_explosion）、空掉落（basalt_ash_spawner）与数据包/LootJS 覆盖完整生效。
 */
@Mixin({
        AshyBasaltBlock.class,
        BasaltAshSpawnerBlock.class,
        BasaltBricksBlock.class,
        BasaltBrickSlabBlock.class,
        BasaltBrickStairsBlock.class,
        BasaltBrickWallBlock.class,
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
        EctoplasmBlockActiveBlock.class,
        EctoplasmBlockBlock.class,
        GhoulflowerBlock.class,
        GildedBlackstoneBricksBlock.class,
        GildedBlackstoneBrickSlabBlock.class,
        GildedBlackstoneBrickStairsBlock.class,
        GildedBlackstoneBrickWallBlock.class,
        HoglinHideBlockBlock.class,
        NecroniumBlockBlock.class,
        NetherBrickFenceGateBlock.class,
        NetheriteScrapBlockBlock.class,
        NetherrackSlabBlock.class,
        NetherrackStairsBlock.class,
        NetherrackWallBlock.class,
        NetherReactorCoreBlock.class,
        NetherReactorRodBlock.class,
        ObsidianBricksBlock.class,
        ObsidianBrickSlabBlock.class,
        ObsidianBrickStairsBlock.class,
        ObsidianBrickWallBlock.class,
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
        SmoothBasaltBricksBlock.class,
        SmoothBasaltBrickSlabBlock.class,
        SmoothBasaltBrickStairsBlock.class,
        SmoothBasaltBrickWallBlock.class,
        SmoothBasaltSlabBlock.class,
        SmoothBasaltStairsBlock.class,
        SmoothBasaltWallBlock.class,
        SmoothQuartzStairsBlock.class,
        SmoothSoulQuartzBlock.class,
        SmoothSoulQuartzSlabBlock.class,
        SmoothSoulQuartzStairsBlock.class,
        SmoothSoulQuartzWallBlock.class,
        SoulQuartzBlockBlock.class,
        SoulQuartzBricksBlock.class,
        SoulQuartzBrickSlabBlock.class,
        SoulQuartzBrickStairsBlock.class,
        SoulQuartzBrickWallBlock.class,
        SoulQuartzPillarBlock.class,
        SoulQuartzSlabBlock.class,
        SoulQuartzStairsBlock.class,
        SoulQuartzWallBlock.class,
        SoulSandBricksBlock.class,
        SoulSandBrickSlabBlock.class,
        SoulSandBrickStairsBlock.class,
        SoulSandBrickWallBlock.class,
        SoulWeedsBlock.class,
        TransmutationTableBlock.class,
        WarpedBrickFenceBlock.class,
        WarpedBrickFenceGateBlock.class,
        WarpedBricksBlock.class,
        WarpedBrickSlabBlock.class,
        WarpedBrickStairsBlock.class,
        WarpedBrickWallBlock.class,
        WitherBoneBlockBlock.class
})
public abstract class BlockLootTableOverrideMixin extends Block {
    protected BlockLootTableOverrideMixin(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Inject(method = "getDrops", at = @At("HEAD"), cancellable = true)
    private void netherificbugfix$delegateToJsonLootTable(BlockState state, LootParams.Builder builder, CallbackInfoReturnable<List<ItemStack>> cir) {
        if (NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            cir.setReturnValue(super.getDrops(state, builder));
        }
    }
}
