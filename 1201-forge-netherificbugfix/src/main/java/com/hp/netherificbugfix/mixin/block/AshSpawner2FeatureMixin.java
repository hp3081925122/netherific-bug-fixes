package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import net.mcreator.nourishednether.world.features.AshSpawner2Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 禁用与 AshSpawnerFeature 完全重复的 AshSpawner2Feature，消除玄武岩三角洲双倍结构生成开销。
 */
@Mixin(AshSpawner2Feature.class)
public abstract class AshSpawner2FeatureMixin {
    @Inject(
            method = "place(Lnet/minecraft/world/level/levelgen/feature/FeaturePlaceContext;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void netherificbugfix$disableDuplicateAshSpawner(
            FeaturePlaceContext<NoneFeatureConfiguration> context, CallbackInfoReturnable<Boolean> cir) {
        if (NetherificBugFixConfig.isWorldgenAndAshSpawnerFixesEnabled()) {
            cir.setReturnValue(false);
        }
    }
}
