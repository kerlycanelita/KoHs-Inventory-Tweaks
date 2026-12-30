package dev.zymekoh.herzium.compat;

import dev.zymekoh.herzium.Herzium;
import java.lang.reflect.InvocationTargetException;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.gui.screens.Screen;

/**
 * Other KoHs mods a player may have beside this one, and the door to each one's own settings. They are optional and
 * nothing of theirs is in this jar: only their names are known here, and without the mod there is no door.
 */
public enum CompanionMod {
    CRYSTALS("crystal_tweaks", "com.zymekoh.crystaltweaks.client.CrystalTweaksScreen");

    private final String modId;
    /** Where its settings open, newest first: an older version of the mod may only have the last one. */
    private final String[] doors;

    CompanionMod(String modId, String... doors) {
        this.modId = modId;
        this.doors = doors;
    }

    public String key() {
        return "herzium.module." + name().toLowerCase(Locale.ROOT);
    }

    public String modId() {
        return this.modId;
    }

    public boolean present() {
        return FabricLoader.getInstance().isModLoaded(this.modId);
    }

    /** The version that is running; empty when it is not installed. */
    public String version() {
        return container() == null ? "" : container().getMetadata().getVersion().getFriendlyString();
    }

    /** This mod's settings, returning to {@code parent}; {@code parent} itself when they cannot open. */
    public Screen open(Screen parent) {
        try {
            Class<?> type = door();
            try {
                return (Screen) type.getMethod("open", Screen.class).invoke(null, parent);
            } catch (NoSuchMethodException noDoor) {
                return (Screen) type.getConstructor(Screen.class).newInstance(parent);
            }
        } catch (ReflectiveOperationException | LinkageError | ClassCastException problem) {
            Throwable cause = problem instanceof InvocationTargetException wrapped ? wrapped.getCause() : problem;
            Herzium.LOGGER.error("Could not open the settings of {} {}.", this.modId, version(), cause);
            return parent;
        }
    }

    private Class<?> door() throws ClassNotFoundException {
        for (int index = 0; index < this.doors.length - 1; index++) {
            try {
                return Class.forName(this.doors[index]);
            } catch (ClassNotFoundException older) {
                // an older version of the mod: try the next door
            }
        }
        return Class.forName(this.doors[this.doors.length - 1]);
    }

    private ModContainer container() {
        return FabricLoader.getInstance().getModContainer(this.modId).orElse(null);
    }
}
