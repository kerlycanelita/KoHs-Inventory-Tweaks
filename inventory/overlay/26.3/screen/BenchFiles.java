package dev.zymekoh.kohsinventorytweaks.screen;

import com.mojang.blaze3d.Blaze3D;
import dev.zymekoh.kohsinventorytweaks.config.ConfigStore;
import dev.zymekoh.kohsinventorytweaks.platform.SdlFileDialog;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/** The system's own file window, through SDL: the answer comes later, on the game's thread. */
final class BenchFiles {
	private BenchFiles() {
	}

	/** Asks for a file with one of these endings and hands its path over; nothing happens when the player cancels. */
	static void open(final String title, final @Nullable String folder, final String words, final Consumer<String> then, final String... endings) {
		SdlFileDialog.open(folder, words, String.join(";", endings), selected -> {
			if (selected != null && !selected.isBlank()) {
				then.accept(selected);
			}
		});
	}

	static void openExports() {
		try {
			java.nio.file.Files.createDirectories(ConfigStore.exportsDirectory());
			Blaze3D.openPath(ConfigStore.exportsDirectory());
		} catch (java.io.IOException ignored) {
			// The folder could not be made: there is nothing to show.
		}
	}
}
