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

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At("HEAD"))
    private void clearTitles(Screen screen, boolean keepResourcePacks, CallbackInfo ci) {
        if (TitleTweaksConfig.CONFIG.instance().clearOnDisconnect) this.gui.hud.clearTitles();
    }
}
