package dev.zymekoh.kohsinventorytweaks.inventory;

import dev.zymekoh.kohsinventorytweaks.KoHsInventoryTweaksClient;
import dev.zymekoh.kohsinventorytweaks.config.ConfigStore;
import dev.zymekoh.kohsinventorytweaks.render.InventoryTextureManager;
import dev.zymekoh.kohsinventorytweaks.render.PlayerFigure;
import dev.zymekoh.kohsinventorytweaks.render.ScreenRehearsal;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Pays the cost of the first inventory once the player is already in the world.
 *
 * <p>Opening the inventory for the first time in a session loads the screen and recipe book classes, composes its texture
 * when the surface is customized, and makes the picture of every item in it, each in a pass of its own, and the one of the
 * figure. All of it lands on the very first press, which is the one press a fight is least able to afford: with every slot
 * full, a frame of about 55 ms. Doing it on arrival moves that cost to moments where nothing is waiting on it: the classes
 * in one tick, and the pictures one a frame, drawn off the screen, where Minecraft keeps them until it needs the room. An
 * item that comes later gets its picture in the next frames too. Last, the window is drawn once, whole and off the
 * screen: Java runs new code slowly, and that is the time it has to be slow.</p>
 *
 * <p>Nothing here is shown or made current: the screen is constructed, drawn away from sight and dropped, {@code init} is
 * never called, no screen is set, and no inventory state is touched.</p>
 */
public final class InventoryWarmup {
	/** The hotbar draws its own nine; the rest of the inventory, the armour and the offhand follow. */
	private static final int FIRST = Inventory.getSelectionSize();
	private static final int AWAY = -300;
	/** The figure's window in the inventory, so that what is made for it fits: 49 by 70, 30 the size. */
	private static final int FIGURE_WIDTH = 49;
	private static final int FIGURE_HEIGHT = 70;
	private static final int FIGURE_SIZE = 30;
	private static final int KEPT = 512;

	private static boolean warmed;
	private static long warmupMicros = -1L;
	/** The pictures made so far, by what they are of. */
	private static final IntOpenHashSet MADE = new IntOpenHashSet();
	private static int next = FIRST;
	private static int scale;
	private static boolean figure;
	private static boolean rehearsed;

	private InventoryWarmup() {
	}

	public static void onClientTick(final Minecraft minecraft) {
		if (minecraft == null || minecraft.level == null || minecraft.player == null) {
			// Leaving the world arms the warm-up again for the next one, whose
			// resource pack and configuration may compose a different surface.
			warmed = false;
			forgetPictures();
			return;
		}
		if (warmed) {
			return;
		}
		warmed = true;

		long started = System.nanoTime();
		try {
			// Composes and uploads the customized surface if the configuration asks
			// for one, and is a cheap no-op when it does not.
			InventoryTextureManager.textureFor(ConfigStore.get());
			// Constructing the screen loads it, AbstractContainerScreen, the recipe
			// book component and the effect renderer. The instance is deliberately
			// discarded.
			new InventoryScreen(minecraft.player);
			warmupMicros = (System.nanoTime() - started) / 1_000L;
		} catch (RuntimeException | LinkageError failure) {
			// A warm-up that cannot run costs the player nothing beyond the original
			// first-open spike, so it must never interrupt joining a world.
			warmupMicros = -1L;
			KoHsInventoryTweaksClient.LOGGER.debug("Inventory warm-up skipped", failure);
		}
	}

	/** The pictures are gone: the resources were loaded again, or this is another world. */
	public static void forgetPictures() {
		MADE.clear();
		next = FIRST;
		figure = false;
	}

	/** Called while the hotbar is drawn, with no window open: at most one picture that is still to be made. */
	public static void drawNext(final GuiGraphicsExtractor graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.screen != null || minecraft.getOverlay() != null) {
			return;
		}
		int now = (int) minecraft.getWindow().getGuiScale();
		if (now != scale || MADE.size() > KEPT) {
			// Minecraft makes them all again for another size.
			scale = now;
			forgetPictures();
		}
		if (!figure) {
			figure = true;
			PlayerFigure.draw(graphics, AWAY, AWAY, AWAY + FIGURE_WIDTH, AWAY + FIGURE_HEIGHT, FIGURE_SIZE, 0.0625F, AWAY, AWAY, player);
			return;
		}
		// One slot a frame, round and round: a look at a stack is all it costs once its picture is there.
		Inventory inventory = player.getInventory();
		if (next >= inventory.getContainerSize()) {
			next = FIRST;
			if (!rehearsed) {
				rehearsed = true;
				rehearse(minecraft, graphics);
				return;
			}
		}
		ItemStack stack = inventory.getItem(next++);
		if (!stack.isEmpty() && MADE.add(ItemStack.hashItemAndComponents(stack))) {
			graphics.item(stack, AWAY, AWAY);
		}
	}

	private static void rehearse(final Minecraft minecraft, final GuiGraphicsExtractor graphics) {
		long started = System.nanoTime();
		try {
			InventoryScreen screen = new InventoryScreen(minecraft.player);
			screen.width = minecraft.getWindow().getGuiScaledWidth();
			screen.height = minecraft.getWindow().getGuiScaledHeight();
			ScreenRehearsal.draw(graphics, screen);
			KoHsInventoryTweaksClient.LOGGER.info("Inventory: ready before its first opening, with {} pictures of its items made ahead; drawing it once, out of sight, took {} ms",
				MADE.size(), (System.nanoTime() - started) / 1_000_000L);
		} catch (RuntimeException | LinkageError failure) {
			// Another mod may not expect a window that is not open. The first opening then costs what it always did.
			KoHsInventoryTweaksClient.LOGGER.info("Inventory: it could not be drawn ahead of its first opening, which costs what it always did: {}", failure.toString());
			KoHsInventoryTweaksClient.LOGGER.debug("Inventory rehearsal", failure);
		}
	}

	/** Read-only instrumentation surface used by KoHs Inventory Debug. */
	public static String warmupSnapshot() {
		if (!warmed) {
			return "state=idle";
		}
		return (warmupMicros < 0L ? "state=skipped" : "state=warmed; cost=" + warmupMicros + "us") + "; pictures=" + MADE.size();
	}
}
