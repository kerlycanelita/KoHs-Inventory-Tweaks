package dev.zymekoh.kohsinventorytweaks.screen;

import dev.zymekoh.herzium.gui.ModIconLoader;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig;
import dev.zymekoh.kohsinventorytweaks.render.InterfaceTheme;
import dev.zymekoh.kohsinventorytweaks.render.InventoryTextureManager;
import dev.zymekoh.kohsinventorytweaks.ui.ZItems;
import dev.zymekoh.kohsinventorytweaks.ui.ZMotion;
import dev.zymekoh.kohsinventorytweaks.ui.ZTheme;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Speed on the bench: a crafting table whose ingredients are what stops the hotbar and the inventory from waiting. An
 * ingredient taken off the grid is one turned off. What comes out is the wait itself, timed with the player's own keys:
 * press a hotbar key here and both bars say when it reached the screen and when Minecraft's tick would have.
 */
final class BenchRecipe {
	private static final int GRID_X = 30;
	private static final int GRID_Y = 17;
	private static final int STEP = 18;
	private static final int RESULT_X = 124;
	private static final int RESULT_Y = 35;
	/** The table's arrow: a shaft of 14 by 3 and a head of 8 columns, each shorter than the last. */
	private static final int ARROW_X = 90;
	private static final int ARROW_Y = 35;
	private static final int ARROW_SHAFT = 14;
	private static final int ARROW_LENGTH = 22;
	/** The two bars under the result: a tick, 50 ms, fills them. */
	private static final int BAR_X = 91;
	private static final int BAR_Y = 61;
	private static final int BAR_WIDTH = 78;
	private static final float TICK = 50.0F;
	/** The lower half of the crafting table is the player's own inventory. */
	private static final int PLAYER_Y = 80;
	private static final Identifier SLOT_BACK = Identifier.withDefaultNamespace("container/slot_highlight_back");
	private static final Identifier SLOT_FRONT = Identifier.withDefaultNamespace("container/slot_highlight_front");
	private static final float FLIGHT = 0.34F;
	private static final float STAGGER = 0.045F;

	private final BenchScreen screen;
	private final List<Ingredient> present = Ingredient.present();
	final KeyWait wait = new KeyWait();
	/** How much of each ingredient is on the table: 1 there, 0 taken off. */
	private final float[] there = new float[Ingredient.values().length];
	private long laidAt = System.nanoTime();
	private float left;
	private float top;
	private float scale = 1.0F;
	private @Nullable Ingredient over;
	/** The ingredient acted out now: the one under the pointer or the one of the option under it. */
	private @Nullable Ingredient acted;
	private final IngredientPlay play = new IngredientPlay();
	private int seenPresses;
	private long pressedAt;
	private float frameBar;
	private float tickBar;

	BenchRecipe(final BenchScreen screen) {
		this.screen = screen;
	}

	/** The ingredients come to the table again, one after the other. */
	void lay() {
		this.laidAt = System.nanoTime();
	}

	void draw(final GuiGraphicsExtractor graphics, final Font font, final float[] place, final InventoryTweaksConfig config, final boolean vanilla,
		final @Nullable Ingredient told, final int mouseX, final int mouseY, final float seconds) {
		this.left = place[0];
		this.top = place[1];
		this.scale = place[2];
		InventoryPreviewRenderer.drawSurfacePreview(graphics, font, (int) this.left, (int) this.top, this.scale, CustomizationPreview.CRAFTING_TABLE, config);
		this.over = this.at(mouseX, mouseY);
		Ingredient lit = this.over != null ? this.over : told;
		this.acted = lit;
		long now = System.nanoTime();
		float t = ZMotion.seconds();
		float age = (now - this.laidAt) / 1.0e9F;
		if (this.wait.presses != this.seenPresses) {
			this.seenPresses = this.wait.presses;
			this.pressedAt = now;
		}
		int label = InventoryTextureManager.customizesContainerSurfaces(config) ? InterfaceTheme.previewLabelColor(config) : 0xFF404040;

		graphics.pose().pushMatrix();
		graphics.pose().translate((int) this.left, (int) this.top);
		graphics.pose().scale(this.scale, this.scale);
		graphics.text(font, Component.translatable("herzium.bench.recipe"), 29, 6, label, false);
		this.drawPressed(graphics, now);
		if (ZItems.real()) {
			InventoryPreviewRenderer.drawItems(graphics, font, (int) this.left, (int) this.top, this.scale, mouseX, mouseY, true, config, PLAYER_Y);
		}
		for (Ingredient each : this.present) {
			this.drawIngredient(graphics, each, each == lit, !vanilla && each.works(config), t, age, seconds);
		}
		this.drawResult(graphics, font, now, t, !vanilla && Ingredient.PREVIEW.works(config), label, seconds);
		this.play.draw(graphics, font, lit, config, seconds);
		graphics.pose().popMatrix();
	}

	private void drawIngredient(final GuiGraphicsExtractor graphics, final Ingredient each, final boolean lit, final boolean on, final float t, final float age,
		final float seconds) {
		int index = each.ordinal();
		this.there[index] = ZMotion.approach(this.there[index], on ? 1.0F : 0.0F, 14.0F, seconds);
		float put = this.there[index];
		int x = GRID_X + index % 3 * STEP;
		int y = GRID_Y + index / 3 * STEP;
		if (lit) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_BACK, x - 4, y - 4, 24, 24);
		}
		// It comes flying from the rail, over the table, and lands in its slot.
		float flight = ZMotion.reduced() ? 1.0F : ZMotion.clamp01((age - index * STAGGER) / FLIGHT);
		float landed = ZMotion.easeOutCubic(flight);
		float arc = (float) Math.sin(flight * Math.PI) * 16.0F;
		float hop = lit ? 2.2F * (float) Math.abs(Math.sin(t * 6.5F)) : InventoryPreviewRenderer.wave(t, index % 3 + 1, index / 3);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + 8.0F - (1.0F - landed) * (x + 30.0F), y + 8.0F - arc - hop * put - 3.0F * (1.0F - put) * put);
		float size = 0.86F + 0.14F * put;
		graphics.pose().scale(size, size);
		graphics.pose().translate(-8.0F, -8.0F);
		each.drawItem(graphics, 0, 0);
		graphics.pose().popMatrix();
		// Taken off, what is left in the slot is its shadow.
		if (put < 0.98F && flight >= 1.0F) {
			graphics.nextStratum();
			graphics.fill(x, y, x + 16, y + 16, ZTheme.alpha(0x8B8B8B, Math.round(196 * (1.0F - put))));
		}
		if (lit) {
			graphics.nextStratum();
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_FRONT, x - 4, y - 4, 24, 24);
		}
	}

	/** The slot of the key just pressed, in the hotbar of the table. */
	private void drawPressed(final GuiGraphicsExtractor graphics, final long now) {
		float left = 1.0F - (now - this.pressedAt) / 7.0e8F;
		if (this.wait.key > 0 && left > 0.0F) {
			int x = 8 + (this.wait.key - 1) * STEP;
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_BACK, x - 4, 138, 24, 24, ZTheme.alpha(0xFFFFFF, Math.round(255 * Math.min(1.0F, left * 2.0F))));
		}
	}

	private void drawResult(final GuiGraphicsExtractor graphics, final Font font, final long now, final float t, final boolean preview, final int label, final float seconds) {
		float since = (now - this.pressedAt) / 1.0e9F;
		boolean pressed = this.wait.key > 0 && since < 1.2F;
		float run = pressed ? ZMotion.clamp01(since / 0.16F) : t * 0.55F % 1.0F;
		int filled = Math.round(ARROW_LENGTH * (pressed ? run : ZMotion.smoothstep(run)));
		arrow(graphics, filled);
		Identifier icon = ModIconLoader.iconFor(ModIconLoader.HERZIUM);
		if (icon != null) {
			float grown = 1.0F + (pressed ? 0.22F * Math.max(0.0F, 1.0F - since / 0.25F) : 0.03F * (float) Math.sin(t * 2.4F));
			graphics.pose().pushMatrix();
			graphics.pose().translate(RESULT_X + 8.0F, RESULT_Y + 8.0F);
			graphics.pose().scale(grown, grown);
			graphics.pose().translate(-8.0F, -8.0F);
			graphics.blit(RenderPipelines.GUI_TEXTURED, icon, 0, 0, 0.0F, 0.0F, 16, 16, 16, 16);
			graphics.pose().popMatrix();
		}
		float tick = this.wait.shownTick();
		// Without the preview the key shows when Minecraft's tick comes, like in Minecraft.
		float frame = preview ? this.wait.shownFrame() : tick;
		this.frameBar = ZMotion.approach(this.frameBar, frame < 0.0F ? 0.0F : Math.min(1.0F, frame / TICK), 16.0F, seconds);
		this.tickBar = ZMotion.approach(this.tickBar, tick < 0.0F ? 0.0F : Math.min(1.0F, tick / TICK), 16.0F, seconds);
		String words = frame < 0.0F ? "?" : number(frame) + " ms";
		graphics.text(font, words, RESULT_X + 8 - font.width(words) / 2, 19, label, false);
		bar(graphics, BAR_Y, this.frameBar, ZTheme.VIOLET_ELECTRIC);
		bar(graphics, BAR_Y + 8, this.tickBar, 0xFF5A5A5A);
	}

	/** Light runs along the arrow. Drawn over the table's own, so it fits whatever colour the table has. */
	private static void arrow(final GuiGraphicsExtractor graphics, final int filled) {
		for (int column = 0; column < filled; column++) {
			int cut = column < ARROW_SHAFT ? 6 : column - ARROW_SHAFT;
			graphics.fill(ARROW_X + column, ARROW_Y + cut, ARROW_X + column + 1, ARROW_Y + 15 - cut, 0xFFFFFFFF);
		}
	}

	/** A bar sunk into the panel as a slot is. */
	private static void bar(final GuiGraphicsExtractor graphics, final int y, final float share, final int color) {
		graphics.fill(BAR_X, y, BAR_X + BAR_WIDTH, y + 6, 0xFF373737);
		graphics.fill(BAR_X + 1, y + 1, BAR_X + BAR_WIDTH, y + 6, 0xFFFFFFFF);
		graphics.fill(BAR_X + 1, y + 1, BAR_X + BAR_WIDTH - 1, y + 5, 0xFF8B8B8B);
		int length = Math.round((BAR_WIDTH - 2) * share);
		if (length > 0) {
			graphics.fill(BAR_X + 1, y + 1, BAR_X + 1 + Math.max(1, length), y + 5, color);
		}
	}

	private static String number(final float millis) {
		return String.format(Locale.ROOT, "%.1f", millis);
	}

	private @Nullable Ingredient at(final double mouseX, final double mouseY) {
		double x = (mouseX - this.left) / this.scale - GRID_X + 1;
		double y = (mouseY - this.top) / this.scale - GRID_Y + 1;
		if (x < 0 || y < 0 || x >= STEP * 3 || y >= STEP * 3) {
			return null;
		}
		Ingredient found = Ingredient.values()[(int) (y / STEP) * 3 + (int) (x / STEP)];
		return this.present.contains(found) ? found : null;
	}

	/** A touch takes the ingredient off the table or puts it back. */
	boolean press(final double mouseX, final double mouseY) {
		Ingredient touched = this.at(mouseX, mouseY);
		if (touched == null) {
			return false;
		}
		this.screen.change(config -> touched.set.accept(config, !touched.get.test(config)), true);
		this.screen.point(touched.key);
		return true;
	}

	/** Where the window that acts an ingredient out ends, down the screen; 0 while there is none. */
	int actedBottom() {
		return this.acted == null ? 0 : (int) Math.ceil(this.top + IngredientPlay.BOTTOM * this.scale);
	}

	/** What the line under the table says. */
	Component caption(final InventoryTweaksConfig config, final boolean vanilla) {
		if (this.acted != null) {
			return Component.translatable(this.acted.key).append("\n").append(Component.translatable("herzium.bench.play"));
		}
		if (!this.wait.known()) {
			return Component.translatable("herzium.bench.wait.how");
		}
		float tick = this.wait.shownTick();
		float frame = !vanilla && Ingredient.PREVIEW.works(config) ? this.wait.shownFrame() : tick;
		String shown = frame < 0.0F ? "..." : number(frame);
		String waited = tick < 0.0F ? "..." : number(tick);
		return this.wait.key > 0 ? Component.translatable("herzium.bench.wait.key", this.wait.key, shown, waited)
			: Component.translatable("herzium.bench.wait.play", shown, waited);
	}
}
