package com.hp.netherificbugfix.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Netherific Bug Fixes Mixin 插件：
 * 当检测到 MCreator Optimizer 等通用队列优化模组同装时自动让位 workQueue Mixin，避免冲突。
 */
public class NetherificBugFixMixinPlugin implements IMixinConfigPlugin {
    private boolean hasMCreatorOptimizer;

    @Override
    public void onLoad(String mixinPackage) {
        this.hasMCreatorOptimizer = LoadingModList.get().getModFileById("mcreatoroptimizer") != null
                || LoadingModList.get().getModFileById("mcreator_optimizer") != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (hasMCreatorOptimizer && mixinClassName.endsWith("NourishedNetherModWorkQueueMixin")) {
            return false;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
