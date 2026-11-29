package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.SaveNecroOnDeathProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * 死亡保存死灵工具与死后图腾过程修复 Mixin：
 * 将事件监听延后至最低优先级执行，并保护直接过程调用路径，修复图腾清错手、假人吞物与取消死亡误缴械。
 */
@Mixin(value = SaveNecroOnDeathProcedure.class, remap = false)
public class SaveNecroOnDeathProcedureMixin {
    @Inject(
            method = "onEntityDeath(Lnet/minecraftforge/event/entity/living/LivingDeathEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$deferDeathEventToLowestPriority(LivingDeathEvent event, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        // 事件通道交由 NetherificProcedureHelper#onLivingDeathLowest 在最低优先级统一处理
        ci.cancel();
    }

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeSaveNecroOnDeath(@Nullable Event event, Entity entity, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        NetherificProcedureHelper.executeSafeSaveNecroOnDeath(event, entity);
        ci.cancel();
    }
}
