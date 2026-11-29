package com.hp.netherificbugfix.client;

import net.mcreator.nourishednether.network.NourishedNetherModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 客户端玩家变量同步桥接工具。
 * 仅在客户端经由 DistExecutor 延迟调用，避免专用服加载任何客户端类。
 */
public final class NetherificClientVariablesBridge {
    private NetherificClientVariablesBridge() {
    }

    /**
     * 安全地将服务端同步来的玩家变量写入当前客户端玩家的能力实例。
     */
    public static void applySyncedPlayerVariables(NourishedNetherModVariables.PlayerVariables data) {
        if (data == null) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        player.getCapability(NourishedNetherModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(variables -> {
            variables.necronomichand = data.necronomichand == null || data.necronomichand.isEmpty()
                    ? ItemStack.EMPTY
                    : data.necronomichand.copy();
            variables.postmortem = data.postmortem;
        });
    }
}
