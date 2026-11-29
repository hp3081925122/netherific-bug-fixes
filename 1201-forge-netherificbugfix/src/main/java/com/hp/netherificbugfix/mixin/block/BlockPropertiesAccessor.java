package com.hp.netherificbugfix.mixin.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 访问 BlockBehaviour.Properties 内部随机刻标记，供方块属性修复阶段关闭无意义随机刻。
 */
@Mixin(BlockBehaviour.Properties.class)
public interface BlockPropertiesAccessor {
    @Accessor("isRandomlyTicking")
    void netherificbugfix$setIsRandomlyTicking(boolean value);
}
