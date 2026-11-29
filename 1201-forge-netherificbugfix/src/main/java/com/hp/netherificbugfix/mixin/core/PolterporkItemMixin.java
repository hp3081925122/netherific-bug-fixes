package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.mcreator.nourishednether.item.PolterporkItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复灵异猪排被误设为合成留存物导致参与任意合成表永不消耗的问题。
 */
@Mixin(PolterporkItem.class)
public abstract class PolterporkItemMixin {
    // 原版 Item#hasCraftingRemainingItem() 对应 SRG 方法 m_41470_，必须保持默认 remap = true
    @Inject(
            method = "hasCraftingRemainingItem()Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$disableHasCraftingRemainder(CallbackInfoReturnable<Boolean> cir) {
        if (NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()) {
            cir.setReturnValue(false);
        }
    }

    // Forge IForgeItem#getCraftingRemainingItem(ItemStack) 为非混淆方法，必须使用 remap = false
    @Inject(
            method = "getCraftingRemainingItem(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void netherificbugfix$disableGetCraftingRemainder(ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
