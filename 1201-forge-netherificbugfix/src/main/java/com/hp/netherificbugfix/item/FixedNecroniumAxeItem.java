package com.hp.netherificbugfix.item;

import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.procedures.NecroniumSwordLivingEntityIsHitWithToolProcedure;
import net.mcreator.nourishednether.procedures.NecroniumSwordToolInHandTickProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 修复后的死灵金属斧：继承原版 AxeItem 以恢复伐木效率、去皮/破盾与斧类附魔，并支持死灵金属锭修复。
 */
public class FixedNecroniumAxeItem extends AxeItem {
    public FixedNecroniumAxeItem() {
        super(NetherificCoreHelper.NECRONIUM_TIER, 6.0F, -3.0F, new Item.Properties());
    }

    @Override
    public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
        boolean retval = super.hurtEnemy(itemstack, entity, sourceentity);
        NecroniumSwordLivingEntityIsHitWithToolProcedure.execute(entity, itemstack);
        return retval;
    }

    @Override
    public void appendHoverText(ItemStack itemstack, @Nullable Level world, List<Component> list, TooltipFlag flag) {
        super.appendHoverText(itemstack, world, list, flag);
        list.add(NetherificCoreHelper.afterlifeTooltip());
    }

    @Override
    public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(itemstack, world, entity, slot, selected);
        if (selected) {
            NecroniumSwordToolInHandTickProcedure.execute(entity, itemstack);
        }
    }
}
