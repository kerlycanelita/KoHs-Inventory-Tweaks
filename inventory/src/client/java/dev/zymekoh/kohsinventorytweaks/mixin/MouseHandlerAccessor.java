package dev.zymekoh.kohsinventorytweaks.mixin;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MouseHandler.class)
public interface MouseHandlerAccessor {
	@Accessor("xpos")
	double kohsInventoryTweaks$getXpos();

	@Accessor("ypos")
	double kohsInventoryTweaks$getYpos();

	@Accessor("xpos")
	void kohsInventoryTweaks$setXpos(double value);

	@Accessor("ypos")
	void kohsInventoryTweaks$setYpos(double value);

	@Accessor("accumulatedDX")
	void kohsInventoryTweaks$setAccumulatedDX(double value);

	@Accessor("accumulatedDY")
	void kohsInventoryTweaks$setAccumulatedDY(double value);

	/**
	 * The mouse button currently held down, or null when none is.
	 *
	 * <p>The public {@code isLeftPressed}/{@code isRightPressed} pair cannot answer this:
	 * Vanilla only assigns them inside the {@code screen == null} branch of
	 * {@code onButton}, so a button released while any screen is open stays reported as
	 * pressed until the next press-and-release in the world. {@code activeButton} is
	 * assigned before that branch, on both edges, and is therefore the one field that is
	 * always symmetric.</p>
	 */
	@Accessor("activeButton")
	@Nullable MouseButtonInfo kohsInventoryTweaks$getActiveButton();

	/** The button of the last click, which a double click has to repeat; -1 matches none. */
	@Accessor("lastClickButton")
	void kohsInventoryTweaks$setLastClickButton(int button);

	/** Minecraft's own mouse entry points, for handing over input the fence kept. */
	@Invoker("onButton")
	void kohsInventoryTweaks$onButton(long window, MouseButtonInfo button, int action);

	@Invoker("onScroll")
	void kohsInventoryTweaks$onScroll(long window, double horizontal, double vertical);
}
