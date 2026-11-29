package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.block.entity.TransmutationTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复灵魂熔炉方块实体的漏斗输入输出槽位约束、IntStream 高频分配、区块卸载能力泄漏及标题本地化（MCR-11 / MCR-43）。
 */
@Mixin(TransmutationTableBlockEntity.class)
public abstract class TransmutationTableBlockEntityMixin extends RandomizableContainerBlockEntity {
    @Shadow(remap = false)
    @Final
    @Mutable
    private LazyOptional<? extends IItemHandler>[] handlers;

    protected TransmutationTableBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(
            method = "canPlaceItem(ILnet/minecraft/world/item/ItemStack;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$enforceSlotInputRules(int index, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()) {
            return;
        }
        cir.setReturnValue(NetherificCoreHelper.canPlaceInSoulForge(index, stack));
    }

    @Inject(
            method = "canTakeItemThroughFace(ILnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$onlyExtractFromOutputSlot(
            int index,
            ItemStack stack,
            Direction direction,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()) {
            return;
        }
        cir.setReturnValue(index == 2);
    }

    @Inject(
            method = "getSlotsForFace(Lnet/minecraft/core/Direction;)[I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$returnCachedSlots(Direction side, CallbackInfoReturnable<int[]> cir) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        cir.setReturnValue(NetherificCoreHelper.SOUL_FORGE_SLOTS);
    }

    @Inject(
            method = "getDefaultName()Lnet/minecraft/network/chat/Component;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$localizeDefaultName(CallbackInfoReturnable<Component> cir) {
        if (NetherificBugFixConfig.isLocalizeHardcodedTextEnabled()) {
            cir.setReturnValue(NetherificCoreHelper.soulForgeTitle());
        }
    }

    @Inject(
            method = "getDisplayName()Lnet/minecraft/network/chat/Component;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$localizeDisplayName(CallbackInfoReturnable<Component> cir) {
        if (NetherificBugFixConfig.isLocalizeHardcodedTextEnabled()) {
            cir.setReturnValue(this.hasCustomName() ? this.getName() : NetherificCoreHelper.soulForgeTitle());
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        if (NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            for (LazyOptional<? extends IItemHandler> handler : this.handlers) {
                handler.invalidate();
            }
        }
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        if (NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            this.handlers = SidedInvWrapper.create((WorldlyContainer) (Object) this, Direction.values());
        }
    }
}
