package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.block.entity.NetherReactorCoreBlockEntity;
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
 * 修复下界反应堆核心方块实体的零槽位数组分配、无效物品交互、能力失效缺失与硬编码英文名称（MCR-11 / MCR-43）。
 */
@Mixin(NetherReactorCoreBlockEntity.class)
public abstract class NetherReactorCoreBlockEntityMixin extends RandomizableContainerBlockEntity {
    @Shadow(remap = false)
    @Final
    @Mutable
    private LazyOptional<? extends IItemHandler>[] handlers;

    protected NetherReactorCoreBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(
            method = "canPlaceItem(ILnet/minecraft/world/item/ItemStack;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$rejectItemInsert(int index, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "canTakeItemThroughFace(ILnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$rejectItemExtract(
            int index,
            ItemStack stack,
            Direction direction,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "getSlotsForFace(Lnet/minecraft/core/Direction;)[I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$returnCachedEmptySlots(Direction side, CallbackInfoReturnable<int[]> cir) {
        if (!NetherificBugFixConfig.isCoreAndNetworkFixesEnabled()) {
            return;
        }
        cir.setReturnValue(NetherificCoreHelper.EMPTY_SLOTS);
    }

    @Inject(
            method = "getDefaultName()Lnet/minecraft/network/chat/Component;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$localizeDefaultName(CallbackInfoReturnable<Component> cir) {
        if (NetherificBugFixConfig.isLocalizeHardcodedTextEnabled()) {
            cir.setReturnValue(NetherificCoreHelper.netherReactorTitle());
        }
    }

    @Inject(
            method = "getDisplayName()Lnet/minecraft/network/chat/Component;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$localizeDisplayName(CallbackInfoReturnable<Component> cir) {
        if (NetherificBugFixConfig.isLocalizeHardcodedTextEnabled()) {
            cir.setReturnValue(this.hasCustomName() ? this.getName() : NetherificCoreHelper.netherReactorTitle());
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
