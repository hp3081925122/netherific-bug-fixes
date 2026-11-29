package com.hp.netherificbugfix.item;

import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.procedures.NecroniumSwordLivingEntityIsHitWithToolProcedure;
import net.mcreator.nourishednether.procedures.NecroniumSwordToolInHandTickProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 修复后的死灵金属锹：继承原版 ShovelItem 以恢复泥土/沙子/灵魂污泥挖掘效率、铲草径与灭火能力。
 */
public class FixedNecroniumShovelItem extends ShovelItem {
    public FixedNecroniumShovelItem() {
        super(NetherificCoreHelper.NECRONIUM_TIER, 1.5F, -3.0F, new Item.Properties());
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
