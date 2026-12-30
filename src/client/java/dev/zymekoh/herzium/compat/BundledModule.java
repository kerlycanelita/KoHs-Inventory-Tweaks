package dev.zymekoh.herzium.compat;

import dev.zymekoh.herzium.Herzium;
import java.lang.reflect.InvocationTargetException;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.gui.screens.Screen;

/**
 * The KoHs mods that come inside the jar (version/bundle.gradle), and the door to each one's own settings. They are
 * whole mods, not copies of their code: Fabric Loader loads them, or the player's own copy when there is one, and only
 * their names are needed to open them. A build without them has no door.
 */
public enum BundledModule {
    CRYSTALS("crystal_tweaks", "com.zymekoh.crystaltweaks.client.CrystalTweaksScreen");

    private final String modId;
    /** Where its settings open, newest first: an older copy of the module may only have the last one. */
    private final String[] doors;

    BundledModule(String modId, String... doors) {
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

    /** The version that is running, the one inside or the player's own copy; empty when absent. */
    public String version() {
        return container() == null ? "" : container().getMetadata().getVersion().getFriendlyString();
    }

    /** Whether the running copy is the one inside this jar. */
    public boolean inside() {
        return container() != null && container().getContainingMod()
                .map(parent -> parent.getMetadata().getId().equals("kohs_inventory_tweaks")).orElse(false);
    }

    /** This module's settings, returning to {@code parent}; {@code parent} itself when they cannot open. */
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
                // an older copy of the module: try the next door
            }
        }
        return Class.forName(this.doors[this.doors.length - 1]);
    }

    private ModContainer container() {
        return FabricLoader.getInstance().getModContainer(this.modId).orElse(null);
    }
}
