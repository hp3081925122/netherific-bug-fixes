package com.hp.netherificbugfix.mixin.client;

import com.hp.netherificbugfix.client.NetherificClientHelper;
import com.hp.netherificbugfix.config.NetherificBugFixConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.mcreator.nourishednether.NourishedNetherMod;
import net.mcreator.nourishednether.client.gui.TransmutationTableGuiScreen;
import net.mcreator.nourishednether.network.TransmutationTableGuiButtonMessage;
import net.mcreator.nourishednether.world.inventory.TransmutationTableGuiMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复灵魂熔炉客户端界面的每帧纹理对象分配、按钮双端重复执行与静态控件引用泄漏问题。
 */
@Mixin(TransmutationTableGuiScreen.class)
public abstract class TransmutationTableGuiScreenMixin extends AbstractContainerScreen<TransmutationTableGuiMenu> {
    @Shadow(remap = false)
    @Final
    private int x;

    @Shadow(remap = false)
    @Final
    private int y;

    @Shadow(remap = false)
    @Final
    private int z;

    @Shadow(remap = false)
    private ImageButton imagebutton_soul_conversion;

    protected TransmutationTableGuiScreenMixin(TransmutationTableGuiMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    /**
     * 使用静态缓存的纹理路径绘制灵魂熔炉背景与覆盖层，消除每帧重复创建 4 个 ResourceLocation 的开销。
     */
    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
    private void netherificbugfix$renderBgCached(GuiGraphics guiGraphics, float partialTicks, int gx, int gy, CallbackInfo ci) {
        if (!NetherificBugFixConfig.isClientRenderAndParticleFixesEnabled()) {
            return;
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        guiGraphics.blit(
                NetherificClientHelper.TRANSMUTATION_TABLE_TEXTURE,
                this.leftPos, this.topPos, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight
        );
        guiGraphics.blit(
                NetherificClientHelper.SOUL_FLAME_SMALL_TEXTURE,
                this.leftPos + 53, this.topPos + 32, 0.0F, 0.0F,
                32, 32, 32, 32
        );
        guiGraphics.blit(
                NetherificClientHelper.SOUL_GAUGE_7_TEXTURE,
                this.leftPos + 31, this.topPos + 33, 0.0F, 0.0F,
                32, 32, 32, 32
        );
        guiGraphics.blit(
                NetherificClientHelper.GUI_ARROW_TEXTURE,
                this.leftPos + 94, this.topPos + 16, 0.0F, 0.0F,
                22, 22, 22, 22
        );
        guiGraphics.blit(
                NetherificClientHelper.SOUL_QUARTZ_OUTLINE_TEXTURE,
                this.leftPos + 61, this.topPos + 66, 0.0F, 0.0F,
                16, 16, 16, 16
        );
        RenderSystem.disableBlend();
        ci.cancel();
    }

    /**
     * 重写按钮初始化，点击时仅向服务端发包而不再在客户端本地重复执行炼成逻辑，消除双倍音效与幽灵槽位状态。
     */
    @Inject(method = "init()V", at = @At("HEAD"), cancellable = true)
    private void netherificbugfix$initButtonServerOnly(CallbackInfo ci) {
        if (!NetherificBugFixConfig.isClientRenderAndParticleFixesEnabled()) {
            return;
        }
        super.init();
        this.imagebutton_soul_conversion = new ImageButton(
                this.leftPos + 97,
                this.topPos + 36,
                34,
                34,
                0,
                0,
                34,
                NetherificClientHelper.BUTTON_SOUL_CONVERSION_TEXTURE,
                34,
                68,
                button -> NourishedNetherMod.PACKET_HANDLER.sendToServer(
                        new TransmutationTableGuiButtonMessage(0, this.x, this.y, this.z)
                )
        );
        TransmutationTableGuiMenu.guistate.put("button:imagebutton_soul_conversion", this.imagebutton_soul_conversion);
        this.addRenderableWidget(this.imagebutton_soul_conversion);
        ci.cancel();
    }

    /**
     * 界面关闭或移除时清空静态 guistate 映射，防止客户端按钮组件对象长期驻留内存泄漏。
     */
    @Override
    public void removed() {
        super.removed();
        if (NetherificBugFixConfig.isClientRenderAndParticleFixesEnabled()) {
            TransmutationTableGuiMenu.guistate.clear();
        }
    }
}
