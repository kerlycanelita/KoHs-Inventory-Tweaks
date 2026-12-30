package dev.zymekoh.kohsinventorytweaks.inventory;

import com.mojang.blaze3d.platform.Window;
import dev.zymekoh.kohsinventorytweaks.KoHsInventoryTweaksClient;
import dev.zymekoh.kohsinventorytweaks.config.ConfigStore;
import dev.zymekoh.kohsinventorytweaks.mixin.AbstractContainerScreenAccessor;
import dev.zymekoh.kohsinventorytweaks.mixin.MouseHandlerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;

/**
 * Dragging a stack over slots, one by one. Minecraft hands a window a single movement per frame, however long it was: a
 * quick hand at 60 FPS goes over two or three slots between one frame and the next, and the ones in the middle get
 * nothing. Here that movement is walked in steps shorter than a slot, so every slot under it is found, as it would be
 * with more frames. It starts where the button went down and ends where it came up, also when either was between two
 * frames. In 26.4 the screen asks the mouse where it is instead of reading the event, so the mouse is taken
 * along each step and left where the hand has it.
 */
public final class DragPath {
	/** In the inventory's own pixels: a slot is 18 wide. */
	private static final double STEP = 8.0;
	/** Past this it is the pointer landing somewhere else, not a hand. */
	private static final int MOST = 128;
	private static boolean told;
	/** How far the path has got: the place of the press, and then of each movement walked. */
	private static double lastX;
	private static double lastY;
	private static boolean drawing;

	/** Minecraft's own answer to a drag. */
	@FunctionalInterface
	public interface Vanilla {
		boolean drag(MouseButtonEvent event, double dx, double dy);
	}

	private DragPath() {
	}

	/** A button goes down here: what the pointer went over before it is no part of the path. */
	public static void pressed(final double x, final double y) {
		lastX = x;
		lastY = y;
		drawing = true;
	}

	/** The button is about to come up: the movement since the last frame is still to be walked, up to where it is let go. */
	public static void finish(final Screen screen, final MouseButtonEvent event) {
		if (drawing && (event.x() != lastX || event.y() != lastY) && sharing(screen)) {
			walk(screen, event, event.x() - lastX, event.y() - lastY, screen::mouseDragged);
		}
		drawing = false;
	}

	private static boolean sharing(final Screen screen) {
		return screen instanceof AbstractContainerScreen<?> && ((AbstractContainerScreenAccessor) screen).kohsInventoryTweaks$isQuickCrafting();
	}

	/** {@code event} and the movement are in the inventory's own pixels already. */
	public static boolean walk(final Screen screen, final MouseButtonEvent event, final double movedX, final double movedY, final Vanilla vanilla) {
		double dx = drawing ? event.x() - lastX : movedX;
		double dy = drawing ? event.y() - lastY : movedY;
		lastX = event.x();
		lastY = event.y();
		int steps = steps(screen, dx, dy);
		if (steps == 1) {
			return vanilla.drag(event, movedX, movedY);
		}
		Minecraft minecraft = Minecraft.getInstance();
		Window window = minecraft.getWindow();
		MouseHandlerAccessor mouse = (MouseHandlerAccessor) minecraft.mouseHandler;
		double scale = InventoryGuiScaler.appliedSurfaceScale(screen, ConfigStore.get());
		double liveX = mouse.kohsInventoryTweaks$getXpos();
		double liveY = mouse.kohsInventoryTweaks$getYpos();
		double wholeX = dx * scale * window.getScreenWidth() / window.getGuiScaledWidth();
		double wholeY = dy * scale * window.getScreenHeight() / window.getGuiScaledHeight();
		boolean taken = false;
		try {
			for (int step = 1; step <= steps; step++) {
				double left = 1.0 - step / (double) steps;
				mouse.kohsInventoryTweaks$setXpos(liveX - wholeX * left);
				mouse.kohsInventoryTweaks$setYpos(liveY - wholeY * left);
				taken = vanilla.drag(new MouseButtonEvent(event.x() - dx * left, event.y() - dy * left, event.buttonInfo()), dx / steps, dy / steps);
			}
		} finally {
			mouse.kohsInventoryTweaks$setXpos(liveX);
			mouse.kohsInventoryTweaks$setYpos(liveY);
		}
		return taken;
	}

	private static int steps(final Screen screen, final double dx, final double dy) {
		if (!sharing(screen)) {
			return 1;
		}
		int steps = (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy)) / STEP);
		if (steps <= 1 || steps > MOST) {
			return 1;
		}
		if (!told) {
			told = true;
			KoHsInventoryTweaksClient.LOGGER.info("Drag: a movement of {} px in one frame was walked in {} steps, so no slot under it is skipped.",
				Math.round(Math.max(Math.abs(dx), Math.abs(dy))), steps);
		}
		return steps;
	}
}
