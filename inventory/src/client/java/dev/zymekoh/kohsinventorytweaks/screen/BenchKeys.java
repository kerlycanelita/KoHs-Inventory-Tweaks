package dev.zymekoh.kohsinventorytweaks.screen;

import dev.zymekoh.herzium.input.HotbarOrder;
import dev.zymekoh.kohsinventorytweaks.ui.ZDraw;
import dev.zymekoh.kohsinventorytweaks.ui.ZMotion;
import dev.zymekoh.kohsinventorytweaks.ui.ZTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Which key wins, shown and not told: 1, 9 and 5 go down one after the other within the same tick, and the hotbar goes
 * to the slot the chosen order gives it. Three keys because no two orders agree on them.
 */
final class BenchKeys {
	private static final Identifier KEY = Identifier.withDefaultNamespace("widget/button");
	private static final Identifier KEY_LIT = Identifier.withDefaultNamespace("widget/button_highlighted");
	private static final int[] SLOTS = {0, 8, 4};
	/** Where the hotbar waits between one round and the next. */
	private static final int REST = 2;
	private static final float CYCLE = 3.4F;
	private static final float FIRST = 0.55F;
	private static final float APART = 0.10F;
	private static final float HELD = 0.32F;
	private static final float DECIDED = 0.86F;
	private static final float BACK = 2.9F;

	private float held = REST;

	static int winner(final HotbarOrder order) {
		return switch (order) {
			case HERZIUM -> SLOTS[2];
			case VANILLA -> SLOTS[1];
			case VANILLA_REVERSED -> SLOTS[0];
		};
	}

	private static float at() {
		return ZMotion.seconds() % CYCLE;
	}

	/** The slot the hotbar has now, on its way from one to the next. */
	float held(final HotbarOrder order, final float seconds) {
		float at = at();
		this.held = ZMotion.approach(this.held, at >= DECIDED && at < BACK ? winner(order) : REST, 24.0F, seconds);
		return this.held;
	}

	/** The three keys, centred on {@code x} with their tops at {@code y}. */
	static void draw(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final HotbarOrder order) {
		float at = at();
		for (int index = 0; index < SLOTS.length; index++) {
			float down = FIRST + index * APART;
			boolean pressed = at >= down && at < down + HELD;
			boolean won = at >= DECIDED && at < BACK && SLOTS[index] == winner(order);
			int left = x - 34 + index * 24;
			int top = y + (pressed ? 2 : 0);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, pressed || won ? KEY_LIT : KEY, left, top, 20, 20);
			graphics.centeredText(font, Integer.toString(SLOTS[index] + 1), left + 10, top + 6, won ? 0xFFFFFFA0 : 0xFFFFFFFF);
			if (won) {
				ZDraw.brackets(graphics, left - 2, top - 2, 24, 24, 6, ZTheme.LILAC_PALE);
			}
		}
	}

	/** The same in the tile of each order: the three keys, small, and the one that wins lit. */
	static void plan(final GuiGraphicsExtractor graphics, final HotbarOrder order, final int x, final int y, final int width, final int height, final boolean chosen) {
		Font font = Minecraft.getInstance().font;
		int size = Math.min(15, Math.min(height - 6, (width - 6) / 3));
		int left = x + (width - size * 3 - 4) / 2;
		int top = y + (height - size) / 2;
		for (int index = 0; index < SLOTS.length; index++) {
			boolean won = SLOTS[index] == winner(order);
			int from = left + index * (size + 2);
			ZDraw.chamfer(graphics, from, top - (won ? 2 : 0), size, size, 2, won ? ZTheme.LILAC_PALE : ZTheme.BORDER);
			ZDraw.chamfer(graphics, from + 1, top + 1 - (won ? 2 : 0), size - 2, size - 2, 1, won ? chosen ? ZTheme.VIOLET : ZTheme.VIOLET_DEEP : ZTheme.SURFACE_LIGHT);
			String number = Integer.toString(SLOTS[index] + 1);
			graphics.text(font, number, from + (size - font.width(number)) / 2 + 1, top + (size - 8) / 2 + 1 - (won ? 2 : 0), won ? ZTheme.TEXT : ZTheme.TEXT_MUTED, false);
		}
	}
}
