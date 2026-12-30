package dev.zymekoh.kohsinventorytweaks.integration;

import dev.zymekoh.kohsinventorytweaks.screen.BenchScreen;
import net.minecraft.client.gui.screens.Screen;

/** The one way into the settings, for Mod Menu, for the key and for the first notice. */
public final class SettingsDoor {
	private SettingsDoor() {
	}

	public static Screen open(final Screen parent) {
		return new BenchScreen(parent);
	}

	/** On the page of what comes inside: how the hotbar and the inventory stop waiting. */
	public static Screen openHerzium(final Screen parent) {
		return BenchScreen.onSpeed(parent);
	}
}
