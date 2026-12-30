package dev.zymekoh.kohsinventorytweaks.screen;

import dev.zymekoh.kohsinventorytweaks.config.ConfigStore;
import java.util.function.Consumer;
import net.minecraft.util.Util;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import org.jspecify.annotations.Nullable;

/** The system's own file window. 26.3 has another one: the port replaces this file. */
final class BenchFiles {
	private BenchFiles() {
	}

	/** Asks for a file with one of these endings and hands its path over; nothing happens when the player cancels. */
	static void open(final String title, final @Nullable String folder, final String words, final Consumer<String> then, final String... endings) {
		String selected;
		try (MemoryStack stack = MemoryStack.stackPush()) {
			PointerBuffer filters = stack.mallocPointer(endings.length);
			for (String ending : endings) {
				filters.put(stack.UTF8("*." + ending));
			}
			filters.flip();
			selected = TinyFileDialogs.tinyfd_openFileDialog(title, folder == null ? "" : folder, filters, words, false);
		}
		if (selected != null && !selected.isBlank()) {
			then.accept(selected);
		}
	}

	static void openExports() {
		try {
			java.nio.file.Files.createDirectories(ConfigStore.exportsDirectory());
			Util.getPlatform().openFile(ConfigStore.exportsDirectory().toFile());
		} catch (java.io.IOException ignored) {
			// The folder could not be made: there is nothing to show.
		}
	}
}
