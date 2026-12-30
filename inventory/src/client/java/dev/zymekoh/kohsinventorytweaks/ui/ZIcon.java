package dev.zymekoh.kohsinventorytweaks.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A small living picture: at rest with no energy, awake with all of it. */
@FunctionalInterface
public interface ZIcon {
	/** Draws it into a {@code size} square at {@code x, y}. */
	void draw(GuiGraphicsExtractor graphics, int x, int y, int size, float energy);
}
