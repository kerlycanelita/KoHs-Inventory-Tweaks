package dev.zymekoh.kohsinventorytweaks.screen;

import dev.zymekoh.herzium.gui.ModIconLoader;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig;
import dev.zymekoh.kohsinventorytweaks.render.InventoryTextureManager;
import dev.zymekoh.kohsinventorytweaks.ui.ZItems;
import dev.zymekoh.kohsinventorytweaks.ui.ZMotion;
import dev.zymekoh.kohsinventorytweaks.ui.ZTheme;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/**
 * What an ingredient does, acted out in a window of the crafting table while the pointer is on it or on its option. Two
 * lanes answer the same key: the upper one with Herzium, the lower one as Minecraft does it by itself. A tick lasts
 * twelve times what it does in the game, so the wait can be seen.
 */
final class IngredientPlay {
	private static final int X = 90;
	private static final int Y = 16;
	private static final int WIDTH = 80;
	private static final int HEIGHT = 60;
	static final int BOTTOM = Y + HEIGHT;
	private static final float CYCLE = 2.9F;
	private static final float PRESS = 0.55F;
	private static final float FRAME = 0.03F;
	private static final float TICK = 0.6F;
	/** From here to the end of the cycle everything goes back to how it began. */
	private static final float BACK = CYCLE - 0.3F;

	private static final Identifier HOTBAR = Identifier.withDefaultNamespace("hud/hotbar");
	private static final Identifier SELECTION = Identifier.withDefaultNamespace("hud/hotbar_selection");
	private static final Identifier OFFHAND = Identifier.withDefaultNamespace("hud/hotbar_offhand_left");
	private static final Identifier CHARGE_BACK = Identifier.withDefaultNamespace("hud/hotbar_attack_indicator_background");
	private static final Identifier CHARGE = Identifier.withDefaultNamespace("hud/hotbar_attack_indicator_progress");
	private static final Identifier KEY = Identifier.withDefaultNamespace("widget/button");
	private static final Identifier KEY_LIT = Identifier.withDefaultNamespace("widget/button_highlighted");
	private static final Identifier HURT = Identifier.withDefaultNamespace("textures/particle/damage.png");
	private static final Identifier CRITICAL = Identifier.withDefaultNamespace("textures/particle/critical_hit.png");

	private @Nullable Ingredient shown;
	private long since;
	private float open;

	/** Over the table's arrow and result, in the table's own pixels. */
	void draw(final GuiGraphicsExtractor graphics, final Font font, final @Nullable Ingredient lit, final InventoryTweaksConfig config, final float seconds) {
		long now = System.nanoTime();
		if (lit != null && lit != this.shown) {
			this.shown = lit;
			this.since = now;
			this.open = Math.min(this.open, 0.4F);
		}
		this.open = ZMotion.approach(this.open, lit == null ? 0.0F : 1.0F, 20.0F, seconds);
		if (this.shown == null || this.open < 0.03F) {
			this.shown = lit;
			return;
		}
		int half = Math.round(HEIGHT * 0.5F * this.open);
		int middle = Y + HEIGHT / 2;
		int top = middle - half;
		int bottom = middle + half;
		graphics.fill(X, top, X + WIDTH, bottom, 0xFF373737);
		graphics.fill(X + 1, top + 1, X + WIDTH, bottom, 0xFFFFFFFF);
		graphics.fill(X + 1, top + 1, X + WIDTH - 1, bottom - 1, 0xFF120820);
		if (half < 3) {
			return;
		}
		graphics.enableScissor(X + 1, top + 1, X + WIDTH - 1, bottom - 1);
		float t = (now - this.since) / 1.0e9F % CYCLE;
		graphics.fill(X + 15, middle, X + WIDTH - 1, middle + 1, 0xFF3A2160);
		Identifier icon = ModIconLoader.iconFor(ModIconLoader.HERZIUM, 10);
		if (icon != null) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, icon, X + 3, Y + 5, 0.0F, 0.0F, 10, 10, 10, 10);
		}
		scaled(graphics, Items.GRASS_BLOCK, X + 8.0F, Y + HEIGHT - 10.0F, 0.68F);
		this.drawKey(graphics, font, this.shown, t);
		this.lane(graphics, this.shown, true, t, X + 15, Y + 2, config);
		this.lane(graphics, this.shown, false, t, X + 15, Y + 32, config);
		graphics.disableScissor();
	}

	/** The key both lanes answer to, between them. */
	private void drawKey(final GuiGraphicsExtractor graphics, final Font font, final Ingredient each, final float t) {
		boolean down = t >= PRESS && t < PRESS + 0.3F;
		int x = X + 2;
		int y = Y + 24 + (down ? 1 : 0);
		if (each == Ingredient.STEADY || each == Ingredient.FIRST_HIT || each == Ingredient.INDICATOR) {
			mouse(graphics, x + 2, y, down);
			return;
		}
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, down ? KEY_LIT : KEY, x, y, 12, 12);
		var options = Minecraft.getInstance().options;
		KeyMapping key = switch (each) {
			case SWAP -> options.keySwapOffhand;
			case OPENING -> options.keyInventory;
			case LEAVE -> options.keyUp;
			case HAND -> options.keyHotbarSlots[1];
			case POINTER -> options.keyHotbarSlots[0];
			default -> options.keyHotbarSlots[2];
		};
		String name = key.getTranslatedKeyMessage().getString();
		if (font.width(name) <= 10) {
			graphics.text(font, name, x + (13 - font.width(name)) / 2, y + 2, down ? 0xFFFFFFA0 : 0xFFFFFFFF, true);
		}
	}

	/** One lane, 64 by 27. */
	private void lane(final GuiGraphicsExtractor graphics, final Ingredient each, final boolean with, final float t, final int x, final int y, final InventoryTweaksConfig config) {
		float after = t - PRESS - (with ? FRAME : TICK);
		boolean answered = after >= 0.0F && t < BACK;
		switch (each) {
			case PREVIEW -> {
				hotbar(graphics, x + 1, y + 2, 3);
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SELECTION, x + (answered ? 40 : 0), y + 1, 24, 23);
				ZItems.draw(graphics, Items.NETHERITE_SWORD, false, x + 4, y + 5);
				ZItems.draw(graphics, Items.GOLDEN_APPLE, false, x + 24, y + 5);
				ZItems.draw(graphics, Items.ENDER_PEARL, false, x + 44, y + 5);
			}
			case SWAP -> {
				// Without the preview both items wait for the server: longer than a tick.
				float moved = back(t, ZMotion.smoothstep((t - PRESS - (with ? FRAME : TICK * 1.7F)) / 0.14F));
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, OFFHAND, x + 1, y + 1, 29, 24);
				hotbar(graphics, x + 39, y + 2, 1);
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SELECTION, x + 38, y + 1, 24, 23);
				float arc = 5.0F * (float) Math.sin(moved * Math.PI);
				at(graphics, Items.SHIELD, x + 4 + 38 * moved, y + 5 - arc);
				at(graphics, Items.TOTEM_OF_UNDYING, x + 42 - 38 * moved, y + 5 + arc);
			}
			case HAND -> {
				float since = t - PRESS - FRAME;
				boolean chosen = since >= 0.0F && t < BACK;
				hotbar(graphics, x + 1, y + 2, 2);
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SELECTION, x + (chosen ? 20 : 0), y + 1, 24, 23);
				ZItems.draw(graphics, Items.GOLDEN_APPLE, false, x + 4, y + 5);
				ZItems.draw(graphics, Items.ENDER_PEARL, false, x + 24, y + 5);
				float dip = with || !chosen ? 0.0F : since < 0.4F ? since / 0.4F : Math.max(0.0F, 1.0F - (since - 0.4F) / 0.4F);
				boolean pearl = chosen && (with || since >= 0.4F);
				scaled(graphics, pearl ? Items.ENDER_PEARL : Items.GOLDEN_APPLE, x + 53.0F, y + 15.0F + 26.0F * ZMotion.smoothstep(dip), 1.35F);
			}
			case OPENING -> window(graphics, config, x + 32.0F, y + 13.0F, back(t, ZMotion.easeOutBack(after / 0.16F)));
			case POINTER -> {
				// The hand is faster than the frame: it is already on the last slot when the key goes down.
				float moved = back(t, ZMotion.clamp01((t - PRESS + 0.07F) / 0.05F));
				boolean pressed = t >= PRESS + FRAME && t < BACK;
				int wanted = with ? 2 : 0;
				int light = with ? moved >= 1.0F ? 2 : 0 : t >= PRESS + 0.16F && t < BACK ? 2 : 0;
				Item[] items = {Items.COBBLESTONE, Items.BREAD, Items.TOTEM_OF_UNDYING};
				for (int index = 0; index < 3; index++) {
					int left = x + 3 + index * 20;
					slot(graphics, left, y + 4, index == light);
					float gone = pressed && index == wanted ? ZMotion.clamp01((t - PRESS - FRAME) / 0.22F) : 0.0F;
					if (gone < 1.0F) {
						at(graphics, items[index], left + 1, y + 5 + 26.0F * gone * gone);
					}
				}
				pointer(graphics, Math.round(x + 12 + 40 * moved), y + 13);
			}
			case STEADY -> {
				// The server's older answer puts the item back for a moment.
				float moved = back(t, ZMotion.smoothstep((t - PRESS) / 0.1F));
				if (!with && t >= PRESS + 0.75F && t < PRESS + 1.05F) {
					moved = 0.0F;
				}
				slot(graphics, x + 5, y + 4, false);
				slot(graphics, x + 41, y + 4, true);
				at(graphics, Items.TOTEM_OF_UNDYING, x + 6 + 36 * moved, y + 5);
				pointer(graphics, x + 51, y + 14);
			}
			case FIRST_HIT -> {
				float swing = t - PRESS - 0.16F;
				boolean hits = with && swing >= 0.0F && t < BACK;
				float turned = hits ? (float) Math.sin(ZMotion.clamp01(swing / 0.3F) * Math.PI) : 0.0F;
				float shaken = hits && swing < 0.4F ? (float) Math.sin(swing * 60.0F) * 1.6F * (1.0F - swing / 0.4F) : 0.0F;
				at(graphics, Items.ZOMBIE_HEAD, x + 42 + shaken, y + 5);
				graphics.pose().pushMatrix();
				graphics.pose().translate(x + 8.0F + 12.0F * turned, y + 22.0F);
				graphics.pose().rotate(0.85F * turned);
				ZItems.draw(graphics, Items.MACE, false, 0, -16);
				graphics.pose().popMatrix();
				if (hits && swing < 0.9F) {
					int light = ZTheme.fade(0xFFFFFFFF, 1.0F - swing / 0.9F);
					for (int index = 0; index < 4; index++) {
						float away = 5.0F + 13.0F * ZMotion.easeOutCubic(swing / 0.9F);
						int px = Math.round(x + 47 + (float) Math.cos(index * 1.7F + 0.6F) * away);
						int py = Math.round(y + 10 + (float) Math.sin(index * 1.7F + 0.6F) * away * 0.7F);
						graphics.blit(RenderPipelines.GUI_TEXTURED, index % 2 == 0 ? HURT : CRITICAL, px, py, 0.0F, 0.0F, 8, 8, 8, 8, light);
					}
				}
				// The window that has just been closed, over both.
				window(graphics, config, x + 32.0F, y + 13.0F, t < BACK ? 1.0F - ZMotion.smoothstep((t - PRESS + 0.2F) / 0.14F) : 1.0F - back(t, 1.0F));
			}
			case INDICATOR -> {
				float charge = ZMotion.clamp01((t - PRESS) / 1.6F);
				if (!with) {
					charge = (float) Math.floor(charge * 6.0F) / 6.0F;
				}
				charge = t < PRESS ? 1.0F : charge;
				at(graphics, Items.NETHERITE_SWORD, x + 9, y + 5);
				int filled = Math.round(18.0F * charge);
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, CHARGE_BACK, x + 37, y + 4, 18, 18);
				if (filled > 0) {
					graphics.blitSprite(RenderPipelines.GUI_TEXTURED, CHARGE, 18, 18, 0, 18 - filled, x + 37, y + 4 + 18 - filled, 18, filled);
				}
			}
			case LEAVE -> {
				float gone = with ? back(t, ZMotion.smoothstep((t - PRESS - FRAME) / 0.12F)) : 0.0F;
				float walked = with ? back(t, ZMotion.clamp01((t - PRESS - 0.15F) / 1.4F)) : 0.0F;
				float step = walked > 0.0F && walked < 1.0F ? 3.0F * (float) Math.abs(Math.sin(t * 9.0F)) : 0.0F;
				at(graphics, Items.LEATHER_BOOTS, x + 6 + 38 * walked, y + 7 - step);
				window(graphics, config, x + 18.0F, y + 13.0F, 1.0F - gone);
			}
		}
	}

	/** {@code value} until the cycle ends, and back to nothing by then. */
	private static float back(final float t, final float value) {
		return t < BACK ? value : value * (1.0F - ZMotion.smoothstep((t - BACK) / (CYCLE - BACK)));
	}

	private static void hotbar(final GuiGraphicsExtractor graphics, final int x, final int y, final int slots) {
		int width = slots * 20 + 1;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR, 182, 22, 0, 0, x, y, width, 22);
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR, 182, 22, 181, 0, x + width, y, 1, 22);
	}

	private static void slot(final GuiGraphicsExtractor graphics, final int x, final int y, final boolean lit) {
		graphics.fill(x, y, x + 18, y + 18, 0xFF373737);
		graphics.fill(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF);
		graphics.fill(x + 1, y + 1, x + 17, y + 17, lit ? 0xFFC5C5C5 : 0xFF8B8B8B);
	}

	private static void at(final GuiGraphicsExtractor graphics, final Item item, final float x, final float y) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		ZItems.draw(graphics, item, false, 0, 0);
		graphics.pose().popMatrix();
	}

	/** An item by its middle, at another size. */
	private static void scaled(final GuiGraphicsExtractor graphics, final Item item, final float x, final float y, final float size) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(size, size);
		ZItems.draw(graphics, item, false, -8, -8);
		graphics.pose().popMatrix();
	}

	/** The player's own inventory, in small, by its middle; {@code open} goes from 0 to 1. */
	private static void window(final GuiGraphicsExtractor graphics, final InventoryTweaksConfig config, final float x, final float y, final float open) {
		if (open <= 0.02F) {
			return;
		}
		float size = 0.155F * open;
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(size, size);
		graphics.blit(RenderPipelines.GUI_TEXTURED, InventoryTextureManager.textureFor(config), -88, -83, 0.0F, 0.0F, 176, 166, 256, 256);
		graphics.pose().popMatrix();
	}

	private static void pointer(final GuiGraphicsExtractor graphics, final int x, final int y) {
		for (int row = 0; row < 9; row++) {
			int width = row < 6 ? row + 1 : row == 6 ? 4 : 2;
			int left = x + (row < 7 ? 0 : row - 5);
			graphics.fill(left - 1, y + row - 1, left + width + 1, y + row + 2, 0xFF05030A);
		}
		for (int row = 0; row < 9; row++) {
			int width = row < 6 ? row + 1 : row == 6 ? 4 : 2;
			int left = x + (row < 7 ? 0 : row - 5);
			graphics.fill(left, y + row, left + width, y + row + 1, 0xFFFFFFFF);
		}
	}

	private static void mouse(final GuiGraphicsExtractor graphics, final int x, final int y, final boolean down) {
		graphics.fill(x + 1, y, x + 8, y + 12, 0xFF05030A);
		graphics.fill(x, y + 1, x + 9, y + 11, 0xFF05030A);
		graphics.fill(x + 1, y + 1, x + 8, y + 11, ZTheme.SILVER);
		graphics.fill(x + 1, y + 1, x + 4, y + 5, down ? 0xFFFFFFA0 : 0xFFE4E1EC);
		graphics.fill(x + 5, y + 1, x + 8, y + 5, 0xFFE4E1EC);
	}
}
