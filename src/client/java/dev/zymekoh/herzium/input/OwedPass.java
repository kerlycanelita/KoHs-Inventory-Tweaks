package dev.zymekoh.herzium.input;

import dev.zymekoh.herzium.Herzium;
import dev.zymekoh.herzium.mixin.KeyMappingAccessor;
import dev.zymekoh.herzium.mixin.KeybindPassAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * The keybind pass of a tick whose inventory was shown ahead of it.
 *
 * <p>Minecraft opens the inventory inside the pass that also takes that tick's hotbar keys and clicks, lets go of a raised
 * shield and stops a dig. A window shown before the tick leaves all of that behind, because no pass runs under a window,
 * and that is why such an opening used to wait. Here the window comes at once, and the pass it left behind runs in the
 * tick, in its own place, with the clicks that were waiting, the miss penalty there was and the order the player chose:
 * what is sent, and in which tick, is what Minecraft would have sent.</p>
 *
 * <p>Outside Vanilla's order a burst of keys and clicks may need more than one tick, a slot in each. Those that were left
 * for the next one run there, still under the window, and what the player does in it waits for the last of them.</p>
 */
public final class OwedPass {
    private static Screen window;
    private static int missTime;
    private static boolean opening;
    private static boolean running;
    private static int ran;
    /** Passes run for this window; a burst never needs this many. */
    private static int passes;
    private static final int MOST = 6;

    private OwedPass() {
    }

    /** Whether this tick still has something to do besides opening the inventory. */
    public static boolean needed(Minecraft minecraft) {
        return minecraft.player != null && (hotbarClicks(minecraft) > 0 || actionClicks(minecraft) > 0
                || minecraft.player.isUsingItem()
                || minecraft.gameMode != null && minecraft.gameMode.isDestroying());
    }

    /** Whether the mapping is one whose clicks the pass can still take under the window. */
    public static boolean carries(Minecraft minecraft, KeyMapping mapping) {
        return HotbarOrderController.hotbarSlotOf(minecraft, mapping) >= 0
                || mapping == minecraft.options.keyAttack || mapping == minecraft.options.keyUse;
    }

    /** Whether it can run under a window. A creative toolbar key has to be seen held, so those openings still wait. */
    public static boolean fits(Minecraft minecraft) {
        return minecraft.player != null && !minecraft.player.isSpectator()
                && !minecraft.options.keySaveHotbarActivator.isDown() && !minecraft.options.keyLoadHotbarActivator.isDown();
    }

    /** Shows the window and keeps what it would have taken with it: opening one zeroes the clicks of the hotbar keys. */
    public static void open(Minecraft minecraft, Runnable show) {
        KeyMapping[] slots = minecraft.options.keyHotbarSlots;
        int[] waiting = new int[slots.length];
        for (int slot = 0; slot < slots.length; slot++) {
            waiting[slot] = clicks(slots[slot]);
        }
        missTime = ((KeybindPassAccessor) minecraft).herzium$getMissTime();
        opening = true;
        try {
            show.run();
        } finally {
            opening = false;
        }
        window = minecraft.screen;
        passes = 0;
        if (window == null) {
            return;
        }
        for (int slot = 0; slot < slots.length; slot++) {
            ((KeyMappingAccessor) slots[slot]).herzium$setPendingClickCount(waiting[slot]);
        }
    }

    /**
     * Where Minecraft's own pass would have run, in every client tick. When the player already closed the window, that
     * pass has just run by itself with the same clicks; when something else took its place, opening it dropped them.
     */
    public static void run(Minecraft minecraft) {
        Screen left = window;
        if (left == null) {
            return;
        }
        window = null;
        if (minecraft.screen != left || minecraft.getOverlay() != null || minecraft.player == null) {
            return;
        }
        if (ran++ == 0) {
            Herzium.LOGGER.info("Inventory: it opened at once with keys or clicks of the same tick still waiting; they ran in their tick, as Minecraft runs them.");
        }
        KeybindPassAccessor pass = (KeybindPassAccessor) minecraft;
        pass.herzium$setMissTime(missTime);
        running = true;
        try {
            pass.herzium$handleKeybinds();
        } finally {
            running = false;
        }
        if (minecraft.screen != left) {
            return;
        }
        if (HotbarOrderController.leftSomething(minecraft) && ++passes < MOST) {
            // The next tick finds the penalty as this pass leaves it: Vanilla only puts it back while a window is open.
            window = left;
            missTime = pass.herzium$getMissTime();
            return;
        }
        // Minecraft drops, as the window opens, whatever its own pass did not take from the hotbar keys.
        for (KeyMapping slot : minecraft.options.keyHotbarSlots) {
            ((KeyMappingAccessor) slot).herzium$setPendingClickCount(0);
        }
    }

    /** The window is being shown this very moment: the previewed slot stays, its key is still to be taken. */
    public static boolean opening() {
        return opening;
    }

    /** A pass is still to run under the open window. */
    public static boolean waiting() {
        return opening || running || window != null;
    }

    public static boolean running() {
        return running;
    }

    /** Openings of this session that did not wait although something else did. */
    public static int ran() {
        return ran;
    }

    public static void reset() {
        window = null;
    }

    private static int hotbarClicks(Minecraft minecraft) {
        int waiting = 0;
        for (KeyMapping slot : minecraft.options.keyHotbarSlots) {
            waiting += clicks(slot);
        }
        return waiting;
    }

    private static int actionClicks(Minecraft minecraft) {
        return clicks(minecraft.options.keyAttack) + clicks(minecraft.options.keyUse);
    }

    private static int clicks(KeyMapping mapping) {
        return ((KeyMappingAccessor) mapping).herzium$getPendingClickCount();
    }
}
