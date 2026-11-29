package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.NecroniumSwordToolInHandTickProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 死灵工具手持每刻过程修复 Mixin：
 * 消除空 NBT 污染、1 刻药水发包风暴、600 击杀死区间及进度空指针崩溃。
 */
@Mixin(value = NecroniumSwordToolInHandTickProcedure.class, remap = false)
public class NecroniumSwordToolInHandTickProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeToolInHandTick(Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        NetherificProcedureHelper.executeSafeNecroniumToolInHandTick(entity, itemstack);
        ci.cancel();
    }
}
