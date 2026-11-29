package com.hp.netherificbugfix.mixin.block;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificBlockHelper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 BlockBehaviour 构造尾部、BlockState 构建之前统一修补丰饶下界方块的地图色、硬度抗性、工具掉落要求与随机刻标记。
 * 该时机早于 StateDefinition 创建全部方块状态，零运行期额外开销。
 */
@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourPropertiesFixMixin {
    @Shadow
    @Final
    @Mutable
    protected float explosionResistance;

    @Shadow
    @Final
    @Mutable
    protected boolean isRandomlyTicking;

    @Inject(method = "<init>(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)V", at = @At("TAIL"))
    private void netherificbugfix$applyBlockPropertyFixes(BlockBehaviour.Properties properties, CallbackInfo ci) {
        // 先按类名包前缀快速过滤，确保原版方块启动引导阶段不会提前触发模组类或配置类加载
        if (!this.getClass().getName().startsWith("net.mcreator.nourishednether.block.")) {
            return;
        }
        if (!NetherificBugFixConfig.isBlockMapLightToolFixesEnabled()) {
            return;
        }

        BlockBehaviour self = (BlockBehaviour) (Object) this;
        MapColor recommendedColor = NetherificBlockHelper.getRecommendedMapColor(self);
        if (recommendedColor != null) {
            properties.mapColor(recommendedColor);
        }

        if (NetherificBlockHelper.shouldFixSmoothBasaltStrength(self)) {
            properties.destroyTime(NetherificBlockHelper.SMOOTH_BASALT_DESTROY_TIME);
            properties.explosionResistance(NetherificBlockHelper.SMOOTH_BASALT_EXPLOSION_RESISTANCE);
            this.explosionResistance = NetherificBlockHelper.SMOOTH_BASALT_EXPLOSION_RESISTANCE;
        }

        if (NetherificBlockHelper.shouldRequireCorrectTool(self)) {
            properties.requiresCorrectToolForDrops();
        }

        if (NetherificBlockHelper.shouldDisableRandomTicks(self)) {
            this.isRandomlyTicking = false;
            ((BlockPropertiesAccessor) properties).netherificbugfix$setIsRandomlyTicking(false);
        }
    }
}
