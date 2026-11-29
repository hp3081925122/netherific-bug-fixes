package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.NourishedNetherMod;
import net.mcreator.nourishednether.network.TransmutationTableGuiButtonMessage;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复灵魂熔炉按钮发包注册缺少 enqueueWork 及服务端越权伪造发包漏洞（MCR-02 / MCR-05）。
 */
@Mixin(value = TransmutationTableGuiButtonMessage.class, remap = false)
public abstract class TransmutationTableGuiButtonMessageMixin {
    @Inject(
            method = "registerMessage(Lnet/minecraftforge/fml/event/lifecycle/FMLCommonSetupEvent;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void netherificbugfix$enqueueButtonMessageRegistration(FMLCommonSetupEvent event, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        NetherificCoreHelper.enqueueNetworkRegistration(event, () ->
                NourishedNetherMod.addNetworkMessage(
                        TransmutationTableGuiButtonMessage.class,
                        TransmutationTableGuiButtonMessage::buffer,
                        TransmutationTableGuiButtonMessage::new,
                        TransmutationTableGuiButtonMessage::handler
                )
        );
        ci.cancel();
    }

    @Inject(
            method = "handleButtonAction(Lnet/minecraft/world/entity/player/Player;IIII)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void netherificbugfix$validateAndHandleButtonAction(
            Player entity,
            int buttonID,
            int x,
            int y,
            int z,
            CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        NetherificCoreHelper.handleSoulForgeButtonAction(entity, buttonID, x, y, z);
        ci.cancel();
    }
}
