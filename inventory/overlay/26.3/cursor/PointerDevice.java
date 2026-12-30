package dev.zymekoh.kohsinventorytweaks.cursor;

import com.mojang.blaze3d.platform.Window;
import dev.zymekoh.kohsinventorytweaks.KoHsInventoryTweaksClient;
import dev.zymekoh.kohsinventorytweaks.mixin.MouseHandlerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLEvents;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

/**
 * What SDL does with the pointer, for Minecraft 26.3 and 26.4. {@link CursorLandingController} is the only one that asks.
 *
 * <p><b>Old movements.</b> Movements reach the game through a queue: SDL's own, and a second one when a mod such as
 * Ixeris reads SDL on another thread. The ones the hand made for the camera may still be in it when a screen opens,
 * and they carry the place of SDL's captured pointer, which follows the camera and can be anywhere in the window.
 * Read with the screen already open they took the pointer there until a newer one arrived, so a key or a click of
 * that instant acted on another slot. It needed a hand in motion, and it was nearly certain when the opening had to
 * wait for its tick, which is how one goes in the middle of a fight. So a mark goes into SDL's queue once the pointer
 * is in place: whatever is read before it is older than the opening, and is dropped; from it on every movement is the
 * hand's, and none is held back, delayed or corrected.</p>
 *
 * <p><b>The real pointer.</b> SDL does not move it while the click that gave the window its focus lasts, and Windows
 * ignores a request now and then. Minecraft reads the system's pointer at the end of {@code setScreen}; when it is
 * farther from the place asked for than a hand could have taken it since the release, it is asked for again there,
 * before anything is drawn, straight to the system. Anything nearer is the hand's own movement and stays: in two
 * evenings of play, 20 of 428 openings had it 2 to 9 px away, which is a hand in motion for the few milliseconds the
 * screen takes to open.</p>
 *
 * <p>It has no switch: from 26.3 Minecraft centres the pointer itself, and this only covers what is left. Debug
 * capture: one line the first time, one if the pointer had to be placed again, and what the openings of each world
 * did when it is left.</p>
 */
public final class PointerDevice {
	/** Pixels between the place asked for and the system's pointer that a rounded centre explains. */
	private static final double ARRIVED = 2.0;
	/** The fastest a hand takes the pointer, in pixels a millisecond, and the most that is put down to it. */
	private static final double HAND = 5.0;
	private static final double HAND_AT_MOST = 80.0;
	private static final int TRIES = 3;
	/** The mark is read within a frame or two; past this it is not coming, and nothing waits for it. */
	private static final long LOST_NANOS = 250_000_000L;
	private static final long LOOK_NANOS = 60_000_000L;

	/** SDL's number for the mark: 0 until it is asked for, -1 when SDL has none to give. */
	private static int markType;
	private static int mark;
	private static boolean waiting;
	private static long placedAt;

	private static boolean asked;
	private static double askedX;
	private static double askedY;
	private static long askedAt;

	private static boolean announced;
	private static boolean warned;
	private static boolean inWorld;
	private static int openings;
	private static int dropped;
	private static int farthest;
	private static int again;
	private static long slowest;
	private static long spent;
	/** Where the hand has the pointer a moment after an opening, for the report only. */
	private static boolean looking;
	private static int looks;
	private static long driftSum;
	private static int driftMost;

	private PointerDevice() {
	}

	/**
	 * Nothing before the release. SDL keeps the place Vanilla asks for while the mouse is captured and puts the
	 * pointer there as the capture ends: one move. Ending it first, as GLFW needs, showed the pointer for an instant
	 * where the captured one was.
	 */
	static void beforeRelease(final Window window) {
	}

	/** Vanilla has released the mouse at this place. */
	static void released(final double x, final double y) {
		asked = true;
		askedX = x;
		askedY = y;
		askedAt = System.nanoTime();
	}

	/** A screen is about to open or close; whatever the last one left pending is over. */
	static void opening() {
		asked = false;
		waiting = false;
		looking = false;
	}

	/** The screen is open and laid out, and Minecraft has just read where the system's pointer is. */
	static void opened(final Minecraft minecraft) {
		if (!asked) {
			return;
		}
		asked = false;
		MouseHandler mouse = minecraft.mouseHandler;
		if (mouse.isMouseGrabbed()) {
			return;
		}
		MouseHandlerAccessor pointer = (MouseHandlerAccessor) mouse;
		long start = System.nanoTime();
		double leftX = pointer.kohsInventoryTweaks$getXpos();
		double leftY = pointer.kohsInventoryTweaks$getYpos();
		int tries = 0;
		while (tries < TRIES && away(pointer) > allowed() && place(minecraft.getWindow())) {
			askedAt = System.nanoTime();
			mouse.resyncMousePosition();
			tries++;
		}
		if (tries > 0) {
			again++;
			if (!warned) {
				warned = true;
				KoHsInventoryTweaksClient.LOGGER.warn("Pointer: the system left it at {},{} and not at {},{}; placed again, now at {},{}.",
					Math.round(leftX), Math.round(leftY), Math.round(askedX), Math.round(askedY),
					Math.round(pointer.kohsInventoryTweaks$getXpos()), Math.round(pointer.kohsInventoryTweaks$getYpos()));
			}
		}
		mark();
		placedAt = System.nanoTime();
		slowest = Math.max(slowest, placedAt - start);
		spent += placedAt - start;
		openings++;
		looking = true;
		if (!announced) {
			announced = true;
			KoHsInventoryTweaksClient.LOGGER.info("Pointer: every opening is checked against the system's pointer, and movements older than it are dropped{}.",
				waiting ? "" : " (SDL gave no mark: old movements stay)");
		}
	}

	private static double away(final MouseHandlerAccessor pointer) {
		return Math.max(Math.abs(pointer.kohsInventoryTweaks$getXpos() - askedX), Math.abs(pointer.kohsInventoryTweaks$getYpos() - askedY));
	}

	/** How far from the place asked for the pointer may be and still be where the hand has it. */
	private static double allowed() {
		return ARRIVED + Math.min(HAND_AT_MOST, HAND * (System.nanoTime() - askedAt) / 1_000_000.0);
	}

	/** Straight to the system: SDL's own request is the one that was not carried out. False where there is no such call. */
	private static boolean place(final Window window) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			IntBuffer left = stack.mallocInt(1);
			IntBuffer top = stack.mallocInt(1);
			return SDLVideo.SDL_GetWindowPosition(window.handle(), left, top)
				&& SDLMouse.SDL_WarpMouseGlobal(left.get(0) + (float) askedX, top.get(0) + (float) askedY);
		}
	}

	/**
	 * Puts a mark behind everything queued so far. Reading the system's pointer has just made any other input thread
	 * finish what the release asked of it, so nothing older than the opening can come after it.
	 */
	private static void mark() {
		if (markType == 0) {
			int given = SDLEvents.SDL_RegisterEvents(1);
			markType = given == 0 ? -1 : given;
		}
		if (markType == -1) {
			return;
		}
		try (MemoryStack stack = MemoryStack.stackPush()) {
			SDL_Event event = SDL_Event.calloc(stack);
			event.user().type(markType).code(++mark);
			waiting = SDLEvents.SDL_PushEvent(event);
		}
	}

	/** Whether this event is a mark, which is nobody else's; the one of the last opening ends the wait. */
	public static boolean isMark(final SDL_Event event) {
		if (markType <= 0 || event.type() != markType) {
			return false;
		}
		if (event.user().code() == mark) {
			waiting = false;
		}
		return true;
	}

	/** Whether this movement is older than the opening and must not move the pointer. */
	public static boolean isOld(final MouseHandler mouse, final double x, final double y) {
		if (!waiting) {
			return false;
		}
		if (mouse.isMouseGrabbed() || System.nanoTime() - placedAt > LOST_NANOS) {
			waiting = false;
			return false;
		}
		dropped++;
		farthest = Math.max(farthest, (int) Math.round(Math.max(
			Math.abs(x - ((MouseHandlerAccessor) mouse).kohsInventoryTweaks$getXpos()), Math.abs(y - ((MouseHandlerAccessor) mouse).kohsInventoryTweaks$getYpos()))));
		return true;
	}

	/** Every input of this frame has been read. */
	static void afterInputPoll(final Minecraft minecraft) {
		if (looking && System.nanoTime() - placedAt > LOOK_NANOS) {
			looking = false;
			if (!minecraft.mouseHandler.isMouseGrabbed()) {
				int drift = (int) Math.round(away((MouseHandlerAccessor) minecraft.mouseHandler));
				looks++;
				driftSum += drift;
				driftMost = Math.max(driftMost, drift);
			}
		}
		if (inWorld != (minecraft.level != null)) {
			inWorld = minecraft.level != null;
			if (!inWorld && openings > 0) {
				KoHsInventoryTweaksClient.LOGGER.info("Pointer, last world: {} openings, {} old movements dropped (the farthest would have moved it {} px), "
						+ "{} placed again; the check took {} us on average, {} at most; after 60 ms the hand had it {} px away on average, {} at most.",
					openings, dropped, farthest, again, spent / openings / 1_000L, slowest / 1_000L, looks == 0 ? 0 : driftSum / looks, driftMost);
			}
			openings = dropped = farthest = again = looks = driftMost = 0;
			slowest = spent = driftSum = 0L;
		}
	}

	static double @Nullable [] position(final Window window) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			FloatBuffer x = stack.mallocFloat(1);
			FloatBuffer y = stack.mallocFloat(1);
			SDLMouse.SDL_GetMouseState(x, y);
			return new double[] {x.get(0), y.get(0)};
		}
	}

	static void move(final Window window, final double x, final double y) {
		released(x, y);
		SDLMouse.SDL_WarpMouseInWindow(window.handle(), (float) x, (float) y);
	}
}
