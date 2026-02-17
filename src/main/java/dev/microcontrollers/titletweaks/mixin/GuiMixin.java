package dev.microcontrollers.titletweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.microcontrollers.titletweaks.config.TitleTweaksConfig;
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
    @Shadow private Component title;
    @Shadow private Component subtitle;

    // from Easeify
    @ModifyExpressionValue(method = "renderTitle", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I"))
    private int disableTitles(int value) {
        if (TitleTweaksConfig.CONFIG.instance().disableTitles) return 0;
        else return value;
    }

    // from Easeify
    @Inject(method = "renderTitle", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;scale(FF)Lorg/joml/Matrix3x2f;", ordinal = 0, shift = At.Shift.AFTER))
    private void modifyTitleScale(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        float titleScale = TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
        if (TitleTweaksConfig.CONFIG.instance().autoTitleScale) {
//            System.out.println(title.getString());
            if (titletweaks$isNormalTitle(title)) {
                final float width = Minecraft.getInstance().font.width(title) * 4.0F + 50F; // 50F chosen as padding
                if (width > guiGraphics.guiWidth()) {
                    titleScale = (guiGraphics.guiWidth() / width) * TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
                }
            }
        }
        guiGraphics.pose().scale(titleScale, titleScale);
    }

    // from Easeify
    @Inject(method = "renderTitle", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;scale(FF)Lorg/joml/Matrix3x2f;", ordinal = 1, shift = At.Shift.AFTER))
    private void modifySubtitleScale(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        float titleScale = TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
        if (TitleTweaksConfig.CONFIG.instance().autoTitleScale) {
            final float width = Minecraft.getInstance().font.width(subtitle) * 2.0F + 50F; // 50F chosen as padding
            if (width > guiGraphics.guiWidth()) {
                titleScale = (guiGraphics.guiWidth() / width) * TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
            }
        }
        guiGraphics.pose().scale(titleScale, titleScale);
    }

    @ModifyArg(method = "renderTitle", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I"), index = 2)
    private int modifyOpacity(int value) {
        return (int) (TitleTweaksConfig.CONFIG.instance().titleOpacity / 100F * 255F);
    }

    @ModifyArg(method = "renderTitle", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawStringWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V", ordinal = 0), index = 3)
    private int modifyTitleVerticalPosition(int y) {
        return y - TitleTweaksConfig.CONFIG.instance().titlePositionOffset;
    }

    @ModifyArg(method = "renderTitle", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawStringWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V", ordinal = 1), index = 3)
    private int modifySubtitleVerticalPosition(int y) {
        return y - TitleTweaksConfig.CONFIG.instance().subtitlePositionOffset;
    }

    @WrapOperation(method = "renderTitle", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawStringWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"))
    private void renderWithoutShadow(GuiGraphics instance, Font font, Component text, int x, int y, int xOffset, int color, Operation<Integer> original, @Local(ordinal = 1) int k) {
        if (TitleTweaksConfig.CONFIG.instance().removeTextShadow) {
            instance.fill(x - 2, y - 2, x + xOffset + 2, y + 9 + 2, k);
            instance.drawString(font, text, x, y, color, false);
        }
        else original.call(instance, font, text, x, y, xOffset, color);
    }

    // Some servers use titles as a black-out fade transition effect, this is a best guess as to when it may be something actually worth scaling
    @Unique
    private boolean titletweaks$isNormalTitle(Component titleComponent) {
        String text = titleComponent.getString();
        if (text.isEmpty()) return true;

        char c = text.charAt(0);
        boolean isCustomIcon = (c >= '\uE000' && c <= '\uF8FF');

        // length 2 cuz idk
        return !(isCustomIcon && text.length() <= 2);
    }
}
