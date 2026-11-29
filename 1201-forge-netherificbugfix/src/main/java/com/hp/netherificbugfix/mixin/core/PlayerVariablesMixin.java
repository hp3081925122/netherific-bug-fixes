package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.network.NourishedNetherModVariables;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复玩家变量同步未过滤 FakePlayer/空连接，以及 readNBT 强转无判空导致空指针的问题（MCR-04）。
 */
@Mixin(value = NourishedNetherModVariables.PlayerVariables.class, remap = false)
public abstract class PlayerVariablesMixin {
    @Inject(
            method = "syncPlayerVariables(Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$safeSyncPlayerVariables(Entity entity, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        NetherificCoreHelper.syncPlayerVariables((NourishedNetherModVariables.PlayerVariables) (Object) this, entity);
        ci.cancel();
    }

    @Inject(
            method = "readNBT(Lnet/minecraft/nbt/Tag;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$safeReadNBT(Tag tag, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        NetherificCoreHelper.readPlayerVariablesNBT((NourishedNetherModVariables.PlayerVariables) (Object) this, tag);
        ci.cancel();
    }
}
