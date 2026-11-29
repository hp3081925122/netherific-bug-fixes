package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificBlockHelper;
import net.mcreator.nourishednether.world.features.AshSpawnerFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 AshSpawnerFeature 的过期模板缓存、镜像旋转缺项、越界区块写入与下界基岩顶穿洞缺陷。
 */
@Mixin(AshSpawnerFeature.class)
public abstract class AshSpawnerFeatureMixin {
    @Inject(
            method = "place(Lnet/minecraft/world/level/levelgen/feature/FeaturePlaceContext;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$placeSafeAshSpawner(
            FeaturePlaceContext<NoneFeatureConfiguration> context, CallbackInfoReturnable<Boolean> cir) {
        if (NetherificBugFixConfig.isWorldgenAndAshSpawnerFixesEnabled()) {
            cir.setReturnValue(NetherificBlockHelper.placeSafeAshSpawner(context));
        }
    }
}
