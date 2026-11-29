package com.hp.netherificbugfix.mixin.procedure;

import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.hp.netherificbugfix.helper.NetherificProcedureHelper;
import net.mcreator.nourishednether.potion.GhostlyMobEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 静滞药水效果属性钩子修复 Mixin：
 * 补回被遗漏的 super.addAttributeModifiers 调用，并在效果生效瞬间记录受控无重力状态。
 */
@Mixin(GhostlyMobEffect.class)
public abstract class GhostlyMobEffectMixin extends MobEffect {
    protected GhostlyMobEffectMixin(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Inject(method = "addAttributeModifiers", at = @At("HEAD"))
    private void netherificbugfix$restoreSuperAndTrackStasis(
            LivingEntity entity,
            AttributeMap attributeMap,
            int amplifier,
            CallbackInfo ci
    ) {
        if (!NetherificBugFixConfig.isNecroniumAndDeathFixesEnabled()) {
            return;
        }
        super.addAttributeModifiers(entity, attributeMap, amplifier);
        NetherificProcedureHelper.onStasisStarted(entity);
    }
}
