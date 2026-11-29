package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.world.inventory.TransmutationTableGuiMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复灵魂熔炉菜单 stillValid 恒为真（MCR-13）、未绑定关闭吞物及 moveItemStackTo 校验错参问题。
 */
@Mixin(TransmutationTableGuiMenu.class)
public abstract class TransmutationTableGuiMenuMixin {
    @Shadow(remap = false)
    private IItemHandler internal;

    @Shadow(remap = false)
    private boolean bound;

    @Inject(
            method = "stillValid(Lnet/minecraft/world/entity/player/Player;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$validateStillValid(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        cir.setReturnValue(NetherificCoreHelper.isSoulForgeMenuStillValid(
                (TransmutationTableGuiMenu) (Object) this,
                this.bound,
                player
        ));
    }

    @Redirect(
            method = "moveItemStackTo(Lnet/minecraft/world/item/ItemStack;IIZ)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z",
                    ordinal = 0
            )
    )
    private boolean netherificbugfix$checkIncomingItemMayPlace(
            Slot slot,
            ItemStack existingStack,
            ItemStack incomingStack,
            int startIndex,
            int endIndex,
            boolean reverseDirection
    ) {
        if (NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()) {
            return slot.mayPlace(incomingStack);
        }
        return slot.mayPlace(existingStack);
    }

    @Inject(
            method = "removed(Lnet/minecraft/world/entity/player/Player;)V",
            at = @At("TAIL")
    )
    private void netherificbugfix$returnRemainingUnboundSlots(Player playerIn, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()) {
            return;
        }
        if (!this.bound && playerIn instanceof ServerPlayer serverPlayer) {
            NetherificCoreHelper.returnUnboundSlots(serverPlayer, this.internal);
        }
    }
}
