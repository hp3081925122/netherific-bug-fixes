package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.InvalidateableCapabilityProvider;
import net.mcreator.nourishednether.network.NourishedNetherModVariables;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/**
 * 修复玩家变量能力提供者缺失失效监听的问题，并在 reviveCaps() 临时恢复访问期间按需重建 LazyOptional。
 */
@Mixin(targets = "net.mcreator.nourishednether.network.NourishedNetherModVariables$PlayerVariablesProvider", remap = false)
public abstract class PlayerVariablesProviderMixin implements InvalidateableCapabilityProvider {
    @Shadow
    @Final
    private NourishedNetherModVariables.PlayerVariables playerVariables;

    @Shadow
    @Final
    @Mutable
    private LazyOptional<NourishedNetherModVariables.PlayerVariables> instance;

    @Redirect(
            method = "onAttachCapabilities(Lnet/minecraftforge/event/AttachCapabilitiesEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/event/AttachCapabilitiesEvent;addCapability(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraftforge/common/capabilities/ICapabilityProvider;)V"
            )
    )
    private static void netherificbugfix$attachCapabilityWithInvalidationListener(
            AttachCapabilitiesEvent<Entity> event,
            ResourceLocation key,
            ICapabilityProvider provider
    ) {
        event.addCapability(key, provider);
        if (NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()
                && provider instanceof InvalidateableCapabilityProvider invalidateable) {
            event.addListener(invalidateable::netherificbugfix$invalidate);
        }
    }

    @Inject(
            method = "getCapability(Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/core/Direction;)Lnet/minecraftforge/common/util/LazyOptional;",
            at = @At("HEAD")
    )
    private <T> void netherificbugfix$refreshInstanceOnRevivedCaps(
            Capability<T> cap,
            @Nullable Direction side,
            CallbackInfoReturnable<LazyOptional<T>> cir
    ) {
        // 仅当实体 CapabilityProvider 处于 valid（含 reviveCaps 期间）才会分派至此，按需重建避免死亡克隆读不到旧数据
        if (NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()
                && cap == NourishedNetherModVariables.PLAYER_VARIABLES_CAPABILITY
                && !this.instance.isPresent()) {
            this.instance = LazyOptional.of(() -> this.playerVariables);
        }
    }

    @Override
    public void netherificbugfix$invalidate() {
        this.instance.invalidate();
    }
}
