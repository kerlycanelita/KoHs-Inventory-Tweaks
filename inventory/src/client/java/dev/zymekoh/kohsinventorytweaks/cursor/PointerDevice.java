package dev.zymekoh.kohsinventorytweaks.cursor;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;

import java.nio.DoubleBuffer;

/**
 * What the window library does with the pointer, on the versions of Minecraft that use GLFW. 26.3 moved to SDL and has
 * a class of its own in this place; {@link CursorLandingController} is the only one that asks either of them.
 */
public final class PointerDevice {
	private PointerDevice() {
	}

	/**
	 * Runs inside {@code releaseMouse}, just before Vanilla positions the pointer and leaves disabled-cursor mode.
	 *
	 * <p>Vanilla asks for its position while the cursor is still disabled, and GLFW then puts the pointer back where
	 * it saved it when the mouse was grabbed, which is not always where Minecraft asked: a window resized while
	 * grabbed has a new centre. Leaving disabled mode first turns Vanilla's own request into a real pointer move, so
	 * the landing is a single write made before the screen exists. Nothing reads the pointer back and corrects it
	 * afterwards, so nothing can pull back a hand that already moved, even when an input thread such as Ixeris's runs
	 * the GLFW calls a moment later. Wayland cannot place a free pointer, so there the release stays Vanilla's.</p>
	 */
	static void beforeRelease(final Window window) {
		if (GLFW.glfwGetPlatform() != GLFW.GLFW_PLATFORM_WAYLAND) {
			GLFW.glfwSetInputMode(window.handle(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
		}
	}

	/** Vanilla has released the mouse at this place. GLFW hands its movements over in line: none is left to come. */
	static void released(final double x, final double y) {
	}

	/** A screen is about to open or close; whatever the last one left pending is over. */
	static void opening() {
	}

	/** The screen is open and laid out. */
	static void opened(final Minecraft minecraft) {
	}

	/** Every input of this frame has been read. */
	static void afterInputPoll(final Minecraft minecraft) {
	}

	static double @Nullable [] position(final Window window) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			DoubleBuffer x = stack.mallocDouble(1);
			DoubleBuffer y = stack.mallocDouble(1);
			GLFW.glfwGetCursorPos(window.handle(), x, y);
			return new double[] {x.get(0), y.get(0)};
		}
	}

	static void move(final Window window, final double x, final double y) {
		GLFW.glfwSetCursorPos(window.handle(), x, y);
	}
}
