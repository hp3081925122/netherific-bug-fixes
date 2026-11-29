package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.procedures.RakeEnrichedSoulSoilProcedure;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * 耙取富集灵魂淤泥过程修复 Mixin：
 * 放行主副手全部锄头动作与标签、修复时运 4 级以上零掉落、服务端单次播音扣耐久并正确取消右键事件。
 */
@Mixin(value = RakeEnrichedSoulSoilProcedure.class, remap = false)
public class RakeEnrichedSoulSoilProcedureMixin {
    @Inject(
            method = "onRightClickBlock(Lnet/minecraftforge/event/entity/player/PlayerInteractEvent$RightClickBlock;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeOnRightClickBlock(PlayerInteractEvent.RightClickBlock event, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        if (event != null && event.getEntity() != null && event.getPos() != null) {
            NetherificProcedureHelper.executeSafeRakeEnrichedSoulSoil(
                    event,
                    event.getLevel(),
                    event.getPos().getX(),
                    event.getPos().getY(),
                    event.getPos().getZ(),
                    event.getEntity(),
                    event.getHand()
            );
        }
        ci.cancel();
    }

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void netherificbugfix$safeRakeExecute(
            @Nullable Event event,
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        InteractionHand hand = event instanceof PlayerInteractEvent.RightClickBlock rightClick
                ? rightClick.getHand()
                : InteractionHand.MAIN_HAND;
        NetherificProcedureHelper.executeSafeRakeEnrichedSoulSoil(event, world, x, y, z, entity, hand);
        ci.cancel();
    }
}
