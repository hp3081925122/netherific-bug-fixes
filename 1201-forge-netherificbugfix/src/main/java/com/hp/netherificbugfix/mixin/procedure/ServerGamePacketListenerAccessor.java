package com.hp.netherificbugfix.mixin.procedure;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 服务端网络连接处理器字段访问器：
 * 用于在静滞效果激活期间重置浮空计时，避免默认关闭飞行的专用服误踢玩家。
 */
@Mixin(ServerGamePacketListenerImpl.class)
public interface ServerGamePacketListenerAccessor {
    @Accessor("aboveGroundTickCount")
    void netherificbugfix$setAboveGroundTickCount(int ticks);

    @Accessor("aboveGroundVehicleTickCount")
    void netherificbugfix$setAboveGroundVehicleTickCount(int ticks);
}
