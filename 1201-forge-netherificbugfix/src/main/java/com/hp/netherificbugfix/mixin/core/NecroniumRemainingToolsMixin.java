package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.init.NourishedNetherModItems;
import net.mcreator.nourishednether.item.NecroniumPickaxeItem;
import net.mcreator.nourishednether.item.NecroniumSwordItem;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 为死灵金属镐与死灵金属剑补齐铁砧死灵金属锭修复材料，并本地化硬编码的“Afterlife”工具提示（MCR-43）。
 */
@Mixin({NecroniumPickaxeItem.class, NecroniumSwordItem.class})
public abstract class NecroniumRemainingToolsMixin extends TieredItem {
    protected NecroniumRemainingToolsMixin(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        if (NetherificBugFixConfig.isSoulForgeAndToolsFixesEnabled()
                && NourishedNetherModItems.NECRONIUM_INGOT.isPresent()
                && repair.is(NourishedNetherModItems.NECRONIUM_INGOT.get())) {
            return true;
        }
        return this.getTier().getRepairIngredient().test(repair);
    }

    @Redirect(
            method = "appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Ljava/util/List;Lnet/minecraft/world/item/TooltipFlag;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"
            )
    )
    private MutableComponent netherificbugfix$localizeAfterlifeTooltip(String text) {
        if ("§bAfterlife".equals(text)) {
            return NetherificCoreHelper.afterlifeTooltip();
        }
        return Component.literal(text);
    }
}
