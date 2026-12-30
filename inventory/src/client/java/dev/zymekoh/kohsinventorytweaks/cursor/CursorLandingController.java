package dev.zymekoh.kohsinventorytweaks.cursor;

import dev.zymekoh.kohsinventorytweaks.compat.CompatibilityFeature;
import dev.zymekoh.kohsinventorytweaks.compat.CompatibilityIssueManager;
import dev.zymekoh.kohsinventorytweaks.mixin.MouseHandlerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

/**
 * The opening lifecycle of Center Mouse Fix and Cursor Landing: which screen is
 * opening, where the release put the pointer, and the one correction each opening
 * may make. Positions come from {@link CursorPlacement}, targets from
 * {@link CursorScreens}, and the moves themselves go through {@link PointerDevice},
 * which knows the window library; nothing else moves the pointer.
 */
public final class CursorLandingController {
	private static final double CURSOR_POSITION_EPSILON = 0.5;
	private static @Nullable Screen openingScreen;
	private static @Nullable CursorTarget openingTarget;
	/** Where this opening's release left the pointer. */
	private static double @Nullable [] releasedPosition;

	private CursorLandingController() {
	}

	public static void onScreenRequested(final @Nullable Screen screen) {
		PointerDevice.opening();
		if (!isScreenHandlingAvailable(screen)) {
			clearAllState();
			return;
		}
		openingScreen = screen;
		openingTarget = CursorScreens.classify(screen);
		releasedPosition = null;
	}

	public static @Nullable double[] overrideReleasePosition(final Minecraft minecraft) {
		Screen screen = minecraft == null ? null : minecraft.screen;
		// A later release/refocus is not another inventory opening. Never re-arm
		// custom landing merely because the same inventory is still on screen.
		if (screen == null || screen != openingScreen || !canPositionCursor(minecraft)) {
			return null;
		}
		CursorTarget target = openingTarget;
		if (target == null || !CursorPlacement.shouldPlace(target)) {
			return null;
		}

		// Let Vanilla attempt its normal center. The opening finalizer also covers
		// an already released mouse (releaseMouse returns without centering then).
		return CursorPlacement.customPoint(target) == null
			? null
			: CursorPlacement.resolve(minecraft, screen, target, false);
	}

	/** Runs inside {@code releaseMouse}, just before Vanilla positions the pointer and gives it back. */
	public static void beforeMouseRelease(final Minecraft minecraft) {
		if (placesThisRelease(minecraft) || centersThisRelease(minecraft)) {
			PointerDevice.beforeRelease(minecraft.getWindow());
		}
	}

	/**
	 * Center Mouse Fix for every other screen the mouse is released for: chests, furnaces,
	 * anvils, villagers and the rest. The release misplaces the pointer there exactly as it does
	 * for the inventory, so the same single move fixes it; a hand that already moved is never
	 * pulled back, and a screen that replaces another keeps the pointer where it was.
	 */
	private static boolean centersThisRelease(final Minecraft minecraft) {
		return minecraft != null && minecraft.screen != null && canPositionCursor(minecraft)
			&& CursorPlacement.centres()
			&& CompatibilityIssueManager.isFeatureAvailable(CompatibilityFeature.INVENTORY_TWEAKS);
	}

	/** Runs inside {@code releaseMouse}, after Vanilla placed the pointer; records where. */
	public static void afterMouseRelease(final Minecraft minecraft, final double x, final double y) {
		boolean places = placesThisRelease(minecraft);
		if (places) {
			releasedPosition = new double[] {x, y};
		}
		if (places || centersThisRelease(minecraft)) {
			PointerDevice.released(x, y);
		}
	}

	private static boolean placesThisRelease(final Minecraft minecraft) {
		Screen screen = minecraft == null ? null : minecraft.screen;
		CursorTarget target = openingTarget;
		return screen != null && screen == openingScreen && canPositionCursor(minecraft)
			&& target != null && CursorPlacement.shouldPlace(target);
	}

	/**
	 * Finishes the opening after {@link Minecraft#setScreen(Screen)} has completed
	 * the whole synchronous transaction.
	 *
	 * <p>This is still the same input event and frame: no tick, render or scheduled
	 * task is crossed. When the release already placed the pointer, the only thing
	 * left to do is follow a target the initialized layout moved, and only while the
	 * pointer is still exactly where the release left it: once it has moved, it
	 * belongs to the player. When Vanilla skipped the release because the mouse was
	 * already free, the pointer is placed here once.</p>
	 */
	public static void onScreenOpened(final Minecraft minecraft, final @Nullable Screen requestedScreen) {
		finishOpening(minecraft, requestedScreen);
		if (minecraft != null) {
			PointerDevice.opened(minecraft);
		}
	}

	/** Every input of this frame has been read. */
	public static void afterInputPoll(final Minecraft minecraft) {
		PointerDevice.afterInputPoll(minecraft);
	}

	private static void finishOpening(final Minecraft minecraft, final @Nullable Screen requestedScreen) {
		Screen screen = minecraft == null ? null : minecraft.screen;
		if (screen == null || screen != requestedScreen || screen != openingScreen) {
			clearAllState();
			return;
		}
		if (!isScreenHandlingAvailable(screen) || !canPositionCursor(minecraft)) {
			clearAllState();
			return;
		}

		CursorTarget target = openingTarget != null ? openingTarget : CursorScreens.classify(screen);
		if (target == null || !CursorPlacement.shouldPlace(target)) {
			clearOpeningState();
			return;
		}

		double[] placement = CursorPlacement.resolve(minecraft, screen, target, true);
		double[] released = releasedPosition;
		if (released == null) {
			// One screen replacing another: nothing has placed the pointer for this opening.
			warp(minecraft, placement);
		} else if (!matches(placement, released)) {
			// The initialized layout moved the target, as an open recipe book can.
			double[] current = PointerDevice.position(minecraft.getWindow());
			if (current != null && matches(current, released)) {
				warp(minecraft, placement);
			}
		}
		// A Vanilla fallback can also open before handleAccumulatedMovement. Deltas
		// sampled before this synchronous landing belong to the old screen/camera,
		// not to a drag in the new inventory. Future callbacks remain untouched.
		MouseHandlerAccessor mouse = (MouseHandlerAccessor) minecraft.mouseHandler;
		mouse.kohsInventoryTweaks$setAccumulatedDX(0.0);
		mouse.kohsInventoryTweaks$setAccumulatedDY(0.0);
		clearOpeningState();
	}

	private static boolean matches(final double[] current, final double[] expected) {
		return Math.abs(current[0] - expected[0]) <= CURSOR_POSITION_EPSILON
			&& Math.abs(current[1] - expected[1]) <= CURSOR_POSITION_EPSILON;
	}

	private static boolean canPositionCursor(final Minecraft minecraft) {
		return minecraft != null && minecraft.isWindowActive()
			&& minecraft.getWindow().isFocused() && !minecraft.getWindow().isMinimized();
	}

	private static void clearOpeningState() {
		openingScreen = null;
		openingTarget = null;
		releasedPosition = null;
	}

	private static void clearAllState() {
		clearOpeningState();
	}

	private static void warp(final Minecraft minecraft, final double[] position) {
		if (minecraft == null || position == null) {
			return;
		}
		((MouseHandlerAccessor) minecraft.mouseHandler).kohsInventoryTweaks$setXpos(position[0]);
		((MouseHandlerAccessor) minecraft.mouseHandler).kohsInventoryTweaks$setYpos(position[1]);

		double[] current = PointerDevice.position(minecraft.getWindow());
		if (current == null || !matches(current, position)) {
			PointerDevice.move(minecraft.getWindow(), position[0], position[1]);
		}
	}

	private static boolean isScreenHandlingAvailable(final @Nullable Screen screen) {
		CursorTarget target = CursorScreens.classify(screen);
		if (target == null) {
			return false;
		}
		return CursorPlacement.shouldPlace(target);
	}
}
