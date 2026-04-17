package dev.microcontrollers.titletweaks.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.microcontrollers.titletweaks.config.TitleTweaksConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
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
    @ModifyExpressionValue(method = "extractTitle", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I"))
    private int disableTitles(int value) {
        if (TitleTweaksConfig.CONFIG.instance().disableTitles) return 0;
        else return value;
    }

    // from Easeify
    @Inject(method = "extractTitle", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;scale(FF)Lorg/joml/Matrix3x2f;", ordinal = 0, shift = At.Shift.AFTER))
    private void modifyTitleScale(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        float titleScale = TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
        if (TitleTweaksConfig.CONFIG.instance().autoTitleScale) {
            if (titletweaks$isNormalTitle(title)) {
                final float width = Minecraft.getInstance().font.width(title) * 4.0F + 50F; // 50F chosen as padding
                if (width > graphics.guiWidth()) {
                    titleScale = (graphics.guiWidth() / width) * TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
                }
            }
        }
        graphics.pose().scale(titleScale, titleScale);
    }

    // from Easeify
    @Definition(id = "width", method = "Lnet/minecraft/client/gui/Font;width(Lnet/minecraft/network/chat/FormattedText;)I")
    @Definition(id = "subtitle", field = "Lnet/minecraft/client/gui/Gui;subtitle:Lnet/minecraft/network/chat/Component;")
    @Expression("?.width(?.subtitle)")
    @Inject(method = "extractTitle", at = @At("MIXINEXTRAS:EXPRESSION"))
    private void modifySubtitleScale(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        float titleScale = TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
        if (TitleTweaksConfig.CONFIG.instance().autoTitleScale) {
            final float width = Minecraft.getInstance().font.width(subtitle) * 2.0F + 50F; // 50F chosen as padding
            if (width > graphics.guiWidth()) {
                titleScale = (graphics.guiWidth() / width) * TitleTweaksConfig.CONFIG.instance().titleScale / 100F;
            }
        }
        graphics.pose().scale(titleScale, titleScale);
    }

    @ModifyArg(method = "extractTitle", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I"), index = 2)
    private int modifyOpacity(int value) {
        return (int) (TitleTweaksConfig.CONFIG.instance().titleOpacity / 100F * 255F);
    }

    @Definition(id = "textWithBackdrop", method = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V")
    @Definition(id = "title", field = "Lnet/minecraft/client/gui/Gui;title:Lnet/minecraft/network/chat/Component;")
    @Expression("?.textWithBackdrop(?, ?.title, ?, @(?), ?, ?)")
    @ModifyExpressionValue(method = "extractTitle", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int modifyTitleVerticalPosition(int original) {
        return original - TitleTweaksConfig.CONFIG.instance().titlePositionOffset;
    }

    @Definition(id = "textWithBackdrop", method = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V")
    @Definition(id = "subtitle", field = "Lnet/minecraft/client/gui/Gui;subtitle:Lnet/minecraft/network/chat/Component;")
    @Expression("?.textWithBackdrop(?, this.subtitle, ?, @(?), ?, ?)")
    @ModifyExpressionValue(method = "extractTitle", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int modifySubtitleVerticalPosition(int original) {
        return original - TitleTweaksConfig.CONFIG.instance().subtitlePositionOffset;
    }

    @WrapOperation(method = "extractTitle", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"))
    private void renderWithoutShadow(GuiGraphicsExtractor instance, Font font, Component str, int textX, int textY, int textWidth, int textColor, Operation<Void> original, @Local(name = "titleWidth") int titleWidth) {
        if (TitleTweaksConfig.CONFIG.instance().removeTextShadow) {
            instance.fill(textX - 2, textY - 2, textX + textWidth + 2, textY + 9 + 2, titleWidth);
            instance.text(font, str, textX, textY, textColor, false);
        }
        else original.call(instance, font, str, textX, textY, textWidth, textColor);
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
