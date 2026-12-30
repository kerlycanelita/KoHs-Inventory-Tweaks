package dev.zymekoh.herzium.input;

import com.mojang.blaze3d.platform.InputConstants;
import dev.zymekoh.herzium.config.HerziumConfig;
import dev.zymekoh.herzium.mixin.KeyMappingAccessor;
import dev.zymekoh.herzium.mixin.KeybindPassAccessor;
import dev.zymekoh.herzium.mixin.MultiPlayerGameModeInvoker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Adapts the optional slot-order policy to the existing Vanilla input pass. */
public final class HotbarOrderController {
    private static final HotbarOrderPolicy POLICY = new HotbarOrderPolicy();
    private static HotbarOrder passOrder = HotbarOrder.VANILLA;
    private static HotbarOrderPolicy.Options passOptions = HotbarOrderPolicy.Options.LEGACY;
    private static boolean passCaptured;
    private static boolean passHoldGuard;
    /** The game is not hearing attacks in this pass and one is waiting: it goes to the next. */
    private static boolean passDeaf;
    /** What Minecraft itself waits after hitting the air; a closed window leaves a thousand times that. */
    private static final int A_MISS = 10;
    private static int firstHits;
    /** Keys seen going down and not yet up: a second "down" for one of them is the keyboard repeating it. */
    private static final java.util.Set<InputConstants.Key> HELD = new java.util.HashSet<>();
    private static InputConstants.Key repeatedKey;

    private HotbarOrderController() { }

    public static void observeLogicalKey(InputConstants.Key key) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ordinarySelection(minecraft)) return;
        int mask = 0;
        for (int slot = 0; slot < minecraft.options.keyHotbarSlots.length && slot < 9; slot++) {
            if (clicked(minecraft.options.keyHotbarSlots[slot], key)) mask |= 1 << slot;
        }
        if (clicked(minecraft.options.keyUse, key)) mask |= 1 << HotbarOrderPolicy.USE;
        if (clicked(minecraft.options.keyAttack, key)) mask |= 1 << HotbarOrderPolicy.ATTACK;
        if (clicked(minecraft.options.keySwapOffhand, key)) mask |= 1 << HotbarOrderPolicy.SWAP;
        if (clicked(minecraft.options.keyDrop, key)) mask |= 1 << HotbarOrderPolicy.DROP;
        boolean repeat = key.equals(repeatedKey);
        repeatedKey = null;
        if (repeat) {
            HerziumConfig config = HerziumConfig.get();
            HotbarOrder order = config.hotbarOrder();
            HotbarOrderPolicy.Options options = config.burstOptions();
            POLICY.recordRepeat(mask, order == HotbarOrder.HERZIUM && options.repeatFilter(),
                    order != HotbarOrder.VANILLA && options.mouseKeys());
            return;
        }
        // One press, one serial, even when the key is bound to several mappings.
        HerziumConfig config = HerziumConfig.get();
        boolean pair = config.hotbarOrder() == HotbarOrder.HERZIUM && config.pairSlips();
        POLICY.recordEvent(mask, System.nanoTime(), selectedSlot(minecraft), pair,
                pair && idle(minecraft.player.getMainHandItem()) && idle(minecraft.player.getOffhandItem()));
    }

    /** A hand whose use does nothing: empty, a sword, a mace or a totem. */
    private static boolean idle(ItemStack stack) {
        return stack.isEmpty() || stack.is(ItemTags.SWORDS) || stack.is(Items.MACE) || stack.is(Items.TOTEM_OF_UNDYING);
    }

    /** Vanilla is about to use the item in hand, whoever asked for it. */
    public static void noteUseRun(Minecraft minecraft) {
        if (minecraft.player != null) POLICY.noteUseRun(selectedSlot(minecraft));
    }

    /** Clicks moved behind the key pressed with them, this session. */
    public static int pairedSlips() {
        return POLICY.pairedSlips();
    }

    /** Vanilla is about to mark the key down or up; "down" while it is already down is a repeat. */
    public static void noteKeyState(InputConstants.Key key, boolean down) {
        if (!down) {
            HELD.remove(key);
            if (key.equals(repeatedKey)) repeatedKey = null;
        } else if (!HELD.add(key)) {
            repeatedKey = key;
        } else {
            repeatedKey = null;
        }
    }

    /** Vanilla released every key (a screen opened, the window lost focus): nothing is held any more. */
    public static void forgetHeldKeys() {
        HELD.clear();
        repeatedKey = null;
    }

    public static void beginPass(Minecraft minecraft) {
        boolean ordinary = ordinarySelection(minecraft);
        passOrder = ordinary ? HerziumConfig.get().hotbarOrder() : HotbarOrder.VANILLA;
        passOptions = ordinary ? HerziumConfig.get().burstOptions() : HotbarOrderPolicy.Options.LEGACY;
        passCaptured = false;
        passHoldGuard = ordinary && passOrder != HotbarOrder.VANILLA
                && HerziumConfig.get().holdGuard();
        passDeaf = ordinary && deafToAttack(minecraft);
        if (passDeaf && firstHits++ == 0) {
            dev.zymekoh.herzium.Herzium.LOGGER.info("First hit: an attack pressed right after a window closed waits for the next tick, where Minecraft would lose it.");
        }
        POLICY.beginPass(passOrder, passOptions, selectedSlot(minecraft), clickCounts(minecraft), passDeaf);
        ImmediateHotbarInput.notePassStart();
    }

    /** The hotbar slot a mapping selects, or -1 for any other mapping. */
    public static int hotbarSlotOf(Minecraft minecraft, KeyMapping mapping) {
        KeyMapping[] slots = minecraft.options.keyHotbarSlots;
        for (int slot = 0; slot < slots.length; slot++) {
            if (slots[slot] == mapping) return slot;
        }
        return -1;
    }

    /** The action type of a mapping (use, attack, offhand swap, drop), or -1. */
    public static int actionTypeOf(Minecraft minecraft, KeyMapping mapping) {
        if (mapping == minecraft.options.keyUse) return HotbarOrderPolicy.USE;
        if (mapping == minecraft.options.keyAttack) return HotbarOrderPolicy.ATTACK;
        if (mapping == minecraft.options.keySwapOffhand) return HotbarOrderPolicy.SWAP;
        if (mapping == minecraft.options.keyDrop) return HotbarOrderPolicy.DROP;
        return -1;
    }

    /** True when this pass must leave the slot's click queued for the next tick. */
    public static boolean defersHotbarClick(int slot) {
        return POLICY.defers(slot);
    }

    public static void hotbarClickConsumed(int slot, int remainingClicks) {
        POLICY.consumed(slot, remainingClicks);
    }

    /** False when the pass must leave this action click queued, with the key pressed before it. */
    public static boolean allowsActionClick(int type) {
        return !(passDeaf && type == HotbarOrderPolicy.ATTACK) && POLICY.allowsAction(type);
    }

    /** False when the click Vanilla just consumed was a keyboard repeat the options drop. */
    public static boolean actionClickConsumed(int type, int remainingClicks) {
        return POLICY.actionConsumed(type, remainingClicks);
    }

    /**
     * A Use press of this tick waits for the next one, and the key is still
     * down. Vanilla would start a held use right now, with the item the press
     * was held back from: the hold waits with its click.
     */
    public static boolean heldUseWaits() {
        return passHoldGuard && POLICY.waits(HotbarOrderPolicy.USE);
    }

    /** The same for a held Attack, which would start breaking a block with the item before the key. */
    public static boolean heldAttackWaits() {
        return passDeaf || passHoldGuard && POLICY.waits(HotbarOrderPolicy.ATTACK);
    }

    /** The offhand swap is about to be sent: the slot first where the options say so, then the picture. */
    public static void beforeOffhandSwap(Minecraft minecraft) {
        sendSlotBeforeOffhandAction(minecraft);
        SwapPreview.arm(minecraft);
    }

    /** Whether the pass that has just run left a key or a click, on purpose, for the next tick. */
    static boolean leftSomething(Minecraft minecraft) {
        KeyMapping[] slots = minecraft.options.keyHotbarSlots;
        for (int slot = 0; slot < Math.min(9, slots.length); slot++) {
            if (POLICY.defers(slot) && pendingClicks(slots[slot]) > 0) return true;
        }
        return POLICY.waits(HotbarOrderPolicy.USE) && pendingClicks(minecraft.options.keyUse) > 0
                || POLICY.waits(HotbarOrderPolicy.ATTACK) && pendingClicks(minecraft.options.keyAttack) > 0;
    }

    public static boolean acceptSelection(int slot) {
        return !ordinarySelection(Minecraft.getInstance()) || POLICY.acceptSelection(slot);
    }

    public static int previewPendingSlot(Minecraft minecraft) {
        HerziumConfig config = HerziumConfig.get();
        return POLICY.preview(clickCounts(minecraft), config.hotbarOrder(), config.burstOptions(),
                selectedSlot(minecraft), deafToAttack(minecraft));
    }

    /**
     * Vanilla sends an offhand swap or a drop straight away, but the slot its
     * hotbar keys selected only at the next use, attack or tick. A key and a
     * swap in the same tick therefore swapped the item held before the key.
     * With the option on, the server learns the slot first, the way Vanilla
     * already sends it before a use or an attack.
     */
    public static void sendSlotBeforeOffhandAction(Minecraft minecraft) {
        if (passOrder == HotbarOrder.VANILLA || !passOptions.offhandSync() || minecraft.gameMode == null) return;
        ((MultiPlayerGameModeInvoker) minecraft.gameMode).herzium$ensureHasSentCarriedItem();
    }

    public static void captureAlternatePass(Minecraft minecraft) {
        if (passOrder != HotbarOrder.VANILLA && !passCaptured) {
            passCaptured = true;
            ImmediateHotbarInput.markVanillaHotbarPassCompleted(minecraft);
        }
    }

    /** End of Vanilla's keybind pass: seal it if nothing did, then close it. */
    public static void captureRemainingPass(Minecraft minecraft) {
        if (!passCaptured) {
            passCaptured = true;
            ImmediateHotbarInput.markVanillaHotbarPassCompleted(minecraft);
        }
        POLICY.endPass();
    }

    /** Vanilla's wheel just changed the selected slot; a last-press order treats it as the newest input. */
    public static void observeWheelSelection(Minecraft minecraft) {
        if (!ordinarySelection(minecraft) || !HerziumConfig.get().hotbarOrder().lastPressWins()) return;
        POLICY.noteWheel(selectedSlot(minecraft));
    }

    public static String configuredOrderName() { return HerziumConfig.get().hotbarOrder().name(); }

    public static void reset() {
        POLICY.reset();
        passOrder = HotbarOrder.VANILLA;
        passOptions = HotbarOrderPolicy.Options.LEGACY;
        passCaptured = false;
        passHoldGuard = false;
        passDeaf = false;
        OwedPass.reset();
        forgetHeldKeys();
    }

    /**
     * Whether the tick about to run would lose an attack that is waiting. While a window is open Minecraft holds a
     * penalty over the attack key, and lifts it in the first tick that finds the key up: the hit pressed before that
     * tick does nothing, and neither does the button for as long as it stays down.
     */
    private static boolean deafToAttack(Minecraft minecraft) {
        return pendingClicks(minecraft.options.keyAttack) > 0
                && ((KeybindPassAccessor) minecraft).herzium$getMissTime() > A_MISS
                && HerziumConfig.get().on(HerziumConfig.Feature.FIRST_HIT);
    }

    /** Hits that would have been lost, this session. */
    public static int firstHits() {
        return firstHits;
    }

    private static int pendingClicks(KeyMapping mapping) {
        return ((KeyMappingAccessor) mapping).herzium$getPendingClickCount();
    }

    private static boolean clicked(KeyMapping mapping, InputConstants.Key key) {
        KeyMappingAccessor accessor = (KeyMappingAccessor) mapping;
        return accessor.herzium$getBoundKey().equals(key) && accessor.herzium$getPendingClickCount() > 0;
    }

    private static int[] clickCounts(Minecraft minecraft) {
        KeyMapping[] slots = minecraft.options.keyHotbarSlots;
        int[] counts = new int[HotbarOrderPolicy.TYPES];
        for (int slot = 0; slot < Math.min(9, slots.length); slot++) {
            counts[slot] = pendingClicks(slots[slot]);
        }
        counts[HotbarOrderPolicy.USE] = pendingClicks(minecraft.options.keyUse);
        counts[HotbarOrderPolicy.ATTACK] = pendingClicks(minecraft.options.keyAttack);
        counts[HotbarOrderPolicy.SWAP] = pendingClicks(minecraft.options.keySwapOffhand);
        counts[HotbarOrderPolicy.DROP] = pendingClicks(minecraft.options.keyDrop);
        return counts;
    }

    private static int selectedSlot(Minecraft minecraft) {
        return minecraft.player == null ? -1 : minecraft.player.getInventory().getSelectedSlot();
    }

    private static boolean ordinarySelection(Minecraft minecraft) {
        return minecraft.player != null
                && !minecraft.player.isSpectator()
                && (minecraft.screen == null || OwedPass.running())
                && minecraft.getOverlay() == null
                && !(minecraft.player.hasInfiniteMaterials()
                        && (minecraft.options.keySaveHotbarActivator.isDown()
                                || minecraft.options.keyLoadHotbarActivator.isDown()));
    }
}
