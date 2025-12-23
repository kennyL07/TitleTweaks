package dev.microcontrollers.titletweaks;

import dev.kikugie.fletching_table.annotation.fabric.Entrypoint;
import dev.microcontrollers.titletweaks.config.TitleTweaksConfig;
import net.fabricmc.api.ModInitializer;

@Entrypoint
public class TitleTweaks implements ModInitializer {
	@Override
	public void onInitialize() {
		TitleTweaksConfig.CONFIG.load();
	}
}
