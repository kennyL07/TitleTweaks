package dev.microcontrollers.titletweaks.mixin;

import dev.microcontrollers.titletweaks.config.TitleTweaksConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Shadow @Final public Gui gui;

    @Inject(method = /*? if >=1.21.6 {*/ "disconnect" /*?} else {*/ /*"disconnect(Lnet/minecraft/client/gui/screens/Screen;)V" *//*?}*/, at = @At("HEAD"))
    private void clearTitles(Screen nextScreen, /*? if >=1.21.6 {*/ boolean bl, /*?}*/ CallbackInfo ci) {
        if (TitleTweaksConfig.CONFIG.instance().clearOnDisconnect) /*? if >=1.21.6 {*/ gui.clearTitles(); /*?} else {*/ /*gui.clear() *//*?}*/;
    }
}
