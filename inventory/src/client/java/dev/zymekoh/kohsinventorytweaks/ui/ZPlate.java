package dev.zymekoh.kohsinventorytweaks.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * An inventory of KoHs' own: Minecraft's panel and its sunk slots, in amethyst. It is drawn from plain fills, so it looks
 * the same with any resource pack.
 */
public final class ZPlate {
	public static final int WELL = 0xFF120820;
	private static final int FACE = 0xF62A1746;
	private static final int LIGHT = 0xFF9468DC;
	private static final int DARK = 0xFF140A24;
	private static final int EDGE = 0xFF05030A;

	private ZPlate() {
	}

	/** The panel, with the cut corners and the bevel every container has. */
	public static void panel(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height, final float shown) {
		int right = x + width;
		int bottom = y + height;
		int edge = ZTheme.fade(EDGE, shown);
		int light = ZTheme.fade(LIGHT, shown);
		int dark = ZTheme.fade(DARK, shown);
		graphics.fill(x + 2, y, right - 3, y + 1, edge);
		graphics.fill(x + 3, bottom - 1, right - 2, bottom, edge);
		graphics.fill(x, y + 2, x + 1, bottom - 3, edge);
		graphics.fill(right - 1, y + 3, right, bottom - 2, edge);
		graphics.fill(x + 1, y + 1, x + 2, y + 2, edge);
		graphics.fill(right - 3, y + 1, right - 1, y + 3, edge);
		graphics.fill(x + 1, bottom - 3, x + 3, bottom - 1, edge);
		graphics.fill(right - 2, bottom - 2, right - 1, bottom - 1, edge);
		graphics.fill(x + 3, y + 3, right - 3, bottom - 3, ZTheme.fade(FACE, shown));
		graphics.fill(x + 2, y + 1, right - 3, y + 3, light);
		graphics.fill(x + 1, y + 2, x + 3, bottom - 3, light);
		graphics.fill(x + 3, bottom - 3, right - 2, bottom - 1, dark);
		graphics.fill(right - 3, y + 3, right - 1, bottom - 3, dark);
	}

	/** Something sunk into the panel: a slot, or a window in it. */
	public static void well(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height, final int floor, final float shown) {
		graphics.fill(x, y, x + width, y + height, ZTheme.fade(LIGHT, shown * 0.8F));
		graphics.fill(x, y, x + width - 1, y + height - 1, ZTheme.fade(DARK, shown));
		graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, ZTheme.fade(floor, shown));
	}
}
