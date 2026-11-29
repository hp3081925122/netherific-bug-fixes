package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.item.AshLumpItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复灰烬团右键使用固定挥动主手且返回 PASS 造成穿透交互的问题。
 */
@Mixin(AshLumpItem.class)
public abstract class AshLumpItemMixin {
    @Inject(
            method = "use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$handleAshLumpUse(
            Level world,
            Player entity,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir
    ) {
        if (!NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()) {
            return;
        }
        cir.setReturnValue(NetherificCoreHelper.useAshLump(world, entity, hand));
    }
}
