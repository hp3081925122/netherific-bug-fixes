package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.NourishedNetherMod;
import net.mcreator.nourishednether.network.NourishedNetherModVariables;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复玩家变量同步包在并行 FMLCommonSetupEvent 中未经 enqueueWork 裸注册的问题（MCR-02）。
 */
@Mixin(value = NourishedNetherModVariables.class, remap = false)
public abstract class NourishedNetherModVariablesInitMixin {
    @Inject(
            method = "init(Lnet/minecraftforge/fml/event/lifecycle/FMLCommonSetupEvent;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void netherificbugfix$enqueuePlayerVariablesMessage(FMLCommonSetupEvent event, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        NetherificCoreHelper.enqueueNetworkRegistration(event, () ->
                NourishedNetherMod.addNetworkMessage(
                        NourishedNetherModVariables.PlayerVariablesSyncMessage.class,
                        NourishedNetherModVariables.PlayerVariablesSyncMessage::buffer,
                        NourishedNetherModVariables.PlayerVariablesSyncMessage::new,
                        NourishedNetherModVariables.PlayerVariablesSyncMessage::handler
                )
        );
        ci.cancel();
    }
}
