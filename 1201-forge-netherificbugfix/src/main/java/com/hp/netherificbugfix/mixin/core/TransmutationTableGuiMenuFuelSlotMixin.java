package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复灵魂熔炉燃料槽（0 号槽，对应匿名类 TransmutationTableGuiMenu$2）拒收灵魂石英块的问题。
 */
@Mixin(targets = "net.mcreator.nourishednether.world.inventory.TransmutationTableGuiMenu$2")
public abstract class TransmutationTableGuiMenuFuelSlotMixin {
    @Inject(
            method = "mayPlace(Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$allowSoulQuartzAndBlock(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()) {
            return;
        }
        cir.setReturnValue(NetherificCoreHelper.isValidSoulForgeFuel(stack));
    }
}
