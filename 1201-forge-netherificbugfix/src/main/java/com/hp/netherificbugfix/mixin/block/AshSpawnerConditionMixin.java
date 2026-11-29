package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificBlockHelper;
import net.mcreator.nourishednether.procedures.AshSpawnerAdditionalGenerationConditionProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 限制玄武岩灰烬生成器附加生成条件：强制高度处于 (5, 120) 且目标格自身为空，防止击穿下界基岩屋顶或挖毁实心方块。
 */
@Mixin(value = AshSpawnerAdditionalGenerationConditionProcedure.class, remap = false)
public abstract class AshSpawnerConditionMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void netherificbugfix$enforceSafeSpawnCondition(
            LevelAccessor world, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (NetherificBugFixConfig.isWorldgenAndAshSpawnerFixesEnabled()) {
            cir.setReturnValue(NetherificBlockHelper.canGenerateAshSpawnerAt(world, x, y, z));
        }
    }
}
