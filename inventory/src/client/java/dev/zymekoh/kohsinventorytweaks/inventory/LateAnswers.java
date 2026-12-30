package dev.zymekoh.kohsinventorytweaks.inventory;

import dev.zymekoh.kohsinventorytweaks.KoHsInventoryTweaksClient;
import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The server's answers to the last clicks in a container that is already closed.
 *
 * <p>Minecraft closes a container at once and throws away whatever answer still comes for it. With ping those are the
 * answers to the last clicks, and when one of them says something else than the client had guessed, nobody says it again:
 * the server takes it as told. What stays is an item that is not there, or one that is and cannot be seen, until its slot
 * changes for some other reason.</p>
 *
 * <p>Here the player's own slots of those answers still go where they belong, unless they have changed since the container
 * closed, by a drop, a use, another click or the server itself: that is newer than the answer. The container's side is
 * gone and is left out. A stack for the pointer that comes late is the container's too: the server took it back as it
 * closed, and Minecraft hangs it on the pointer of the next inventory. Nothing is sent and nothing is asked.</p>
 */
public final class LateAnswers {
	/** Past this no answer is on its way any more. */
	private static final long KEPT_NANOS = 5_000_000_000L;

	private static @Nullable AbstractContainerMenu closed;
	private static long closedAt;
	/** The player's inventory as it was when the container closed, and as the answers have left it since. */
	private static ItemStack[] then = new ItemStack[0];
	/** A click has left since: what the server says of the pointer may be about it. */
	private static boolean clicked;
	private static int corrected;

	private LateAnswers() {
	}

	/** The player's container is about to be let go. */
	public static void closing(final Player player) {
		closed = player.containerMenu == player.inventoryMenu ? null : player.containerMenu;
	}

	/** It is gone, and with it whatever was being shown ahead of the server. */
	public static void closed(final Player player) {
		if (closed == null) {
			return;
		}
		closedAt = System.nanoTime();
		clicked = false;
		Inventory inventory = player.getInventory();
		then = new ItemStack[inventory.getContainerSize()];
		for (int slot = 0; slot < then.length; slot++) {
			then[slot] = inventory.getItem(slot).copy();
		}
	}

	/** An answer with every slot of a container has arrived; Minecraft has already looked at it. */
	public static void content(final Player player, final int containerId, final List<ItemStack> items) {
		if (!isLate(player, containerId)) {
			return;
		}
		int slots = Math.min(items.size(), closed.slots.size());
		for (int index = 0; index < slots; index++) {
			put(player, closed.getSlot(index), items.get(index));
		}
	}

	/** The same with a single slot. */
	public static void slot(final Player player, final int containerId, final int index, final ItemStack stack) {
		if (isLate(player, containerId) && index >= 0 && index < closed.slots.size()) {
			put(player, closed.getSlot(index), stack);
		}
	}

	/** The server has put a stack on the pointer; Minecraft has already done so with the menu there is now. */
	public static void carried(final Player player) {
		if (waiting() && !clicked && player.containerMenu == player.inventoryMenu && !player.inventoryMenu.getCarried().isEmpty()) {
			player.inventoryMenu.setCarried(ItemStack.EMPTY);
			corrected++;
		}
	}

	/** A click leaves for whatever is open now. */
	public static void click() {
		clicked = true;
	}

	private static boolean waiting() {
		if (closed != null && System.nanoTime() - closedAt > KEPT_NANOS) {
			closed = null;
		}
		return closed != null;
	}

	private static boolean isLate(final Player player, final int containerId) {
		return waiting() && containerId == closed.containerId && containerId != player.containerMenu.containerId;
	}

	private static void put(final Player player, final Slot from, final ItemStack stack) {
		Inventory inventory = player.getInventory();
		int slot = from.getContainerSlot();
		if (from.container != inventory || slot < 0 || slot >= then.length) {
			return;
		}
		ItemStack now = inventory.getItem(slot);
		if (ItemStack.matches(now, stack) || !ItemStack.matches(now, then[slot])) {
			return;
		}
		inventory.setItem(slot, stack.copy());
		then[slot] = stack.copy();
		if (corrected++ == 0) {
			KoHsInventoryTweaksClient.LOGGER.info("Inventory: an answer of the server came after its container had closed, and put a slot right that would have stayed wrong.");
		}
	}

	/** Slots put right this session. */
	public static int corrected() {
		return corrected;
	}
}
