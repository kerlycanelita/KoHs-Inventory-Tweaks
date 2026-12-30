package dev.zymekoh.kohsinventorytweaks.screen;

import dev.zymekoh.herzium.input.HotbarOrder;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.CursorPoint;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.HotbarStyle;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.ItemHighlight;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.NextGenStyle;
import dev.zymekoh.kohsinventorytweaks.cursor.CursorTarget;
import dev.zymekoh.kohsinventorytweaks.inventory.ContainerScaleTarget;
import dev.zymekoh.kohsinventorytweaks.inventory.InventoryGuiScaler;
import dev.zymekoh.kohsinventorytweaks.inventory.NextGenInventory;
import dev.zymekoh.kohsinventorytweaks.render.InterfaceTheme;
import dev.zymekoh.kohsinventorytweaks.render.InventoryTextureManager;
import dev.zymekoh.kohsinventorytweaks.render.NextGenHotbar;
import dev.zymekoh.kohsinventorytweaks.ui.ZDraw;
import dev.zymekoh.kohsinventorytweaks.ui.ZItems;
import dev.zymekoh.kohsinventorytweaks.ui.ZMotion;
import dev.zymekoh.kohsinventorytweaks.ui.ZTheme;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/**
 * The inventory on the bench: your own, as it will be drawn in the game, and the thing you touch to change it. Each
 * place on it answers for one part of the options; the pointer's landing point, the size and the items that stand
 * out are set on it directly, by hand.
 */
final class BenchStage {
	private static final int WIDTH = InventoryPreviewRenderer.INVENTORY_WIDTH;
	private static final int HEIGHT = InventoryPreviewRenderer.INVENTORY_HEIGHT;
	private static final Item[] TAB_ICONS = {
		Items.BRICKS, Items.PEONY, Items.REDSTONE, Items.COMPASS, Items.GOLDEN_APPLE, Items.IRON_SWORD
	};
	private static final CustomizationPreview[] SURFACES = CustomizationPreview.values();

	/** A place on the player's inventory, in its own pixels, and what it opens. Smaller places come first. */
	private enum Spot {
		BOOK(104, 61, 124, 79, BenchPart.SPEED, "screen.kohs_inventory_tweaks.hide_recipe_book"),
		MODEL(26, 8, 75, 78, BenchPart.PLAYERS, "screen.kohs_inventory_tweaks.advanced.access.player_glow"),
		ARMOUR(7, 7, 25, 79, BenchPart.ITEMS, "screen.kohs_inventory_tweaks.bench.items.list"),
		CRAFTING(97, 17, 172, 54, BenchPart.SPEED, "herzium.feature.preview"),
		HOTBAR(7, 141, 169, 159, BenchPart.HOTBAR, "screen.kohs_inventory_tweaks.bench.hotbar.style"),
		SLOTS(7, 83, 169, 137, BenchPart.COLOURS, "screen.kohs_inventory_tweaks.slot_layer"),
		CORNER(164, 154, 184, 174, BenchPart.SIZE, "screen.kohs_inventory_tweaks.bench.size.scale"),
		FRAME(0, 0, 176, 166, BenchPart.COLOURS, "screen.kohs_inventory_tweaks.frame_layer"),
		OUTSIDE(0, 0, 0, 0, BenchPart.BACKDROP, "screen.kohs_inventory_tweaks.bench.backdrop.darkness");

		final int x0;
		final int y0;
		final int x1;
		final int y1;
		final BenchPart part;
		final String option;

		Spot(final int x0, final int y0, final int x1, final int y1, final BenchPart part, final String option) {
			this.x0 = x0;
			this.y0 = y0;
			this.x1 = x1;
			this.y1 = y1;
			this.part = part;
			this.option = option;
		}

		Component words() {
			return Component.translatable("screen.kohs_inventory_tweaks.bench.spot." + this.name().toLowerCase(Locale.ROOT));
		}
	}

	private enum Held {
		NOTHING,
		POINTER,
		CORNER
	}

	private final BenchScreen screen;
	final BenchRecipe recipe;
	private final BenchKeys keys = new BenchKeys();
	/** The inventory whose landing point or size is on the bench. */
	CursorTarget target = CursorTarget.INVENTORY;
	private int surface;
	boolean comparing;
	private BenchLayout.Box view = new BenchLayout.Box(0, 0, 0, 0);
	/** Where the last picture went: left, top and scale of its own pixels. */
	private float left;
	private float top;
	private float scale = 1.0F;
	private int pictureWidth = WIDTH;
	private int pictureHeight = HEIGHT;
	private boolean ownInventory;
	private @Nullable Spot spot;
	private float spotLight;
	private Held held = Held.NOTHING;
	private float monitorScale = 1.0F;

	BenchStage(final BenchScreen screen) {
		this.screen = screen;
		this.recipe = new BenchRecipe(screen);
	}

	CustomizationPreview surface() {
		return SURFACES[this.surface];
	}

	void turnSurface(final int direction) {
		this.surface = Math.floorMod(this.surface + direction, SURFACES.length);
	}

	// ---- drawing ---------------------------------------------------------------

	void draw(final GuiGraphicsExtractor graphics, final Font font, final BenchLayout layout, final BenchPart part, final int mouseX, final int mouseY, final float seconds) {
		this.view = layout.view();
		this.ownInventory = false;
		if (this.view.empty()) {
			return;
		}
		InventoryTweaksConfig config = this.comparing ? BenchRow.FRESH : this.screen.config();
		graphics.enableScissor(this.view.x(), this.view.y(), this.view.right(), this.view.bottom());
		switch (part) {
			case SPEED -> this.drawSpeed(graphics, font, layout, mouseX, mouseY, seconds);
			case POINTER -> this.drawPointer(graphics, font, layout, config);
			case SIZE -> this.drawSize(graphics, font, config, mouseX, mouseY);
			case COLOURS -> this.drawSurface(graphics, font, layout, config, mouseX, mouseY);
			case SHAPE -> this.drawShape(graphics, font, config, mouseX, mouseY);
			case HOTBAR -> this.drawHotbar(graphics, font, config, seconds);
			case PLAYERS -> this.drawPlayers(graphics, font, layout, config, mouseX, mouseY);
			case AROUND -> this.drawAround(graphics, font, layout, config);
			default -> this.drawInventory(graphics, font, layout, config, mouseX, mouseY);
		}
		graphics.disableScissor();
		this.drawSpot(graphics, part, mouseX, mouseY, seconds);
	}

	/** The part of the bench the world itself shows through, or null: behind the hotbar, the players and the real size. */
	BenchLayout.@Nullable Box window(final BenchLayout layout, final BenchPart part) {
		BenchLayout.Box view = layout.view();
		if (view.empty()) {
			return null;
		}
		return switch (part) {
			case BACKDROP, HOTBAR, PLAYERS -> view;
			case SIZE -> this.monitor(view);
			default -> null;
		};
	}

	/** The game's window, in small, in the middle of the view. */
	private BenchLayout.Box monitor(final BenchLayout.Box view) {
		int screenWidth = Math.max(1, this.screen.width);
		int screenHeight = Math.max(1, this.screen.height);
		float scale = Math.min((view.width() - 2) / (float) screenWidth, (view.height() - 2) / (float) screenHeight);
		int width = Math.max(1, Math.round(screenWidth * scale));
		int height = Math.max(1, Math.round(screenHeight * scale));
		return new BenchLayout.Box(view.x() + (view.width() - width) / 2, view.y() + (view.height() - height) / 2, width, height);
	}

	/** How many times its size a picture may be drawn: twice, and more in a window with room to spare. */
	private float largest(final int height) {
		return Math.max(2.0F, Math.min(5.0F, (float) Math.floor(this.view.height() * 0.72F / height)));
	}

	private void place(final float[] place, final int width, final int height) {
		this.left = place[0];
		this.top = place[1];
		this.scale = place[2];
		this.pictureWidth = width;
		this.pictureHeight = height;
	}

	private void drawInventory(final GuiGraphicsExtractor graphics, final Font font, final BenchLayout layout, final InventoryTweaksConfig config, final int mouseX, final int mouseY) {
		this.place(layout.fitted(WIDTH, HEIGHT, this.largest(HEIGHT)), WIDTH, HEIGHT);
		this.ownInventory = true;
		InventoryPreviewRenderer.drawPlayerInventory(graphics, font, (int) this.left, (int) this.top, this.scale, mouseX, mouseY, true, config);
		if (!config.hideRecipeBook) {
			graphics.pose().pushMatrix();
			graphics.pose().translate((int) this.left, (int) this.top);
			graphics.pose().scale(this.scale, this.scale);
			sprite(graphics, this.spot == Spot.BOOK ? "recipe_book/button_highlighted" : "recipe_book/button", Spot.BOOK.x0, Spot.BOOK.y0, 20, 18);
			graphics.pose().popMatrix();
		}
	}

	/** The colours stay the player's while the eye is held: what goes is the speed. */
	private void drawSpeed(final GuiGraphicsExtractor graphics, final Font font, final BenchLayout layout, final int mouseX, final int mouseY, final float seconds) {
		float[] place = layout.fitted(WIDTH, HEIGHT, this.largest(HEIGHT));
		this.place(place, WIDTH, HEIGHT);
		BenchRow row = this.screen.lookedAt();
		this.recipe.draw(graphics, font, place, this.screen.config(), this.comparing, row != null && row.scene() instanceof Ingredient told ? told : null, mouseX, mouseY, seconds);
	}

	private void drawPointer(final GuiGraphicsExtractor graphics, final Font font, final BenchLayout layout, final InventoryTweaksConfig config) {
		int width = this.target.previewWidth();
		int height = this.target.previewHeight();
		this.place(layout.fitted(width, height, this.largest(height)), width, height);
		if (this.target == CursorTarget.INVENTORY) {
			InventoryPreviewRenderer.drawPlayerInventory(graphics, font, (int) this.left, (int) this.top, this.scale, -1000, -1000, false, config);
		} else {
			InventoryPreviewRenderer.drawContainerPreview(graphics, font, (int) this.left, (int) this.top, this.scale, this.target, config);
		}
		CursorPoint point = config.isCursorEnabled(this.target) ? config.getPosition(this.target) : null;
		double x = point == null ? 0.5 : point.x();
		double y = point == null ? 0.5 : point.y();
		int markerX = (int) (this.left + Math.round(x * (width * this.scale - 1.0F)));
		int markerY = (int) (this.top + Math.round(y * (height * this.scale - 1.0F)));
		int color = point == null ? ZTheme.SILVER : ZTheme.CYAN;
		// Two hairlines through the whole picture while it is held: rows and columns of slots line up with them.
		int reach = this.held == Held.POINTER ? 4000 : 9 + Math.round(3.0F * ZMotion.pulse(1.6F));
		graphics.fill(Math.max(this.view.x(), markerX - reach), markerY, Math.min(this.view.right(), markerX + reach + 1), markerY + 1, ZTheme.alpha(color, 170));
		graphics.fill(markerX, Math.max(this.view.y(), markerY - reach), markerX + 1, Math.min(this.view.bottom(), markerY + reach + 1), ZTheme.alpha(color, 170));
		graphics.outline(markerX - 4, markerY - 4, 9, 9, 0xFF05030A);
		graphics.outline(markerX - 3, markerY - 3, 7, 7, color);
		graphics.fill(markerX - 1, markerY - 1, markerX + 2, markerY + 2, ZTheme.TEXT);
	}

	/** The game's window in small, the world in it, and the inventory as large as it will be in the real one. */
	private void drawSize(final GuiGraphicsExtractor graphics, final Font font, final InventoryTweaksConfig config, final int mouseX, final int mouseY) {
		BenchLayout.Box monitor = this.monitor(this.view);
		int x = monitor.x();
		int y = monitor.y();
		int width = monitor.width();
		int height = monitor.height();
		this.monitorScale = width / (float) Math.max(1, this.screen.width);
		graphics.enableScissor(x, y, x + width, y + height);
		double real = this.realScale(config);
		int imageWidth = this.target.previewWidth();
		int imageHeight = this.target.previewHeight();
		float drawn = (float) (real * this.monitorScale);
		this.place(new float[] {
			Math.round(x + (width - imageWidth * drawn) / 2.0F), Math.round(y + (height - imageHeight * drawn) / 2.0F), drawn
		}, imageWidth, imageHeight);
		if (this.target == CursorTarget.INVENTORY) {
			InventoryPreviewRenderer.drawPlayerInventory(graphics, font, (int) this.left, (int) this.top, drawn, mouseX, mouseY, true, config);
		} else {
			InventoryPreviewRenderer.drawContainerPreview(graphics, font, (int) this.left, (int) this.top, drawn, this.target, config);
		}
		graphics.disableScissor();
		int gripX = (int) (this.left + imageWidth * drawn);
		int gripY = (int) (this.top + imageHeight * drawn);
		boolean lit = this.held == Held.CORNER || this.onCorner(mouseX, mouseY);
		int color = lit ? ZTheme.TEXT : ZTheme.LILAC;
		for (int step = 0; step < 3; step++) {
			graphics.fill(gripX - 1 - step * 3, gripY - 1, gripX + 1 - step * 3, gripY + 1, color);
			graphics.fill(gripX - 1, gripY - 1 - step * 3, gripX + 1, gripY + 1 - step * 3, color);
		}
		ZDraw.brackets(graphics, (int) this.left - 2, (int) this.top - 2, Math.round(imageWidth * drawn) + 4, Math.round(imageHeight * drawn) + 4, 8, ZTheme.alpha(color, lit ? 255 : 150));
	}

	private double realScale(final InventoryTweaksConfig config) {
		if (this.target == CursorTarget.INVENTORY) {
			return InventoryGuiScaler.appliedScale(this.screen.width, this.screen.height, config);
		}
		return InventoryGuiScaler.configuredContainerScale(this.screen.width, this.screen.height, config, this.scaleTarget());
	}

	ContainerScaleTarget scaleTarget() {
		return switch (this.target) {
			case CHEST_DOUBLE -> ContainerScaleTarget.CHEST_DOUBLE;
			case SHULKER -> ContainerScaleTarget.SHULKER;
			case ENDER_CHEST -> ContainerScaleTarget.ENDER_CHEST;
			case BARREL -> ContainerScaleTarget.BARREL;
			default -> ContainerScaleTarget.CHEST_SINGLE;
		};
	}

	private void drawSurface(final GuiGraphicsExtractor graphics, final Font font, final BenchLayout layout, final InventoryTweaksConfig config, final int mouseX, final int mouseY) {
		CustomizationPreview shown = this.surface();
		if (shown == CustomizationPreview.INVENTORY) {
			this.drawInventory(graphics, font, layout, config, mouseX, mouseY);
			return;
		}
		this.place(layout.fitted(shown.previewWidth(), shown.previewHeight(), this.largest(shown.previewHeight())), shown.previewWidth(), shown.previewHeight());
		switch (shown.kind()) {
			case GENERIC -> InventoryPreviewRenderer.drawContainerPreview(graphics, font, (int) this.left, (int) this.top, this.scale, shown, config);
			case BUNDLE -> InventoryPreviewRenderer.drawBundlePreview(graphics, font, (int) this.left, (int) this.top, this.scale, config);
			default -> InventoryPreviewRenderer.drawSurfacePreview(graphics, font, (int) this.left, (int) this.top, this.scale, shown, config);
		}
	}

	private void drawShape(final GuiGraphicsExtractor graphics, final Font font, final InventoryTweaksConfig config, final int mouseX, final int mouseY) {
		NextGenStyle style = config.nextGenStyle;
		if (style != NextGenStyle.OFF) {
			NextGenInventory.drawPreview(graphics, font, style, this.view.x(), this.view.y(), this.view.width(), this.view.height(), mouseX, mouseY, config);
			return;
		}
		this.drawInventory(graphics, font, this.screen.layout(), config, mouseX, mouseY);
		this.ownInventory = false;
	}

	/** The hotbar over the world, as on the HUD, as large as fits in whole pixels up to twice its size. */
	private void drawHotbar(final GuiGraphicsExtractor graphics, final Font font, final InventoryTweaksConfig config, final float seconds) {
		int x = this.view.x();
		int y = this.view.y();
		int width = this.view.width();
		int height = this.view.height();
		float most = config.hotbarStyle == HotbarStyle.VERTICAL ? height / 215.0F : width / 236.0F;
		double pixels = Minecraft.getInstance().getWindow().getGuiScale();
		float fit = most < 1.0F ? most : (float) (Math.floor(Math.min(Math.max(2.0F, most * 0.5F), most) * pixels) / pixels);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(fit, fit);
		HotbarOrder order = this.comparing ? HotbarOrder.VANILLA : config.herzium.order();
		int wide = Math.round(width / fit);
		int tall = Math.round((height - 6) / fit);
		NextGenHotbar.drawPreview(graphics, font, 0, 0, wide, tall, config, this.keys.held(order, seconds));
		// The keys stand over the hotbar, with room for a hotbar that rises in its middle.
		BenchKeys.draw(graphics, font, wide / 2, config.hotbarStyle == HotbarStyle.VERTICAL ? tall / 2 - 10 : Math.max(4, tall - 74), order);
		graphics.pose().popMatrix();
	}

	private void drawPlayers(final GuiGraphicsExtractor graphics, final Font font, final BenchLayout layout, final InventoryTweaksConfig config, final int mouseX, final int mouseY) {
		int x = this.view.x();
		int y = this.view.y();
		int width = this.view.width();
		int height = this.view.height();
		int world = Math.max(60, width * 42 / 100);
		if (Minecraft.getInstance().player != null) {
			// As tall as the room and no wider than its own side: the arms never go under the inventory.
			int size = Mth.clamp(Math.min(height * 10 / 25, world * 62 / 100), 18, 240);
			AnimatedPlayerPreview.draw(graphics, Minecraft.getInstance().player, x + 2, y + 4, x + world, y + height - 4, size, config);
		}
		int room = width - world - 6;
		float fit = Math.max(0.1F, Math.min(this.largest(HEIGHT) * 0.75F, Math.min(room / (float) WIDTH, (height - 8) / (float) HEIGHT)));
		this.place(new float[] {
			Math.round(x + world + (room - WIDTH * fit) / 2.0F), Math.round(y + (height - HEIGHT * fit) / 2.0F), fit
		}, WIDTH, HEIGHT);
		InventoryPreviewRenderer.drawPlayerInventory(graphics, font, (int) this.left, (int) this.top, fit, mouseX, mouseY, true, config);
	}

	/** The creative inventory with its tabs, a tooltip and a menu button, as the game will draw them. */
	private void drawAround(final GuiGraphicsExtractor graphics, final Font font, final BenchLayout layout, final InventoryTweaksConfig config) {
		int width = 195;
		int height = 216;
		this.place(layout.fitted(width, height, this.largest(height) * 0.8F), width, height);
		graphics.pose().pushMatrix();
		graphics.pose().translate(this.left, this.top);
		graphics.pose().scale(this.scale, this.scale);
		int panel = 28;
		String tabs = "container/creative_inventory/tab_";
		for (int column = 1; column < TAB_ICONS.length; column++) {
			sprite(graphics, tabs + "top_unselected_" + (column + 1), column * 27, 0, 26, 32);
			sprite(graphics, tabs + "bottom_unselected_" + (column + 1), column * 27, panel + 132, 26, 32);
		}
		sprite(graphics, tabs + "bottom_unselected_1", 0, panel + 132, 26, 32);
		InventoryPreviewRenderer.drawSurfacePreview(graphics, font, 0, panel, 1.0F, CustomizationPreview.CREATIVE, config);
		sprite(graphics, tabs + "top_selected_1", 0, 0, 26, 32);
		sprite(graphics, "container/creative_inventory/scroller", 175, panel + 18, 12, 15);
		for (int column = 0; column < TAB_ICONS.length; column++) {
			ZItems.draw(graphics, TAB_ICONS[column], false, column * 27 + 5, 9);
		}
		graphics.text(font, Component.translatable("itemGroup.buildingBlocks"), 8, panel + 6,
			InventoryTextureManager.customizesContainerSurfaces(config) ? InterfaceTheme.previewLabelColor(config) : 0xFF404040, false);
		int row = panel + 136 + 34;
		Component sample = Component.translatable("item.minecraft.totem_of_undying");
		int words = font.width(sample);
		if (InterfaceTheme.tooltipThemed(config)) {
			InterfaceTheme.drawTooltipBox(graphics, 8, row, words, 9, config);
		} else {
			TooltipRenderUtil.extractTooltipBackground(graphics, 8, row, words, 9, null);
		}
		graphics.text(font, sample, 8, row, 0xFFFFFFFF, true);
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("widget/button"), 122, row - 5, 70, 20, this.comparing ? -1 : InterfaceTheme.buttonColor(-1));
		graphics.centeredText(font, Component.translatable("gui.done"), 157, row + 1, 0xFFFFFFFF);
		graphics.pose().popMatrix();
	}

	private static void sprite(final GuiGraphicsExtractor graphics, final String name, final int x, final int y, final int width, final int height) {
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace(name), x, y, width, height);
	}

	/** The place an option is about, when the inventory has one for it. */
	private static @Nullable Spot placeOf(final @Nullable BenchRow row) {
		if (row != null) {
			for (Spot spot : Spot.values()) {
				if (spot.option.equals(row.key)) {
					return spot;
				}
			}
		}
		return null;
	}

	/**
	 * The place under the pointer lights up: its outline, and its name in the line under the inventory. It works both
	 * ways: with the pointer on an option, the place that option is about lights up.
	 */
	private void drawSpot(final GuiGraphicsExtractor graphics, final BenchPart part, final int mouseX, final int mouseY, final float seconds) {
		Spot over = this.spotAt(part, mouseX, mouseY);
		if (over == null && this.ownInventory && this.held == Held.NOTHING) {
			over = placeOf(this.screen.lookedAt());
		}
		if (over != null && over != this.spot) {
			this.spot = over;
			this.spotLight = 0.0F;
		}
		this.spotLight = ZMotion.approach(this.spotLight, over == null ? 0.0F : 1.0F, 18.0F, seconds);
		if (this.spot == null || this.spotLight < 0.02F) {
			if (over == null) {
				this.spot = null;
			}
			return;
		}
		int alpha = Math.round(235 * this.spotLight);
		if (this.spot == Spot.OUTSIDE) {
			ZDraw.brackets(graphics, this.view.x() + 1, this.view.y() + 1, this.view.width() - 2, this.view.height() - 2, 12, ZTheme.alpha(ZTheme.CYAN, alpha));
			return;
		}
		if (!this.ownInventory) {
			return;
		}
		int grow = Math.round(3.0F * (1.0F - this.spotLight));
		int x = Math.round(this.left + this.spot.x0 * this.scale) - 1 - grow;
		int y = Math.round(this.top + this.spot.y0 * this.scale) - 1 - grow;
		int width = Math.round((this.spot.x1 - this.spot.x0) * this.scale) + 2 + grow * 2;
		int height = Math.round((this.spot.y1 - this.spot.y0) * this.scale) + 2 + grow * 2;
		graphics.fill(x, y, x + width, y + height, ZTheme.alpha(ZTheme.CYAN, Math.round(26 * this.spotLight)));
		ZDraw.brackets(graphics, x, y, width, height, 10, ZTheme.alpha(ZTheme.CYAN, alpha));
	}

	/** What the line under the inventory says: the place under the pointer, or how to begin. */
	Component caption(final BenchPart part, final int mouseX, final int mouseY) {
		if (this.comparing) {
			if (part == BenchPart.SPEED && this.recipe.wait.known()) {
				return this.recipe.caption(this.screen.config(), true);
			}
			return Component.translatable("screen.kohs_inventory_tweaks.bench.caption.vanilla");
		}
		if (part == BenchPart.SPEED) {
			return this.recipe.caption(this.screen.config(), false);
		}
		Spot over = this.spotAt(part, mouseX, mouseY);
		if (over != null) {
			return over.words();
		}
		return switch (part) {
			case POINTER -> {
				CursorPoint point = this.screen.config().isCursorEnabled(this.target) ? this.screen.config().getPosition(this.target) : null;
				yield point == null ? Component.translatable("screen.kohs_inventory_tweaks.bench.caption.pointer")
					: Component.translatable("screen.kohs_inventory_tweaks.bench.caption.pointer_at", Math.round(point.x() * 100.0), Math.round(point.y() * 100.0));
			}
			case SIZE -> {
				InventoryTweaksConfig config = this.screen.config();
				long drawn = Math.round(this.realScale(config) * InventoryGuiScaler.currentGuiScale() / InventoryGuiScaler.PHYSICAL_REFERENCE_GUI_SCALE * 100.0);
				boolean rounded = config.pixelPerfectScale && config.inventoryGuiScalerEnabled && Math.abs(drawn - Math.round(BenchCatalogue.scaleOf(config, this.target) * 100.0)) > 1;
				yield Component.translatable("screen.kohs_inventory_tweaks.bench.caption." + (rounded ? "size_rounded" : "size"), drawn);
			}
			case ITEMS -> Component.translatable("screen.kohs_inventory_tweaks.bench.caption.items");
			case COLOURS -> Component.translatable("screen.kohs_inventory_tweaks.bench.caption.colours");
			case HOTBAR -> Component.translatable("herzium.bench.hotbar.caption." + this.screen.config().herzium.order().name().toLowerCase(Locale.ROOT));
			case SHAPE, PLAYERS, AROUND -> Component.empty();
			default -> Component.translatable("screen.kohs_inventory_tweaks.bench.caption.touch");
		};
	}

	// ---- touching ----------------------------------------------------------------

	private @Nullable Spot spotAt(final BenchPart part, final double mouseX, final double mouseY) {
		if (this.held != Held.NOTHING || !this.view.contains(mouseX, mouseY) || part == BenchPart.ITEMS || !this.ownInventory) {
			return null;
		}
		double x = (mouseX - this.left) / this.scale;
		double y = (mouseY - this.top) / this.scale;
		for (Spot spot : Spot.values()) {
			if (spot != Spot.OUTSIDE && x >= spot.x0 && x < spot.x1 && y >= spot.y0 && y < spot.y1) {
				return spot;
			}
		}
		return Spot.OUTSIDE;
	}

	private boolean onCorner(final double mouseX, final double mouseY) {
		double x = this.left + this.pictureWidth * this.scale;
		double y = this.top + this.pictureHeight * this.scale;
		return Math.abs(mouseX - x) <= 9 && Math.abs(mouseY - y) <= 9;
	}

	boolean press(final BenchPart part, final double mouseX, final double mouseY) {
		if (!this.view.contains(mouseX, mouseY)) {
			return false;
		}
		if (part == BenchPart.SPEED) {
			return this.recipe.press(mouseX, mouseY);
		}
		if (part == BenchPart.POINTER) {
			if (!part.available()) {
				return false;
			}
			this.held = Held.POINTER;
			this.movePointer(mouseX, mouseY, false);
			return true;
		}
		if (part == BenchPart.SIZE) {
			if (part.available()) {
				this.held = Held.CORNER;
				this.pullCorner(mouseX, mouseY, false);
			}
			return true;
		}
		if (part == BenchPart.ITEMS) {
			return this.pressItem(mouseX, mouseY);
		}
		Spot over = this.spotAt(part, mouseX, mouseY);
		if (over != null) {
			this.screen.open(over.part, over.option);
			return true;
		}
		return false;
	}

	void drag(final double mouseX, final double mouseY) {
		if (this.held == Held.POINTER) {
			this.movePointer(mouseX, mouseY, false);
		} else if (this.held == Held.CORNER) {
			this.pullCorner(mouseX, mouseY, false);
		}
	}

	void release(final double mouseX, final double mouseY) {
		if (this.held == Held.POINTER) {
			this.movePointer(mouseX, mouseY, true);
		} else if (this.held == Held.CORNER) {
			this.pullCorner(mouseX, mouseY, true);
		}
		this.held = Held.NOTHING;
	}

	private void movePointer(final double mouseX, final double mouseY, final boolean done) {
		double x = Mth.clamp((mouseX - this.left) / Math.max(1.0, this.pictureWidth * this.scale - 1.0), 0.0, 1.0);
		double y = Mth.clamp((mouseY - this.top) / Math.max(1.0, this.pictureHeight * this.scale - 1.0), 0.0, 1.0);
		CursorTarget target = this.target;
		this.screen.change(config -> {
			config.setCursorEnabled(target, true);
			config.setPosition(target, new CursorPoint(x, y));
		}, done);
	}

	/** The corner follows the hand: the inventory grows from its centre, as it does on the screen. */
	private void pullCorner(final double mouseX, final double mouseY, final boolean done) {
		double centreX = this.left + this.pictureWidth * this.scale / 2.0;
		double centreY = this.top + this.pictureHeight * this.scale / 2.0;
		double wanted = Math.max((mouseX - centreX) * 2.0 / this.pictureWidth, (mouseY - centreY) * 2.0 / this.pictureHeight) / this.monitorScale;
		double physical = InventoryGuiScaler.clampConfiguredScale(wanted * InventoryGuiScaler.currentGuiScale() / InventoryGuiScaler.PHYSICAL_REFERENCE_GUI_SCALE);
		double value = Math.round(physical * 100.0) / 100.0;
		CursorTarget target = this.target;
		this.screen.change(config -> BenchCatalogue.setScale(config, target, value), done);
	}

	private boolean pressItem(final double mouseX, final double mouseY) {
		if (Minecraft.getInstance().player == null) {
			return false;
		}
		double x = (mouseX - this.left) / this.scale;
		double y = (mouseY - this.top) / this.scale;
		for (Slot slot : Minecraft.getInstance().player.inventoryMenu.slots) {
			if (slot.isActive() && !slot.getItem().isEmpty() && x >= slot.x && x < slot.x + 16 && y >= slot.y && y < slot.y + 16) {
				String id = BuiltInRegistries.ITEM.getKey(slot.getItem().getItem()).toString();
				ItemHighlight known = this.screen.config().findItemHighlight(id);
				if (known == null) {
					this.screen.change(config -> config.getOrCreateItemHighlight(id), true);
				}
				this.screen.pickItem(id);
				return true;
			}
		}
		return false;
	}
}
