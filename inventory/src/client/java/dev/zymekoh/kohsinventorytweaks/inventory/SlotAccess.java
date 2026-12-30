package dev.zymekoh.kohsinventorytweaks.inventory;

import dev.zymekoh.kohsinventorytweaks.mixin.AbstractContainerScreenAccessor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/**
 * The slot under the pointer, and a click on one, as this Minecraft keeps them: up to 26.3 the
 * screen remembers the slot it last drew under the pointer. 26.4 has a class of its own.
 */
public final class SlotAccess {
	private SlotAccess() {
	}

	/** The slot this screen would act on now. */
	public static @Nullable Slot hovered(final AbstractContainerScreen<?> screen) {
		return ((AbstractContainerScreenAccessor) screen).kohsInventoryTweaks$getHoveredSlot();
	}

	/** The slot under a press, which the last drawn frame may not have seen yet. */
	static @Nullable Slot pressed(final AbstractContainerScreen<?> screen, final MouseButtonEvent event) {
		SlotTargeting.refresh(screen, event.x(), event.y(), false);
		return hovered(screen);
	}

	/** Hands back the slot a kept input was made on. */
	static void setHovered(final AbstractContainerScreen<?> screen, final @Nullable Slot slot) {
		((AbstractContainerScreenAccessor) screen).kohsInventoryTweaks$setHoveredSlot(slot);
	}

	/** The click Vanilla would make on this slot, through the screen's own method. */
	static void click(final AbstractContainerScreen<?> screen, final Slot slot, final int button, final ContainerInput input) {
		((AbstractContainerScreenAccessor) screen).kohsInventoryTweaks$slotClicked(slot, slot.index, button, input);
	}
}
