package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 本地化灵魂熔炉右键打开界面的匿名 MenuProvider 标题（TransmutationTableBlock$1，MCR-43）。
 */
@Mixin(targets = "net.mcreator.nourishednether.block.TransmutationTableBlock$1")
public abstract class TransmutationTableMenuProviderMixin {
    @Inject(
            method = "getDisplayName()Lnet/minecraft/network/chat/Component;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$localizeSoulForgeMenuTitle(CallbackInfoReturnable<Component> cir) {
        if (NetherificBugFixConfig.isLocalizeHardcodedTextEnabled()) {
            cir.setReturnValue(NetherificCoreHelper.soulForgeTitle());
        }
    }
}
