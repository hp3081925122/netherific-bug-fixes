package com.hp.netherificbugfix.mixin.core;

import com.hp.netherificbugfix.helper.NetherificCoreHelper;
import net.mcreator.nourishednether.init.NourishedNetherModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

/**
 * 修复物品注册表中的死灵斧/锹/锄工具类继承错误与下界合金碎片块物品缺少防火属性的问题。
 */
@Mixin(value = NourishedNetherModItems.class, remap = false)
public abstract class NourishedNetherModItemsMixin {
    @Redirect(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/registries/DeferredRegister;register(Ljava/lang/String;Ljava/util/function/Supplier;)Lnet/minecraftforge/registries/RegistryObject;"
            )
    )
    private static RegistryObject<Item> netherificbugfix$redirectNecroniumToolSuppliers(
            DeferredRegister<Item> registry,
            String name,
            Supplier<? extends Item> supplier
    ) {
        return registry.register(name, NetherificCoreHelper.wrapItemSupplier(name, supplier));
    }

    @Inject(
            method = "block(Lnet/minecraftforge/registries/RegistryObject;)Lnet/minecraftforge/registries/RegistryObject;",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void netherificbugfix$registerFireResistantNetheriteScrapBlockItem(
            RegistryObject<Block> block,
            CallbackInfoReturnable<RegistryObject<Item>> cir
    ) {
        RegistryObject<Item> specialItem = NetherificCoreHelper.tryRegisterSpecialBlockItem(
                NourishedNetherModItems.REGISTRY,
                block
        );
        if (specialItem != null) {
            cir.setReturnValue(specialItem);
        }
    }
}
