package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.mcreator.nourishednether.item.CookedHoglinMeatItem;
import net.mcreator.nourishednether.item.RawHoglinMeatItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复生/熟疣猪兽肉覆写 getDestroySpeed 返回 0.0F 导致手持时无法挖掘任何非瞬破方块的问题。
 */
@Mixin({RawHoglinMeatItem.class, CookedHoglinMeatItem.class})
public abstract class HoglinMeatDestroySpeedMixin {
    @Inject(
            method = "getDestroySpeed(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;)F",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$restoreVanillaDestroySpeed(
            ItemStack stack,
            BlockState state,
            CallbackInfoReturnable<Float> cir
    ) {
        if (NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()) {
            cir.setReturnValue(1.0F);
        }
    }
}
