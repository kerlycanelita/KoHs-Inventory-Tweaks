package dev.zymekoh.kohsinventorytweaks.inventory;

import dev.zymekoh.kohsinventorytweaks.mixin.AbstractContainerScreenAccessor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/**
 * The slot under the pointer, and a click on one, in 26.4: every slot is a widget, and the screen
 * looks for the one under the live pointer each time it needs it, instead of remembering the one it
 * drew last. Shortcuts follow the pointer by themselves there.
 */
public final class SlotAccess {
	private SlotAccess() {
	}

	/** The slot this screen would act on now. */
	public static @Nullable Slot hovered(final AbstractContainerScreen<?> screen) {
		SlotWidget widget = ((AbstractContainerScreenAccessor) screen).kohsInventoryTweaks$getHoveredSlot();
		return widget == null ? null : widget.slot();
	}

	/** The slot under a press: the pointer is where the press was. */
	static @Nullable Slot pressed(final AbstractContainerScreen<?> screen, final MouseButtonEvent event) {
		return hovered(screen);
	}

	/** Nothing to hand back: the fence has already put the pointer where the kept input was made. */
	static void setHovered(final AbstractContainerScreen<?> screen, final @Nullable Slot slot) {
	}

	/** The click Vanilla would make on this slot, through the screen's own method. */
	static void click(final AbstractContainerScreen<?> screen, final Slot slot, final int button, final ContainerInput input) {
		AbstractContainerScreenAccessor access = (AbstractContainerScreenAccessor) screen;
		access.kohsInventoryTweaks$slotClicked(access.kohsInventoryTweaks$getHoveredSlot(), slot.index, button, input);
	}
}
