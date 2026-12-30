package dev.zymekoh.kohsinventorytweaks.compat;

/**
 * What this version of Minecraft already does by itself, so there is no option for it here. {@code port.py} writes
 * the ones that change from one version to another; these are the answers of 26.1.
 */
public final class VanillaFixes {
	/** The pointer is put in the middle of the window, and read back from the system, when a container opens. */
	public static final boolean CENTERS_THE_POINTER = false;
	/** A key pressed in a container acts on the slot under the pointer, not on the one drawn last. */
	public static final boolean SHORTCUTS_FOLLOW_THE_POINTER = false;
	/**
	 * The pointer's movements wait in a queue of SDL's, where the ones older than an opening can be told apart whoever reads
	 * them, so nothing has to be left to Ixeris. A constant, and here, because it is asked while the game is still being put
	 * together: it must not load anything of the game's.
	 */
	public static final boolean QUEUES_THE_POINTER = false;

	private VanillaFixes() {
	}
}
