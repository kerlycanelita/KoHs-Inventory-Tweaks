package dev.zymekoh.kohsinventorytweaks.input;

import net.minecraft.client.KeyMapping;

/**
 * Which mappings of Minecraft's list of controls get the presses of their key.
 *
 * <p>Not all of them do. A library may add its own only to have them shown there, and take them out of Minecraft's
 * registry so that they never answer: OneConfig does it with every combination of its mods, by the last key of each one.
 * One of those shares the inventory key, and taken for an action it made every opening wait for its tick.</p>
 */
public final class RealKeys {
	private RealKeys() {
	}

	public static boolean gets(final KeyMapping mapping) {
		return KeyMapping.get(mapping.getName()) == mapping;
	}
}
