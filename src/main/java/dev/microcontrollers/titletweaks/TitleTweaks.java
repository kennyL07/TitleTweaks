package dev.microcontrollers.titletweaks;

import dev.microcontrollers.titletweaks.config.TitleTweaksConfig;
//? if fabric {
import net.fabricmc.api.ModInitializer;
//?}
//? if neoforge {
/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
*///?}

//? if neoforge
/*@Mod(value = "titletweaks", dist = Dist.CLIENT)*/
public class TitleTweaks /*? if fabric {*/ implements ModInitializer /*?}*/ {
	//? if fabric {
	@Override
	public void onInitialize() {
		TitleTweaksConfig.CONFIG.load();
	}
	//?}

	//? if neoforge {
    /*public TitleTweaks() {
        TitleTweaksConfig.CONFIG.load();
        ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class, () -> (client, parent) -> TitleTweaksConfig.configScreen(parent));
    }
	*///?}
}
