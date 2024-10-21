package dev.microcontrollers.titletweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.microcontrollers.titletweaks.config.TitleTweaksConfig;
//? if >=1.21
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/*
    The following marked methods were taken from Easeify under LGPLV3
    https://github.com/Polyfrost/Easeify/blob/main/LICENSE
    The code has been updated to 1.20+ and with several fixes
 */
@Mixin(Gui.class)
public class GuiMixin {
    @Shadow
    private Component title;
    @Shadow
    private Component subtitle;
    @Unique

    // from Easeify
    @ModifyExpressionValue(method = /*? if >=1.20.6 {*/ "renderTitle" /*?} else {*/ /*"render" *//*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I"))
    private int disableTitles(int value) {
        if (TitleTweaksConfig.CONFIG.instance().disableTitles) return 0;
        else return value;
    }

    // from Easeify
    @Inject(method = /*? if >=1.20.6 {*/ "renderTitle" /*?} else {*/ /*"render" *//*?}*/, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 0, shift = At.Shift.AFTER))
    private void modifyTitleScale(GuiGraphics guiGraphics, /*? if >=1.21 {*/ DeltaTracker deltaTracker, /*?} else {*/ /*float partialTick, *//*?}*/ CallbackInfo ci) {
        float titleScale = TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
        // this is a check for MCCIsland's server transition effect
        if (TitleTweaksConfig.CONFIG.instance().autoTitleScale && title.toString() != null && !title.toString().equals("literal{\uE000}[style={color=white,font=mcc:gui}]")) {
            final float width = Minecraft.getInstance().font.width(title) * 4.0F + 50F; // 50F chosen as padding
            if (width > guiGraphics.guiWidth()) {
                titleScale = (guiGraphics.guiWidth() / width) * TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
            }
        }
        guiGraphics.pose().scale(titleScale, titleScale, titleScale);
    }

    // from Easeify
    @Inject(method = /*? if >=1.20.6 {*/ "renderTitle" /*?} else {*/ /*"render" *//*?}*/, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 1, shift = At.Shift.AFTER))
    private void modifySubtitleScale(GuiGraphics guiGraphics, /*? if >=1.21 {*/ DeltaTracker deltaTracker, /*?} else {*/ /*float partialTick, *//*?}*/ CallbackInfo ci) {
        float titleScale = TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
        if (TitleTweaksConfig.CONFIG.instance().autoTitleScale) {
            final float width = Minecraft.getInstance().font.width(subtitle) * 2.0F + 50F; // 50F chosen as padding
            if (width > guiGraphics.guiWidth()) {
                titleScale = (guiGraphics.guiWidth() / width) * TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
            }
        }
        guiGraphics.pose().scale(titleScale, titleScale, titleScale);
    }

    @ModifyArg(method = /*? if >=1.20.6 {*/ "renderTitle" /*?} else {*/ /*"render" *//*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I"), index = 2)
    private int modifyOpacity(int value) {
        return (int) (TitleTweaksConfig.CONFIG.instance().titleOpacity / 100F * 255F);
    }

    @ModifyArg(method = /*? if >=1.20.6 {*/ "renderTitle" /*?} else {*/ /*"render" *//*?}*/, at = @At(value = "INVOKE", target = /*? if >=1.21 {*/ "Lnet/minecraft/client/gui/GuiGraphics;drawStringWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)I" /*?} else {*/ /*"Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I" *//*?}*/, ordinal = /*? if >=1.20.6 {*/ 0 /*?} else {*/ /*1 *//*?}*/), index = 3)
    private int modifyTitleVerticalPosition(int y) {
        return y - TitleTweaksConfig.CONFIG.instance().titlePositionOffset;
    }

    @ModifyArg(method = /*? if >=1.20.6 {*/ "renderTitle" /*?} else {*/ /*"render" *//*?}*/, at = @At(value = "INVOKE", target = /*? if >=1.21 {*/ "Lnet/minecraft/client/gui/GuiGraphics;drawStringWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)I" /*?} else {*/ /*"Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I" *//*?}*/, ordinal = /*? if >=1.20.6 {*/ 1 /*?} else {*/ /*2 *//*?}*/), index = 3)
    private int modifySubtitleVerticalPosition(int y) {
        return y - TitleTweaksConfig.CONFIG.instance().subtitlePositionOffset;
    }

    @WrapOperation(method = /*? if >=1.20.6 {*/ "renderTitle" /*?} else {*/ /*"render" *//*?}*/, at = @At(value = "INVOKE", target = /*? if >=1.21 {*/ "Lnet/minecraft/client/gui/GuiGraphics;drawStringWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)I" /*?} else {*/ /*"Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I" *//*?}*/))
    private int renderWithoutShadow(GuiGraphics instance, Font font, Component text, int x, int y, /*? if >=1.21 {*/ int xOffset, /*?}*/ int color, Operation<Integer> original, @Local(ordinal = 1) int k) {
        if (TitleTweaksConfig.CONFIG.instance().removeTextShadow) {
            //? if >=1.21
            instance.fill(x - 2, y - 2, x + xOffset + 2, y + 9 + 2, k);
            return instance.drawString(font, text, x, y, color, false);
        }
        return original.call(instance, font, text, x, y, /*? if >=1.21 {*/ xOffset, /*?}*/ color);
    }

}
