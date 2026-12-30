package dev.zymekoh.kohsinventorytweaks.screen;

import dev.zymekoh.herzium.compat.BundledModule;
import dev.zymekoh.herzium.config.HerziumConfig.Feature;
import dev.zymekoh.herzium.input.HotbarOrder;
import dev.zymekoh.herzium.input.HotbarOrderController;
import dev.zymekoh.herzium.input.ResponseMeter;
import dev.zymekoh.herzium.input.ShapeMonitor;
import dev.zymekoh.kohsinventorytweaks.compat.CompatibilityIssueManager;
import dev.zymekoh.kohsinventorytweaks.compat.VanillaFixes;
import dev.zymekoh.kohsinventorytweaks.config.ConfigStore;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.HotbarStyle;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.ItemHighlight;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.NextGenStyle;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.PartStyle;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.TabStyle;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.TextureSource;
import dev.zymekoh.kohsinventorytweaks.cursor.CursorTarget;
import dev.zymekoh.kohsinventorytweaks.input.ConfigMenuKeyBinding;
import dev.zymekoh.kohsinventorytweaks.inventory.NextGenInventory;
import dev.zymekoh.kohsinventorytweaks.inventory.SuperFastInventoryController;
import dev.zymekoh.kohsinventorytweaks.ui.ZMascot;
import dev.zymekoh.kohsinventorytweaks.ui.ZScene;
import dev.zymekoh.kohsinventorytweaks.ui.ZTheme;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ObjDoubleConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

/** Every option of the mod, once, under the part of the inventory it belongs to. */
final class BenchCatalogue {
	private static final String KEY = "screen.kohs_inventory_tweaks.";
	private static final String BENCH = KEY + "bench.";
	private static final String GLOW = KEY + "advanced.access.";
	private static final String AROUND = KEY + "advanced.interface.";

	private BenchCatalogue() {
	}

	static List<BenchRow> rows(final BenchPart part, final BenchScreen bench) {
		List<BenchRow> rows = new ArrayList<>();
		if (!part.available()) {
			rows.add(new BenchRow.Note(bench, 0, true, () -> Component.translatable(BENCH + "unavailable")));
			rows.add(new BenchRow.Action(bench, KEY + "issues_tracker", 0, () -> Component.translatable(KEY + "advanced.open"),
				() -> bench.show(new IssuesTrackerScreen(bench))));
		}
		switch (part) {
			case SPEED -> speed(rows, bench);
			case CRYSTALS -> module(rows, bench, part.module);
			case POINTER -> pointer(rows, bench);
			case SIZE -> size(rows, bench);
			case COLOURS -> colours(rows, bench);
			case BACKDROP -> backdrop(rows, bench);
			case SHAPE -> shape(rows, bench);
			case HOTBAR -> hotbar(rows, bench);
			case ITEMS -> items(rows, bench);
			case PLAYERS -> players(rows, bench);
			case AROUND -> around(rows, bench);
			case MORE -> more(rows, bench);
			case KOHS -> {
			}
		}
		if (!part.available()) {
			for (BenchRow row : rows) {
				if (!(row instanceof BenchRow.Action) && !row.onItsOwn) {
					row.usableWhen(() -> false);
				}
			}
		}
		return rows;
	}

	/** Everything that stops the hotbar and the inventory from waiting, and the wait as it was measured. */
	private static void speed(final List<BenchRow> rows, final BenchScreen bench) {
		rows.add(new BenchRow.Title(bench, "herzium.bench.speed.hotbar"));
		rows.add(ingredient(bench, Ingredient.PREVIEW, 0));
		rows.add(herzium(bench, Feature.PREVIEW_RECOVERY, 1).when(c -> c.herzium.on(Feature.PREVIEW)));
		rows.add(ingredient(bench, Ingredient.SWAP, 0));
		rows.add(ingredient(bench, Ingredient.HAND, 0));
		rows.add(herzium(bench, Feature.COMBAT_PREVIEW, 1).when(c -> c.herzium.on(Feature.NO_EQUIP_DIP)));
		rows.add(ingredient(bench, Ingredient.FIRST_HIT, 0));
		rows.add(ingredient(bench, Ingredient.INDICATOR, 0));
		rows.add(herzium(bench, Feature.SLOT_POP, 0));

		rows.add(new BenchRow.Title(bench, "herzium.bench.speed.inventory"));
		rows.add(ingredient(bench, Ingredient.OPENING, 0));
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable("herzium.bench.speed.opened", millis(SuperFastInventoryController.openedAfter()),
			millis(SuperFastInventoryController.tickAfter()))).when(c -> c.superFastInventory && SuperFastInventoryController.lastOpenWasImmediate() && SuperFastInventoryController.tickAfter() >= 0.0F));
		rows.add(new BenchRow.Note(bench, 1, false, () -> lastOpen() == null ? Component.empty() : lastOpen())
			.when(c -> c.superFastInventory && !SuperFastInventoryController.lastOpenWasImmediate() && lastOpen() != null));
		if (Ingredient.present().contains(Ingredient.POINTER)) {
			rows.add(ingredient(bench, Ingredient.POINTER, 1).when(c -> c.superFastInventory));
		}
		rows.add(ingredient(bench, Ingredient.STEADY, 0));
		rows.add(ingredient(bench, Ingredient.LEAVE, 0));
		rows.add(toggle(bench, KEY + "hide_recipe_book", 0, c -> c.hideRecipeBook, (c, on) -> c.hideRecipeBook = on).playing(ZScene.BOOK));
		rows.add(toggle(bench, KEY + "remove_animations", 0, c -> c.reduceInventoryMotion, (c, on) -> c.reduceInventoryMotion = on).playing(ZScene.MOTION));
		rows.add(new BenchRow.Note(bench, 0, false, () -> Component.translatable("herzium.bench.speed.always")));

		rows.add(new BenchRow.Title(bench, "herzium.bench.speed.measured"));
		rows.add(herzium(bench, Feature.RESPONSE_METER, 0));
		Predicate<InventoryTweaksConfig> meter = c -> c.herzium.on(Feature.RESPONSE_METER);
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable("herzium.monitor.frame", millis(ResponseMeter.lastFrameMs()), millis(ResponseMeter.averageFrameMs()))).when(meter));
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable("herzium.monitor.tick", millis(ResponseMeter.lastTickMs()), millis(ResponseMeter.averageTickMs()))).when(meter));
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable("herzium.monitor.samples", ResponseMeter.samples())).when(meter));
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable("herzium.monitor.paired", HotbarOrderController.pairedSlips())).when(meter));
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable("herzium.monitor.first_hits", HotbarOrderController.firstHits())).when(meter));
		rows.add(herzium(bench, Feature.SHAPE_MONITOR, 0));
		Predicate<InventoryTweaksConfig> shape = c -> c.herzium.on(Feature.SHAPE_MONITOR);
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable("herzium.monitor.ticks", ShapeMonitor.ticks())).when(shape));
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable("herzium.monitor.slot_after_click", ShapeMonitor.slotAfterClick())).when(shape));
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable("herzium.monitor.repeated_slot", ShapeMonitor.repeatedSlot())).when(shape));
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable("herzium.monitor.double_placement", ShapeMonitor.doublePlacement())).when(shape));
	}

	private static BenchRow ingredient(final BenchScreen bench, final Ingredient each, final int depth) {
		return toggle(bench, each.key, depth, each.get, each.set).playing(each);
	}

	private static String millis(final float value) {
		return value < 0.0F ? "-" : String.format(Locale.ROOT, "%.1f", value);
	}

	/** One of Herzium's own switches. */
	private static BenchRow herzium(final BenchScreen bench, final Feature feature, final int depth) {
		return toggle(bench, feature.key(), depth, c -> c.herzium.on(feature), (c, on) -> c.herzium = c.herzium.with(feature, on));
	}

	/** A mod that comes inside: its own window has its options, and this is the door the search finds. */
	private static void module(final List<BenchRow> rows, final BenchScreen bench, final BundledModule module) {
		rows.add(new BenchRow.Action(bench, module.key(), 0, () -> Component.translatable(KEY + "advanced.open"), () -> bench.show(module.open(bench))));
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable(module.inside() ? "herzium.module.inside" : "herzium.module.apart", module.version())));
	}

	/** Why the last press of the inventory key opened when it did; null before the first one. */
	private static @Nullable Component lastOpen() {
		if (SuperFastInventoryController.lastOpenWasImmediate()) {
			return Component.translatable(KEY + "fast_open.immediate");
		}
		if (SuperFastInventoryController.lastPressSettledAPair()) {
			return Component.translatable(KEY + "fast_open.settled_pair");
		}
		if (SuperFastInventoryController.lastOpenHadInputConflict()) {
			MutableComponent names = Component.empty();
			for (String mapping : SuperFastInventoryController.lastConflictMappings()) {
				names.append(names.getSiblings().isEmpty() ? "" : ", ").append(Component.translatable(mapping));
			}
			return Component.translatable(KEY + "fast_open.conflict", names);
		}
		String code = SuperFastInventoryController.lastFallbackCode();
		return code.isEmpty() ? null : Component.translatable(KEY + "fast_open.reason." + switch (code) {
			case "window-not-active" -> "window_not_active";
			case "multiple-inventory-clicks" -> "multiple_clicks";
			case "inventory-click-already-consumed" -> "already_consumed";
			default -> "other";
		});
	}

	private static void pointer(final List<BenchRow> rows, final BenchScreen bench) {
		rows.add(new BenchRow.Note(bench, 0, false, () -> Component.translatable(BENCH + "pointer.how")));
		rows.add(new BenchRow.Toggle(bench, BENCH + "pointer.own", 0, c -> c.isCursorEnabled(bench.stage().target),
			(c, on) -> c.setCursorEnabled(bench.stage().target, on)).when(c -> bench.stage().target != CursorTarget.INVENTORY));
		rows.add(new BenchRow.Action(bench, BENCH + "pointer.centre", 0, () -> Component.translatable(KEY + "crop.center"),
			() -> bench.change(c -> c.setPosition(bench.stage().target, null), true)).when(c -> c.getPosition(bench.stage().target) != null));
		if (!VanillaFixes.CENTERS_THE_POINTER) {
			rows.add(toggle(bench, KEY + "center_mouse_fix", 0, c -> c.centerMouseFix, (c, on) -> c.centerMouseFix = on).playing(ZScene.CENTER).onItsOwn());
		}
	}

	private static void size(final List<BenchRow> rows, final BenchScreen bench) {
		rows.add(toggle(bench, BENCH + "size.own", 0, c -> c.inventoryGuiScalerEnabled, (c, on) -> c.inventoryGuiScalerEnabled = on));
		rows.add(scale(bench, BENCH + "size.scale", 1, c -> c.inventoryGuiScale, (c, value) -> c.inventoryGuiScale = value)
			.when(c -> c.inventoryGuiScalerEnabled));
		rows.add(toggle(bench, KEY + "pixel_perfect_scale", 1, c -> c.pixelPerfectScale, (c, on) -> c.pixelPerfectScale = on)
			.when(c -> c.inventoryGuiScalerEnabled));
		rows.add(toggle(bench, KEY + "advanced.containers.global", 0, c -> c.affectAllContainers, (c, on) -> c.affectAllContainers = on)
			.when(c -> c.inventoryGuiScalerEnabled && !c.containerProfilesEnabled));
		rows.add(toggle(bench, KEY + "advanced.containers.profiles", 0, c -> c.containerProfilesEnabled, (c, on) -> ownSizes(c, on))
			.when(c -> c.inventoryGuiScalerEnabled));
		container(rows, bench, "chest", c -> c.chestContainerScaleEnabled, (c, on) -> c.chestContainerScaleEnabled = on,
			c -> c.chestContainerScale, (c, value) -> c.chestContainerScale = value);
		container(rows, bench, "shulker", c -> c.shulkerContainerScaleEnabled, (c, on) -> c.shulkerContainerScaleEnabled = on,
			c -> c.shulkerContainerScale, (c, value) -> c.shulkerContainerScale = value);
		container(rows, bench, "ender_chest", c -> c.enderChestContainerScaleEnabled, (c, on) -> c.enderChestContainerScaleEnabled = on,
			c -> c.enderChestContainerScale, (c, value) -> c.enderChestContainerScale = value);
		container(rows, bench, "barrel", c -> c.barrelContainerScaleEnabled, (c, on) -> c.barrelContainerScaleEnabled = on,
			c -> c.barrelContainerScale, (c, value) -> c.barrelContainerScale = value);
		rows.add(new BenchRow.Action(bench, BENCH + "size.real", 0, () -> Component.translatable(KEY + "advanced.open"),
			() -> bench.show(new GuiScalerScreen(bench))));
	}

	private static void container(final List<BenchRow> rows, final BenchScreen bench, final String id,
		final Predicate<InventoryTweaksConfig> on, final BiConsumer<InventoryTweaksConfig, Boolean> set,
		final ToDoubleFunction<InventoryTweaksConfig> scale, final ObjDoubleConsumer<InventoryTweaksConfig> write) {
		Predicate<InventoryTweaksConfig> open = c -> c.inventoryGuiScalerEnabled && c.containerProfilesEnabled;
		rows.add(toggle(bench, KEY + "advanced.containers." + id, 1, on, set).when(open));
		rows.add(scale(bench, KEY + "advanced.containers.scale", 2, scale, write).when(open.and(on)));
	}

	/** Each container's own size, starting from the one it had: turning them on changes nothing by itself. */
	private static void ownSizes(final InventoryTweaksConfig config, final boolean on) {
		if (on && !config.containerProfilesEnabled) {
			double now = config.affectAllContainers ? config.inventoryGuiScale : 1.0;
			config.chestContainerScale = now;
			config.shulkerContainerScale = now;
			config.enderChestContainerScale = now;
			config.barrelContainerScale = now;
			config.chestContainerScaleEnabled = config.affectAllContainers;
			config.shulkerContainerScaleEnabled = config.affectAllContainers;
			config.enderChestContainerScaleEnabled = config.affectAllContainers;
			config.barrelContainerScaleEnabled = config.affectAllContainers;
		}
		config.containerProfilesEnabled = on;
	}

	/** The size asked for this inventory, before it is rounded to whole pixels or to what fits. */
	static double scaleOf(final InventoryTweaksConfig config, final CursorTarget target) {
		if (target == CursorTarget.INVENTORY || !config.containerProfilesEnabled) {
			return config.inventoryGuiScale;
		}
		return switch (target) {
			case SHULKER -> config.shulkerContainerScale;
			case ENDER_CHEST -> config.enderChestContainerScale;
			case BARREL -> config.barrelContainerScale;
			default -> config.chestContainerScale;
		};
	}

	/** The size pulled by hand from the corner of the inventory on the bench. */
	static void setScale(final InventoryTweaksConfig config, final CursorTarget target, final double value) {
		config.inventoryGuiScalerEnabled = true;
		if (target == CursorTarget.INVENTORY) {
			config.inventoryGuiScale = value;
			return;
		}
		if (!config.containerProfilesEnabled) {
			ownSizes(config, true);
		}
		switch (target) {
			case SHULKER -> {
				config.shulkerContainerScaleEnabled = true;
				config.shulkerContainerScale = value;
			}
			case ENDER_CHEST -> {
				config.enderChestContainerScaleEnabled = true;
				config.enderChestContainerScale = value;
			}
			case BARREL -> {
				config.barrelContainerScaleEnabled = true;
				config.barrelContainerScale = value;
			}
			default -> {
				config.chestContainerScaleEnabled = true;
				config.chestContainerScale = value;
			}
		}
	}

	private static void colours(final List<BenchRow> rows, final BenchScreen bench) {
		rows.add(new BenchRow.Colour(bench, KEY + "frame_layer", 0, c -> c.frameColor, (c, value) -> c.frameColor = value));
		rows.add(opacity(bench, BENCH + "colours.opacity", 1, c -> c.frameOpacity, (c, value) -> c.frameOpacity = (int) value));
		rows.add(new BenchRow.Colour(bench, KEY + "slot_layer", 0, c -> c.slotColor, (c, value) -> c.slotColor = value));
		rows.add(opacity(bench, BENCH + "colours.opacity", 1, c -> c.slotOpacity, (c, value) -> c.slotOpacity = (int) value));
		rows.add(new BenchRow.Choice<>(bench, KEY + "texture_source", 0, TextureSource.values(), c -> c.inventoryTextureSource,
			(c, value) -> c.inventoryTextureSource = value, value -> KEY + "texture." + word(value)));
		rows.add(new BenchRow.Note(bench, 0, false, () -> Component.translatable(BENCH + "colours.everywhere")));
	}

	private static void backdrop(final List<BenchRow> rows, final BenchScreen bench) {
		rows.add(new BenchRow.Action(bench, KEY + "custom_background", 0, () -> Component.translatable(KEY + (bench.importing() ? "background.importing" : "background.choose")),
			bench::chooseBackground).usableWhen(() -> !bench.importing()));
		rows.add(new BenchRow.Note(bench, 0, false, () -> bench.backgroundStatus()));
		Predicate<InventoryTweaksConfig> has = c -> c.customBackgroundFile != null;
		rows.add(opacity(bench, BENCH + "backdrop.opacity", 1, c -> c.backgroundOpacity, (c, value) -> c.backgroundOpacity = (int) value).when(has));
		rows.add(new BenchRow.Slider(bench, KEY + "advanced.performance.background_fps", 1, 1, 60, 1, c -> c.animatedBackgroundFps,
			(c, value) -> c.animatedBackgroundFps = (int) value, value -> (int) value + " FPS").when(has));
		rows.add(toggle(bench, KEY + "advanced.performance.pause_background", 1, c -> c.pauseAnimatedBackgroundWhenUnfocused,
			(c, on) -> c.pauseAnimatedBackgroundWhenUnfocused = on).when(has));
		rows.add(new BenchRow.Action(bench, BENCH + "backdrop.remove", 1, () -> Component.translatable(KEY + "background.remove"),
			() -> bench.change(c -> c.customBackgroundFile = null, true)).when(has));
		rows.add(opacity(bench, BENCH + "backdrop.darkness", 0, c -> c.inventoryBackdropOpacity, (c, value) -> c.inventoryBackdropOpacity = (int) value));
	}

	private static void shape(final List<BenchRow> rows, final BenchScreen bench) {
		rows.add(new BenchRow.Note(bench, 0, true, () -> Component.translatable(KEY + "next_gen.risk")));
		rows.add(new BenchRow.Tiles<>(bench, BENCH + "shape.style", NextGenStyle.values(), c -> c.nextGenStyle, (c, value) -> c.nextGenStyle = value,
			value -> KEY + "next_gen.style." + word(value), (graphics, value, x, y, width, height, chosen) ->
				NextGenInventory.drawPlan(graphics, value, x, y, width, height, bench.config(), chosen ? ZTheme.LILAC_PALE : ZTheme.SILVER))
			.guarded((value, yes) -> value != NextGenStyle.OFF && bench.config().nextGenStyle == NextGenStyle.OFF && bench.ask("next_gen", "continue", yes)));
		rows.add(new BenchRow.Note(bench, 0, true, () -> Component.translatable(KEY + "next_gen.too_small"))
			.when(c -> c.nextGenStyle != NextGenStyle.OFF && NextGenInventory.styleFor(c, bench.width, bench.height) != c.nextGenStyle));
		rows.add(new BenchRow.Action(bench, BENCH + "shape.edit", 1, () -> Component.translatable(KEY + "next_gen.custom.edit"),
			() -> bench.show(new NextGenLayoutScreen(bench))).when(c -> c.nextGenStyle == NextGenStyle.CUSTOM));
	}

	/** Which key wins, and how the hotbar looks. */
	private static void hotbar(final List<BenchRow> rows, final BenchScreen bench) {
		rows.add(new BenchRow.Tiles<>(bench, "herzium.bench.hotbar.order", new HotbarOrder[] {HotbarOrder.HERZIUM, HotbarOrder.VANILLA, HotbarOrder.VANILLA_REVERSED}, c -> c.herzium.order(), (c, value) -> c.herzium = c.herzium.with(value),
			HotbarOrder::translationKey, BenchKeys::plan));
		rows.add(new BenchRow.Note(bench, 0, false, () -> Component.translatable(
			bench.config().herzium.order() == HotbarOrder.VANILLA ? "herzium.config.vanilla_note" : "herzium.config.alternate_note")));
		rows.add(new BenchRow.Title(bench, "herzium.bench.hotbar.look"));
		rows.add(new BenchRow.Tiles<>(bench, BENCH + "hotbar.style", HotbarStyle.values(), c -> c.hotbarStyle, (c, value) -> c.hotbarStyle = value,
			value -> KEY + "next_gen.hotbar." + word(value), BenchCatalogue::hotbarPlan));
		rows.add(toggle(bench, KEY + "next_gen.hotbar.motion", 0, c -> c.hotbarMotion, (c, on) -> c.hotbarMotion = on));
		rows.add(toggle(bench, KEY + "next_gen.hotbar.reactions", 0, c -> c.hotbarReactions, (c, on) -> c.hotbarReactions = on));
		rows.add(new BenchRow.Toggle(bench, KEY + "next_gen.hotbar.bars", 0, c -> c.hotbarStatusFollow, (c, on) -> c.hotbarStatusFollow = on)
			.guarded((on, yes) -> on && bench.ask("next_gen.hotbar.bars", "enable", yes)));
	}

	/** Nine slots where each hotbar puts them, small. */
	private static void hotbarPlan(final net.minecraft.client.gui.GuiGraphicsExtractor graphics, final HotbarStyle style,
		final int x, final int y, final int width, final int height, final boolean chosen) {
		int color = chosen ? ZTheme.LILAC_PALE : ZTheme.SILVER;
		int slot = Math.max(3, Math.min(5, (width - 8) / 10));
		int step = slot + 1;
		for (int index = 0; index < 9; index++) {
			int left;
			int top;
			if (style == HotbarStyle.VERTICAL) {
				int small = Math.max(2, (height - 8) / 9);
				left = x + width - small - 4;
				top = y + (height - 9 * (small + 1)) / 2 + index * (small + 1);
				graphics.fill(left, top, left + small + 1, top + small, index == 0 ? ZTheme.VIOLET_BRIGHT : color);
				continue;
			}
			left = x + (width - 9 * step) / 2 + index * step + (style == HotbarStyle.SPLIT ? (index < 4 ? -4 : index > 4 ? 4 : 0) : 0);
			top = y + height - slot - 4 - (style == HotbarStyle.VISOR ? Math.round((float) Math.sin(index / 8.0 * Math.PI) * -4.0F) + 4 : 0);
			if (style == HotbarStyle.GHOST) {
				graphics.outline(left, top, slot, slot, ZTheme.alpha(color, 150));
			} else {
				graphics.fill(left, top, left + slot, top + slot, index == 0 ? ZTheme.VIOLET_BRIGHT : color);
			}
		}
	}

	private static void items(final List<BenchRow> rows, final BenchScreen bench) {
		rows.add(new BenchItems(bench, BENCH + "items.list"));
		Predicate<InventoryTweaksConfig> picked = c -> bench.picked(c) != null;
		rows.add(new BenchRow.Colour(bench, KEY + "item_highlighter.background_color", 1, c -> pickedOr(bench, c).backgroundColor,
			(c, value) -> pickedOr(bench, c).backgroundColor = value).when(picked));
		rows.add(new BenchRow.Colour(bench, KEY + "item_highlighter.border_color", 1, c -> pickedOr(bench, c).borderColor,
			(c, value) -> pickedOr(bench, c).borderColor = value).when(picked));
		rows.add(toggle(bench, BENCH + "items.hotbar", 1, c -> pickedOr(bench, c).highlightHotbar, (c, on) -> pickedOr(bench, c).highlightHotbar = on).when(picked));
		rows.add(toggle(bench, BENCH + "items.dynamic", 1, c -> pickedOr(bench, c).dynamicHighlight, (c, on) -> pickedOr(bench, c).dynamicHighlight = on).when(picked));
		rows.add(new BenchRow.Action(bench, BENCH + "items.remove", 1, () -> Component.translatable(KEY + "background.remove"), bench::dropPicked).when(picked));
		rows.add(new BenchRow.Action(bench, BENCH + "items.all", 0, () -> Component.translatable(KEY + "advanced.open"),
			() -> bench.show(new ItemHighlighterScreen(bench, bench.config(), saved -> bench.replace(saved)))));
		rows.add(toggle(bench, GLOW + "focus", 0, c -> c.accessibilitySlotFocusEnabled, (c, on) -> c.accessibilitySlotFocusEnabled = on));
		Predicate<InventoryTweaksConfig> focus = c -> c.accessibilitySlotFocusEnabled;
		rows.add(new BenchRow.Colour(bench, GLOW + "focus_color", 1, c -> c.accessibilitySlotFocusColor, (c, value) -> c.accessibilitySlotFocusColor = value).when(focus));
		rows.add(opacity(bench, GLOW + "focus_opacity", 1, c -> c.accessibilitySlotFocusOpacity, (c, value) -> c.accessibilitySlotFocusOpacity = (int) value).when(focus));
		rows.add(toggle(bench, GLOW + "focus_pulse", 1, c -> c.accessibilitySlotFocusPulse, (c, on) -> c.accessibilitySlotFocusPulse = on).when(focus));
	}

	private static final ItemHighlight NONE = new ItemHighlight();

	private static ItemHighlight pickedOr(final BenchScreen bench, final InventoryTweaksConfig config) {
		ItemHighlight picked = bench.picked(config);
		return picked == null ? NONE : picked;
	}

	private static void players(final List<BenchRow> rows, final BenchScreen bench) {
		Predicate<InventoryTweaksConfig> on = c -> c.visiblePlayerGlowEnabled;
		rows.add(toggle(bench, GLOW + "player_glow", 0, on, (c, value) -> c.visiblePlayerGlowEnabled = value));
		rows.add(new BenchRow.Note(bench, 1, false, () -> Component.translatable(BENCH + "players.walls")).when(on));
		rows.add(new BenchRow.Colour(bench, GLOW + "player_glow.color", 1, c -> c.visiblePlayerGlowColor, (c, value) -> c.visiblePlayerGlowColor = value).when(on));
		rows.add(toggle(bench, GLOW + "player_highlight", 1, c -> c.visiblePlayerHighlightEnabled, (c, value) -> c.visiblePlayerHighlightEnabled = value).when(on));
		rows.add(opacity(bench, GLOW + "player_glow.intensity", 2, c -> c.visiblePlayerGlowIntensity, (c, value) -> c.visiblePlayerGlowIntensity = (int) value)
			.when(on.and(c -> c.visiblePlayerHighlightEnabled)));
		rows.add(toggle(bench, GLOW + "player_light_glow", 1, c -> c.visiblePlayerLightGlowEnabled, (c, value) -> c.visiblePlayerLightGlowEnabled = value).when(on));
		rows.add(opacity(bench, GLOW + "player_light_glow.intensity", 2, c -> c.visiblePlayerGlowBrightness, (c, value) -> c.visiblePlayerGlowBrightness = (int) value)
			.when(on.and(c -> c.visiblePlayerLightGlowEnabled)));
		rows.add(opacity(bench, BENCH + "players.depth", 1, c -> c.visiblePlayerDepthIntensity, (c, value) -> c.visiblePlayerDepthIntensity = (int) value).when(on));
		rows.add(new BenchRow.Slider(bench, GLOW + "player_glow.distance", 1, 4, 96, 1, c -> c.visiblePlayerGlowDistance,
			(c, value) -> c.visiblePlayerGlowDistance = (int) value, value -> Component.translatable(KEY + "advanced.blocks", (int) value).getString()).when(on));
		rows.add(toggle(bench, GLOW + "player_glow.pulse", 1, c -> c.visiblePlayerGlowPulse, (c, value) -> c.visiblePlayerGlowPulse = value).when(on));
	}

	private static void around(final List<BenchRow> rows, final BenchScreen bench) {
		rows.add(new BenchRow.Choice<>(bench, AROUND + "tabs", 0, TabStyle.values(), c -> c.tabStyle, (c, value) -> c.tabStyle = value,
			value -> AROUND + "tabs." + word(value)));
		Predicate<InventoryTweaksConfig> tabs = c -> c.tabStyle != TabStyle.VANILLA;
		rows.add(new BenchRow.Colour(bench, AROUND + "tab_color", 1, c -> c.tabColor, (c, value) -> c.tabColor = value).when(c -> c.tabStyle == TabStyle.CUSTOM));
		rows.add(opacity(bench, AROUND + "tab_opacity", 1, c -> c.tabOpacity, (c, value) -> c.tabOpacity = (int) value).when(c -> c.tabStyle == TabStyle.CUSTOM));
		rows.add(toggle(bench, AROUND + "creative_tabs", 1, c -> c.themeCreativeTabs, (c, on) -> c.themeCreativeTabs = on).when(tabs));
		rows.add(toggle(bench, AROUND + "recipe_tabs", 1, c -> c.themeRecipeBookTabs, (c, on) -> c.themeRecipeBookTabs = on).when(tabs));
		rows.add(toggle(bench, AROUND + "scrollbars", 1, c -> c.themeScrollbars, (c, on) -> c.themeScrollbars = on).when(tabs));
		rows.add(toggle(bench, AROUND + "effects", 1, c -> c.themeEffects, (c, on) -> c.themeEffects = on).when(tabs));
		rows.add(new BenchRow.Choice<>(bench, AROUND + "tooltips", 0, PartStyle.values(), c -> c.tooltipStyle, (c, value) -> c.tooltipStyle = value,
			value -> AROUND + "part." + word(value)));
		Predicate<InventoryTweaksConfig> ownTooltip = c -> c.tooltipStyle == PartStyle.CUSTOM;
		rows.add(new BenchRow.Colour(bench, AROUND + "tooltip_background", 1, c -> c.tooltipBackgroundColor, (c, value) -> c.tooltipBackgroundColor = value).when(ownTooltip));
		rows.add(new BenchRow.Colour(bench, AROUND + "tooltip_frame", 1, c -> c.tooltipFrameColor, (c, value) -> c.tooltipFrameColor = value).when(ownTooltip));
		rows.add(opacity(bench, AROUND + "tooltip_opacity", 1, c -> c.tooltipOpacity, (c, value) -> c.tooltipOpacity = (int) value).when(ownTooltip));
		rows.add(toggle(bench, AROUND + "tooltip_everywhere", 1, c -> c.tooltipEverywhere, (c, on) -> c.tooltipEverywhere = on)
			.when(c -> c.tooltipStyle != PartStyle.VANILLA));
		rows.add(new BenchRow.Choice<>(bench, AROUND + "buttons", 0, PartStyle.values(), c -> c.buttonStyle, (c, value) -> c.buttonStyle = value,
			value -> AROUND + "part." + word(value)));
		rows.add(new BenchRow.Colour(bench, AROUND + "button_color", 1, c -> c.buttonColor, (c, value) -> c.buttonColor = value).when(c -> c.buttonStyle == PartStyle.CUSTOM));
	}

	private static void more(final List<BenchRow> rows, final BenchScreen bench) {
		rows.add(new BenchRow.Toggle(bench, KEY + "mascot", 0, c -> ZMascot.prefs().enabled, (c, on) -> ZMascot.setEnabled(on)).playing(ZScene.MASCOT));
		rows.add(new BenchRow.Action(bench, KEY + "advanced.keybind.menu", 0, () -> bench.waitingForKey()
			? Component.translatable(KEY + "advanced.keybind.press") : ConfigMenuKeyBinding.mapping().getTranslatedKeyMessage(), bench::waitForKey));
		rows.add(new BenchRow.Note(bench, 1, true, () -> Component.translatable(KEY + "advanced.keybind.conflicts.found"))
			.when(c -> ConfigMenuKeyBinding.conflictCount(Minecraft.getInstance()) > 0));
		rows.add(new BenchRow.Action(bench, KEY + "issues_tracker", 0, () -> CompatibilityIssueManager.hasIssues()
			? Component.literal(Integer.toString(CompatibilityIssueManager.issues().size())) : Component.translatable(KEY + "advanced.open"),
			() -> bench.show(new IssuesTrackerScreen(bench))));
		rows.add(new BenchRow.Slider(bench, KEY + "advanced.performance.particles", 0, 0, 200, 5, c -> c.menuParticleDensity,
			(c, value) -> c.menuParticleDensity = (int) value, value -> (int) value + "%"));
		rows.add(toggle(bench, KEY + "advanced.performance.unfocused_particles", 0, c -> c.reduceParticlesWhenUnfocused, (c, on) -> c.reduceParticlesWhenUnfocused = on));
		rows.add(toggle(bench, KEY + "advanced.safety.backups", 0, c -> c.automaticBackups, (c, on) -> c.automaticBackups = on));
		rows.add(new BenchRow.Slider(bench, KEY + "advanced.safety.retention", 1, 1, 10, 1, c -> c.backupRetention, (c, value) -> c.backupRetention = (int) value,
			value -> Integer.toString((int) value)).when(c -> c.automaticBackups));
		rows.add(new BenchRow.Action(bench, KEY + "advanced.safety.restore", 1, () -> Component.translatable(KEY + "advanced.restore"), () -> {
			boolean restored = ConfigStore.restoreLatestBackup();
			bench.reload();
			bench.say(KEY + (restored ? "advanced.safety.restore.ok" : "advanced.safety.restore.none"));
		}).when(c -> c.automaticBackups));
		rows.add(new BenchRow.Action(bench, KEY + "advanced.safety.export", 0, () -> Component.translatable(KEY + "advanced.export"), bench::exportSettings));
		rows.add(new BenchRow.Action(bench, KEY + "advanced.safety.import", 0, () -> Component.translatable(KEY + "advanced.import"), bench::importSettings));
		rows.add(new BenchRow.Action(bench, KEY + "advanced.safety.folder", 0, () -> Component.translatable(KEY + "advanced.open"), BenchFiles::openExports));
	}

	private static BenchRow toggle(final BenchScreen bench, final String key, final int depth, final Predicate<InventoryTweaksConfig> get,
		final BiConsumer<InventoryTweaksConfig, Boolean> set) {
		return new BenchRow.Toggle(bench, key, depth, get, set);
	}

	private static BenchRow scale(final BenchScreen bench, final String key, final int depth, final ToDoubleFunction<InventoryTweaksConfig> get,
		final ObjDoubleConsumer<InventoryTweaksConfig> set) {
		return new BenchRow.Slider(bench, key, depth, 0.65, 3.15, 0.01, get, set, value -> Math.round(value * 100.0) + "%");
	}

	/** 0 to 255 in the file, 0 to 100 for the eye. */
	private static BenchRow opacity(final BenchScreen bench, final String key, final int depth, final ToDoubleFunction<InventoryTweaksConfig> get,
		final ObjDoubleConsumer<InventoryTweaksConfig> set) {
		return new BenchRow.Slider(bench, key, depth, 0, 255, 1, get, set, value -> Math.round(value * 100.0 / 255.0) + "%");
	}

	private static String word(final Enum<?> value) {
		return value.name().toLowerCase(Locale.ROOT);
	}
}
