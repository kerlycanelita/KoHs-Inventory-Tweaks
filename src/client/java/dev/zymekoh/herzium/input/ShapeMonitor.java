package dev.zymekoh.herzium.input;

import dev.zymekoh.herzium.Herzium;
import dev.zymekoh.herzium.config.HerziumConfig;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundAttackPacket; // herzium:attack-packet
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;

/**
 * Watches the shape of every tick this client sends, whoever caused it.
 *
 * <p>A server only sees packets, cut into ticks. Vanilla sends the selected
 * slot before every use, entity hit, finished dig and spear stab of a tick, and
 * never the same hotbar slot twice in a row; two placements in one tick are
 * possible in Vanilla (two clicks inside 50 ms) but uncommon enough that strict
 * anticheats look at them. This counts those three things in the client's own
 * outgoing packets. It only observes: nothing is delayed, dropped or changed,
 * and the counts say when a mod in this instance (Herzium or any other) is
 * producing a tick a server could tell from Vanilla's.</p>
 *
 * <p>Starting a dig is not one of them. {@code startDestroyBlock} sends it
 * without sending the slot first, and {@code continueDestroyBlock}, later in the
 * same tick, sends the slot: a hotbar key and a hit on a block that does not
 * break at once give "dig, slot" in Vanilla itself, in every supported version.
 * Abandoning a dig is sent the same way.</p>
 */
public final class ShapeMonitor {
    /** What this build counts as a click, for the one line the log gets when the monitor starts watching. */
    private static final String WATCHED = "uses, placements, entity interactions"
            + ", entity hits" // herzium:attack-packet
            + ", finished digs"
            + ", spear stabs" // herzium:stab
            ;
    private static boolean announced;
    private static boolean acted;
    private static int placementsThisTick;
    private static int lastSlot = -1;
    private static volatile int ticks;
    private static volatile int slotAfterClick;
    private static volatile int repeatedSlot;
    private static volatile int doublePlacement;
    private static boolean warnedOrder;
    private static boolean warnedRepeat;
    /** Where this tick's last click was sent from, kept until the one warning of the session is out. */
    private static Throwable lastClick;

    private ShapeMonitor() {
    }

    /** Called for every packet the client sends while playing. */
    public static void sent(Packet<?> packet) {
        if (!announced) {
            // Once per session: the hook works and this is what it reads.
            announced = true;
            Herzium.LOGGER.info("Tick shape monitor: watching this client's packets; a hotbar change after {} "
                    + "of the same tick is counted (starting or abandoning a dig is not: Minecraft sends the slot after it).",
                    WATCHED);
        }
        if (packet instanceof ServerboundSetCarriedItemPacket carried) {
            if (!HerziumConfig.get().on(HerziumConfig.Feature.SHAPE_MONITOR)) {
                return;
            }
            if (acted) {
                slotAfterClick++;
                if (!warnedOrder) {
                    warnedOrder = true;
                    // Once per session, with both calls: the click and the change. They name the mod.
                    warn("a hotbar change after a use, a hit or a finished dig of the same tick",
                            "where the hotbar change was sent");
                    Herzium.LOGGER.warn("Tick shape monitor: the click before it.", lastClick);
                    lastClick = null;
                }
            }
            if (carried.getSlot() == lastSlot) {
                repeatedSlot++;
                if (!warnedRepeat) {
                    warnedRepeat = true;
                    warn("the same hotbar slot twice in a row", "where the second one was sent");
                }
            }
            lastSlot = carried.getSlot();
        } else if (packet instanceof ServerboundUseItemOnPacket) {
            clicked();
            if (++placementsThisTick == 2) {
                doublePlacement++;
            }
        } else if (packet instanceof ServerboundUseItemPacket
                || packet instanceof ServerboundInteractPacket
                || packet instanceof ServerboundAttackPacket // herzium:attack-packet
                || packet instanceof ServerboundPlayerActionPacket action && sentAfterSlot(action)) {
            clicked();
        }
    }

    private static void clicked() {
        acted = true;
        if (!warnedOrder && HerziumConfig.get().on(HerziumConfig.Feature.SHAPE_MONITOR)) {
            lastClick = new Throwable("where the click was sent");
        }
    }

    /**
     * The actions Vanilla always sends after the slot of the same tick: a dig that finishes, and a
     * spear's stab. Starting and abandoning a dig go out before the slot (see the class comment), and
     * so do an offhand swap and a drop: none of those is a click here.
     */
    private static boolean sentAfterSlot(ServerboundPlayerActionPacket packet) {
        return switch (packet.getAction()) {
            case STOP_DESTROY_BLOCK -> true;
            case STAB -> true; // herzium:stab
            default -> false;
        };
    }

    /** Called when the client tick ends; that is where the server cuts ticks too. */
    public static void tickEnded() {
        acted = false;
        placementsThisTick = 0;
        ticks++;
    }

    public static void reset() {
        if (ticks > 0 && HerziumConfig.get().on(HerziumConfig.Feature.SHAPE_MONITOR)) {
            // What the world that ends leaves in the log. The first two are 0 unless a mod changes the order of the packets.
            Herzium.LOGGER.info("Tick shape monitor, last world: {} ticks, {} hotbar changes after a click, {} times the same slot twice, {} ticks with two placements.",
                    ticks, slotAfterClick, repeatedSlot, doublePlacement);
        }
        acted = false;
        placementsThisTick = 0;
        lastSlot = -1;
        ticks = slotAfterClick = repeatedSlot = doublePlacement = 0;
        warnedOrder = warnedRepeat = false;
        lastClick = null;
    }

    private static void warn(String what, String where) {
        Herzium.LOGGER.warn("Tick shape monitor: this client sent {}. Vanilla never does; a mod in this "
                + "instance is changing the order of your packets. The counters are in the settings, in Speed.", what,
                new Throwable(where));
    }

    public static int ticks() { return ticks; }

    public static int slotAfterClick() { return slotAfterClick; }

    public static int repeatedSlot() { return repeatedSlot; }

    public static int doublePlacement() { return doublePlacement; }
}
