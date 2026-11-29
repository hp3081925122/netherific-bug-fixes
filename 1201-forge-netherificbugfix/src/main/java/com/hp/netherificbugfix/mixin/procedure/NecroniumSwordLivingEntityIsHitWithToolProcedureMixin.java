package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.NecroniumSwordLivingEntityIsHitWithToolProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 死灵工具攻击命中过程修复 Mixin：
 * 补充服务端守卫并复用世界随机源，避免客户端误写击杀标签与频繁新建随机实例。
 */
@Mixin(value = NecroniumSwordLivingEntityIsHitWithToolProcedure.class, remap = false)
public class NecroniumSwordLivingEntityIsHitWithToolProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeNecroniumHit(Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        NetherificProcedureHelper.executeSafeNecroniumHit(entity, itemstack);
        ci.cancel();
    }
}
