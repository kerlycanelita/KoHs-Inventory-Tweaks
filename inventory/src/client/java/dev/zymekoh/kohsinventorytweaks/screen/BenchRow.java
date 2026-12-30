package dev.zymekoh.kohsinventorytweaks.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dev.zymekoh.kohsinventorytweaks.KoHsInventoryTweaksClient;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig;
import dev.zymekoh.kohsinventorytweaks.ui.ZDraw;
import dev.zymekoh.kohsinventorytweaks.ui.ZIcon;
import dev.zymekoh.kohsinventorytweaks.ui.ZMotion;
import dev.zymekoh.kohsinventorytweaks.ui.ZTheme;
import java.awt.Color;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/**
 * One option on the bench. A row draws itself and answers the hand that touches it; every change is live on the
 * inventory beside it and can be undone, so nothing asks to be saved. A row that depends on another folds away
 * with it, and a small rune marks what is no longer as it came: touching the rune puts it back.
 */
abstract class BenchRow {
	static final int LINE = 20;
	static final InventoryTweaksConfig FRESH = new InventoryTweaksConfig();
	private static final int INDENT = 9;

	/** What a row needs of the screen it lives on. */
	interface Bench {
		InventoryTweaksConfig config();

		/** Changes the settings; {@code done} is false while a hand is still dragging. */
		void change(Consumer change, boolean done);

		interface Consumer extends java.util.function.Consumer<InventoryTweaksConfig> {
		}
	}

	/** Asks the player before a value is taken: true when it did, and then {@code yes} takes it. */
	interface Guard<E> {
		boolean asks(E value, Runnable yes);
	}

	final Bench bench;
	final String key;
	final int depth;
	private Predicate<InventoryTweaksConfig> shown = config -> true;
	private Supplier<Boolean> usable = () -> true;
	boolean onItsOwn;
	/** A small scene of what the option does, before its name. */
	private @Nullable ZIcon scene;
	/** 0 folded, 1 unfolded. */
	float open = -1.0F;
	float light;
	/** 0 when the explanation waits beside the row, 1 when it is written under it. */
	float told = -1.0F;
	/** Seconds since the last frame, for whatever moves inside the row. */
	float seconds;
	/** The explanation in lines, for the two widths it is asked in: under the row and at the foot of the panel. */
	private @Nullable List<FormattedCharSequence> words;
	private @Nullable List<FormattedCharSequence> otherWords;
	private int wordsWidth = -1;
	private int otherWidth = -1;

	BenchRow(final Bench bench, final String key, final int depth) {
		this.bench = bench;
		this.key = key;
		this.depth = depth;
	}

	BenchRow when(final Predicate<InventoryTweaksConfig> condition) {
		this.shown = condition;
		return this;
	}

	/** Stays usable in a part another mod has taken over: this option is not among what it took. */
	BenchRow onItsOwn() {
		this.onItsOwn = true;
		return this;
	}

	BenchRow usableWhen(final Supplier<Boolean> condition) {
		this.usable = condition;
		return this;
	}

	BenchRow playing(final ZIcon scene) {
		this.scene = scene;
		return this;
	}

	final @Nullable ZIcon scene() {
		return this.scene;
	}

	/** What the scene takes from the name. */
	final int inset() {
		return this.scene == null ? 0 : 20;
	}

	final boolean shown() {
		return this.shown.test(this.bench.config());
	}

	final boolean usable() {
		return this.usable.get();
	}

	Component name() {
		return Component.translatable(this.key);
	}

	/** What the row does, for the callout beside it; null when the name says it all. */
	@Nullable Component explanation() {
		String description = this.key + ".description";
		return Language.getInstance().has(description) ? Component.translatable(description) : null;
	}

	/** The explanation in lines of this width, for writing it under the row; none when it depends on the hand. */
	List<FormattedCharSequence> words(final Font font, final int width) {
		if (this.words != null && this.wordsWidth == width) {
			return this.words;
		}
		if (this.otherWords != null && this.otherWidth == width) {
			return this.otherWords;
		}
		this.otherWords = this.words;
		this.otherWidth = this.wordsWidth;
		Component explanation = this.explanation();
		this.words = explanation == null ? List.of() : font.split(explanation, Math.max(20, width));
		this.wordsWidth = width;
		return this.words;
	}

	/** Another language or font may have come. */
	final void forgetWords() {
		this.words = null;
		this.otherWords = null;
	}

	int indent() {
		return this.depth * INDENT;
	}

	abstract int height(Font font, int width);

	/** Draws the row in a box of its own height; {@code mouseX} and {@code mouseY} are relative to it. */
	abstract void draw(GuiGraphicsExtractor graphics, Font font, int x, int y, int width, int mouseX, int mouseY);

	/** A press at a point relative to the row. */
	boolean press(final double x, final double y, final int width) {
		return false;
	}

	void drag(final double x, final double y, final int width) {
	}

	void release() {
	}

	/** Left and right on the keyboard. */
	boolean step(final int direction) {
		return false;
	}

	/** Enter or space. */
	boolean activate() {
		return false;
	}

	boolean typed(final String text) {
		return false;
	}

	boolean key(final KeyEvent event) {
		return false;
	}

	/** Lets go of the keyboard when the hand goes elsewhere. */
	void leave() {
	}

	boolean modified() {
		return false;
	}

	void reset() {
	}

	/** The state in words, for the narrator. */
	Component state() {
		return Component.empty();
	}

	// ---- drawing shared by the rows ----------------------------------------

	/** The row's name, cut with an ellipsis when its control needs the room; a rune when it was changed. */
	final void label(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final int room) {
		int color = this.usable() ? ZTheme.mix(0xFFE2D6EE, ZTheme.TEXT, this.light) : ZTheme.TEXT_DISABLED;
		graphics.text(font, cut(font, this.name().getString(), Math.max(8, room)), x, y, color, false);
	}

	/** Nine more pixels when the name takes a second line beside a control. */
	final int second(final Font font, final int room) {
		return font.width(this.name()) > room ? 9 : 0;
	}

	/** The name in one line, or in two when it is longer than its room. */
	final void name(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final int room) {
		if (this.second(font, room) == 0) {
			this.label(graphics, font, x, y, room);
			return;
		}
		int color = this.usable() ? ZTheme.mix(0xFFE2D6EE, ZTheme.TEXT, this.light) : ZTheme.TEXT_DISABLED;
		String whole = this.name().getString();
		String first = font.plainSubstrByWidth(whole, room);
		int space = first.lastIndexOf(' ');
		first = space > 0 ? first.substring(0, space) : first;
		graphics.text(font, first, x, y, color, false);
		graphics.text(font, cut(font, whole.substring(first.length()).strip(), room), x, y + 9, color, false);
	}

	/** What the tests ask for with -Dherzium.words=true: every text that did not fit, once each. */
	private static final @Nullable Set<String> TIGHT = Boolean.getBoolean("herzium.words") ? new HashSet<>() : null;

	static void tight(final String text, final int room) {
		if (TIGHT != null && TIGHT.add(text)) {
			KoHsInventoryTweaksClient.LOGGER.info("[words] does not fit in {}: {}", room, text);
		}
	}

	static String cut(final Font font, final String text, final int room) {
		if (font.width(text) <= room) {
			return text;
		}
		tight(text, room);
		return font.plainSubstrByWidth(text, Math.max(1, room - font.width("\u2026"))) + "\u2026";
	}

	/** A chip: a small plate with a word on it. */
	static void chip(
		final GuiGraphicsExtractor graphics,
		final Font font,
		final String word,
		final int x,
		final int y,
		final int width,
		final int height,
		final boolean chosen,
		final boolean lit
	) {
		int border = chosen ? ZTheme.LILAC : lit ? ZTheme.BORDER : ZTheme.BORDER_SOFT;
		int fill = chosen ? ZTheme.SURFACE_SELECTED : lit ? ZTheme.SURFACE_HOVER : ZTheme.SURFACE_LIGHT;
		ZDraw.chamfer(graphics, x, y, width, height, 2, border);
		ZDraw.chamfer(graphics, x + 1, y + 1, width - 2, height - 2, 1, fill);
		graphics.text(font, cut(font, word, width - 6), x + (width - Math.min(font.width(word), width - 6)) / 2, y + (height - 8) / 2 + 1,
			chosen ? ZTheme.TEXT : ZTheme.TEXT_MUTED, false);
	}

	static boolean inside(final double x, final double y, final int left, final int top, final int width, final int height) {
		return x >= left && x < left + width && y >= top && y < top + height;
	}

	// ---- the kinds of row ----------------------------------------------------

	/** On or off: the whole row is the switch. */
	static final class Toggle extends BenchRow {
		private static final int TRACK = 22;
		private final Predicate<InventoryTweaksConfig> get;
		private final BiConsumer<InventoryTweaksConfig, Boolean> set;
		private float knob = -1.0F;
		private @Nullable Guard<Boolean> guard;

		Toggle(final Bench bench, final String key, final int depth, final Predicate<InventoryTweaksConfig> get,
			final BiConsumer<InventoryTweaksConfig, Boolean> set) {
			super(bench, key, depth);
			this.get = get;
			this.set = set;
		}

		Toggle guarded(final Guard<Boolean> guard) {
			this.guard = guard;
			return this;
		}

		boolean on() {
			return this.get.test(this.bench.config());
		}

		private int room(final int width) {
			return width - TRACK - 6 - this.inset();
		}

		@Override
		int height(final Font font, final int width) {
			return LINE + this.second(font, this.room(width));
		}

		@Override
		void draw(final GuiGraphicsExtractor graphics, final Font font, final int x, final int top, final int width, final int mouseX, final int mouseY) {
			this.name(graphics, font, x + this.inset(), top + 6, this.room(width));
			int y = top + this.second(font, this.room(width)) / 2;
			if (this.scene() != null) {
				this.scene().draw(graphics, x, y + 2, 16, !this.usable() ? 0.0F : Math.max(this.light, this.on() ? 0.35F : 0.0F));
			}
			float target = this.on() ? 1.0F : 0.0F;
			this.knob = this.knob < 0.0F ? target : ZMotion.approach(this.knob, target, 22.0F, this.seconds);
			int left = x + width - TRACK;
			int border = ZTheme.mix(ZTheme.mix(ZTheme.BORDER_SOFT, ZTheme.BORDER, this.light), ZTheme.LILAC, this.knob);
			ZDraw.chamfer(graphics, left, y + 5, TRACK, 11, 2, this.usable() ? border : ZTheme.BORDER_SOFT);
			ZDraw.chamfer(graphics, left + 1, y + 6, TRACK - 2, 9, 1, ZTheme.mix(0xFF1B1028, ZTheme.VIOLET, this.usable() ? this.knob : 0.0F));
			int knobX = left + 2 + Math.round((TRACK - 11) * this.knob);
			graphics.fill(knobX, y + 7, knobX + 7, y + 14, this.usable() ? ZTheme.mix(ZTheme.SILVER, ZTheme.TEXT, this.knob) : ZTheme.TEXT_DISABLED);
		}

		@Override
		boolean press(final double x, final double y, final int width) {
			return this.activate();
		}

		@Override
		boolean activate() {
			if (!this.usable()) {
				return false;
			}
			boolean next = !this.on();
			Runnable take = () -> this.bench.change(config -> this.set.accept(config, next), true);
			if (this.guard == null || !this.guard.asks(next, take)) {
				take.run();
			}
			return true;
		}

		@Override
		boolean step(final int direction) {
			return this.on() == direction < 0 && this.activate();
		}

		@Override
		boolean modified() {
			return this.on() != this.get.test(FRESH);
		}

		@Override
		void reset() {
			boolean fresh = this.get.test(FRESH);
			this.bench.change(config -> this.set.accept(config, fresh), true);
		}

		@Override
		Component state() {
			return Component.translatable(this.on() ? "screen.kohs_inventory_tweaks.enabled" : "screen.kohs_inventory_tweaks.disabled");
		}
	}

	/** A number on a track. */
	static final class Slider extends BenchRow {
		private final double from;
		private final double to;
		private final double step;
		private final ToDoubleFunction<InventoryTweaksConfig> get;
		private final ObjDoubleConsumer<InventoryTweaksConfig> set;
		private final DoubleFunction<String> words;
		private boolean dragging;

		Slider(final Bench bench, final String key, final int depth, final double from, final double to, final double step,
			final ToDoubleFunction<InventoryTweaksConfig> get, final ObjDoubleConsumer<InventoryTweaksConfig> set, final DoubleFunction<String> words) {
			super(bench, key, depth);
			this.from = from;
			this.to = to;
			this.step = step;
			this.get = get;
			this.set = set;
			this.words = words;
		}

		private double value() {
			return this.get.applyAsDouble(this.bench.config());
		}

		@Override
		int height(final Font font, final int width) {
			return LINE + 7;
		}

		@Override
		void draw(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final int width, final int mouseX, final int mouseY) {
			String words = this.words.apply(this.value());
			int wordsWidth = font.width(words);
			this.label(graphics, font, x, y + 4, width - wordsWidth - 8);
			graphics.text(font, words, x + width - wordsWidth, y + 4, this.usable() ? ZTheme.LILAC_PALE : ZTheme.TEXT_DISABLED, false);
			float part = (float) Mth.clamp((this.value() - this.from) / (this.to - this.from), 0.0, 1.0);
			int head = x + Math.round((width - 5) * part);
			graphics.fill(x, y + 19, x + width, y + 21, ZTheme.SCROLL_TRACK);
			graphics.fill(x, y + 19, head + 2, y + 21, this.usable() ? ZTheme.VIOLET_ELECTRIC : ZTheme.TEXT_DISABLED);
			int grow = this.dragging ? 1 : 0;
			graphics.fill(head - grow, y + 15 - grow, head + 5 + grow, y + 25 + grow, ZTheme.mix(ZTheme.LILAC, ZTheme.TEXT, Math.max(this.light, this.dragging ? 1.0F : 0.0F)));
		}

		private void take(final double x, final int width, final boolean done) {
			double part = Mth.clamp((x - 2.0) / Math.max(1.0, width - 5.0), 0.0, 1.0);
			this.write(this.from + part * (this.to - this.from), done);
		}

		private void write(final double wanted, final boolean done) {
			double value = Mth.clamp(this.from + Math.round((wanted - this.from) / this.step) * this.step, this.from, this.to);
			this.bench.change(config -> this.set.accept(config, value), done);
		}

		@Override
		boolean press(final double x, final double y, final int width) {
			if (!this.usable()) {
				return false;
			}
			this.dragging = true;
			this.take(x, width, false);
			return true;
		}

		@Override
		void drag(final double x, final double y, final int width) {
			if (this.dragging) {
				this.take(x, width, false);
			}
		}

		@Override
		void release() {
			if (this.dragging) {
				this.dragging = false;
				this.write(this.value(), true);
			}
		}

		@Override
		boolean step(final int direction) {
			if (!this.usable()) {
				return false;
			}
			this.write(this.value() + direction * Math.max(this.step, (this.to - this.from) / 50.0), true);
			return true;
		}

		@Override
		boolean modified() {
			return Math.abs(this.value() - this.get.applyAsDouble(FRESH)) > 1.0e-6;
		}

		@Override
		void reset() {
			this.write(this.get.applyAsDouble(FRESH), true);
		}

		@Override
		Component state() {
			return Component.literal(this.words.apply(this.value()));
		}
	}

	/** A few words to choose from, all in sight. */
	static final class Choice<E> extends BenchRow {
		private static final int CHIP = 15;
		private final E[] values;
		private final Function<InventoryTweaksConfig, E> get;
		private final BiConsumer<InventoryTweaksConfig, E> set;
		private final Function<E, String> words;

		Choice(final Bench bench, final String key, final int depth, final E[] values, final Function<InventoryTweaksConfig, E> get,
			final BiConsumer<InventoryTweaksConfig, E> set, final Function<E, String> words) {
			super(bench, key, depth);
			this.values = values;
			this.get = get;
			this.set = set;
			this.words = words;
		}

		private int columns(final Font font, final int width) {
			int widest = 24;
			for (E value : this.values) {
				widest = Math.max(widest, font.width(Component.translatable(this.words.apply(value))) + 10);
			}
			return Mth.clamp((width + 3) / (widest + 3), 1, this.values.length);
		}

		@Override
		int height(final Font font, final int width) {
			int columns = this.columns(font, width);
			return LINE - 3 + (this.values.length + columns - 1) / columns * (CHIP + 3) + 2;
		}

		@Override
		void draw(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final int width, final int mouseX, final int mouseY) {
			this.label(graphics, font, x, y + 5, width);
			int columns = this.columns(font, width);
			int chip = (width - (columns - 1) * 3) / columns;
			E chosen = this.get.apply(this.bench.config());
			for (int index = 0; index < this.values.length; index++) {
				int left = index % columns * (chip + 3);
				int top = LINE - 3 + index / columns * (CHIP + 3);
				chip(graphics, font, Component.translatable(this.words.apply(this.values[index])).getString(), x + left, y + top, chip, CHIP,
					this.values[index] == chosen, inside(mouseX, mouseY, left, top, chip, CHIP));
			}
		}

		@Override
		boolean press(final double x, final double y, final int width) {
			Font font = net.minecraft.client.Minecraft.getInstance().font;
			int columns = this.columns(font, width);
			int chip = (width - (columns - 1) * 3) / columns;
			for (int index = 0; index < this.values.length; index++) {
				if (this.usable() && inside(x, y, index % columns * (chip + 3), LINE - 3 + index / columns * (CHIP + 3), chip, CHIP)) {
					this.choose(this.values[index]);
					return true;
				}
			}
			return false;
		}

		private void choose(final E value) {
			this.bench.change(config -> this.set.accept(config, value), true);
		}

		@Override
		boolean step(final int direction) {
			if (!this.usable()) {
				return false;
			}
			int now = java.util.Arrays.asList(this.values).indexOf(this.get.apply(this.bench.config()));
			this.choose(this.values[Math.floorMod(now + direction, this.values.length)]);
			return true;
		}

		@Override
		boolean activate() {
			return this.step(1);
		}

		@Override
		boolean modified() {
			return this.get.apply(this.bench.config()) != this.get.apply(FRESH);
		}

		@Override
		void reset() {
			this.choose(this.get.apply(FRESH));
		}

		@Override
		Component state() {
			return Component.translatable(this.words.apply(this.get.apply(this.bench.config())));
		}
	}

	/** Shapes to choose from, each drawn small. */
	static final class Tiles<E> extends BenchRow {
		interface Painter<E> {
			void paint(GuiGraphicsExtractor graphics, E value, int x, int y, int width, int height, boolean chosen);
		}

		private static final int TILE = 40;
		private final E[] values;
		private final Function<InventoryTweaksConfig, E> get;
		private final BiConsumer<InventoryTweaksConfig, E> set;
		private final Function<E, String> words;
		private final Painter<E> painter;
		/** The tile under the pointer, for the callout. */
		private @Nullable E hovered;
		private @Nullable Guard<E> guard;
		private int measured = -1;
		private int[] tops = {0};

		Tiles(final Bench bench, final String key, final E[] values, final Function<InventoryTweaksConfig, E> get,
			final BiConsumer<InventoryTweaksConfig, E> set, final Function<E, String> words, final Painter<E> painter) {
			super(bench, key, 0);
			this.values = values;
			this.get = get;
			this.set = set;
			this.words = words;
			this.painter = painter;
		}

		Tiles<E> guarded(final Guard<E> guard) {
			this.guard = guard;
			return this;
		}

		private static int columns(final int width) {
			return Math.max(2, (width + 4) / 62);
		}

		/** Where each row of tiles begins, and where the last one ends: a row takes a second line for its names only when one needs it. */
		private int[] tops(final Font font, final int width) {
			int columns = columns(width);
			int tile = (width - (columns - 1) * 4) / columns;
			if (width != this.measured) {
				this.measured = width;
				this.tops = new int[(this.values.length + columns - 1) / columns + 1];
				this.tops[0] = LINE - 2;
				for (int row = 1; row < this.tops.length; row++) {
					boolean longer = false;
					for (int index = (row - 1) * columns; index < Math.min(this.values.length, row * columns); index++) {
						longer |= font.width(Component.translatable(this.words.apply(this.values[index]))) > tile;
					}
					this.tops[row] = this.tops[row - 1] + TILE + (longer ? 23 : 14);
				}
			}
			return this.tops;
		}

		/** Each tile has its own: they stay beside it. */
		@Override
		List<FormattedCharSequence> words(final Font font, final int width) {
			return List.of();
		}

		@Override
		int height(final Font font, final int width) {
			int[] tops = this.tops(font, width);
			return tops[tops.length - 1] + 2;
		}

		@Override
		void draw(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final int width, final int mouseX, final int mouseY) {
			this.label(graphics, font, x, y + 5, width);
			int columns = columns(width);
			int tile = (width - (columns - 1) * 4) / columns;
			int[] tops = this.tops(font, width);
			E chosen = this.get.apply(this.bench.config());
			this.hovered = null;
			for (int index = 0; index < this.values.length; index++) {
				E value = this.values[index];
				int left = index % columns * (tile + 4);
				int top = tops[index / columns];
				boolean lit = inside(mouseX, mouseY, left, top, tile, tops[index / columns + 1] - top - 2);
				if (lit) {
					this.hovered = value;
				}
				boolean isChosen = value == chosen;
				int border = isChosen ? ZTheme.LILAC : lit ? ZTheme.BORDER_HOT : ZTheme.BORDER_SOFT;
				ZDraw.chamfer(graphics, x + left, y + top, tile, TILE, 3, border);
				ZDraw.chamfer(graphics, x + left + 1, y + top + 1, tile - 2, TILE - 2, 2, isChosen ? ZTheme.SURFACE_SELECTED : ZTheme.SURFACE_PREVIEW);
				this.painter.paint(graphics, value, x + left + 4, y + top + 4, tile - 8, TILE - 8, isChosen || lit);
				String words = Component.translatable(this.words.apply(value)).getString();
				int color = isChosen ? ZTheme.TEXT : ZTheme.TEXT_MUTED;
				int from = 0;
				if (font.width(words) > tile) {
					// The first line ends at a space.
					int space = font.plainSubstrByWidth(words, tile + 4).lastIndexOf(' ');
					if (space > 0) {
						String first = words.substring(0, space);
						graphics.text(font, first, x + left + (tile - font.width(first)) / 2, y + top + TILE + 2, color, false);
						words = words.substring(space + 1);
						from = 9;
					}
				}
				words = cut(font, words, tile + 3);
				graphics.text(font, words, x + left + (tile - font.width(words)) / 2, y + top + TILE + 2 + from, color, false);
			}
		}

		@Override
		@Nullable Component explanation() {
			if (this.hovered != null) {
				String description = this.words.apply(this.hovered) + ".description";
				if (Language.getInstance().has(description)) {
					return Component.translatable(description);
				}
			}
			return super.explanation();
		}

		@Override
		boolean press(final double x, final double y, final int width) {
			int columns = columns(width);
			int tile = (width - (columns - 1) * 4) / columns;
			for (int index = 0; index < this.values.length; index++) {
				int row = index / columns;
				if (this.usable() && row + 1 < this.tops.length && inside(x, y, index % columns * (tile + 4), this.tops[row], tile, this.tops[row + 1] - this.tops[row] - 2)) {
					this.choose(this.values[index]);
					return true;
				}
			}
			return false;
		}

		private void choose(final E value) {
			Runnable take = () -> this.bench.change(config -> this.set.accept(config, value), true);
			if (this.guard == null || !this.guard.asks(value, take)) {
				take.run();
			}
		}

		@Override
		boolean step(final int direction) {
			if (!this.usable()) {
				return false;
			}
			int now = java.util.Arrays.asList(this.values).indexOf(this.get.apply(this.bench.config()));
			this.choose(this.values[Math.floorMod(now + direction, this.values.length)]);
			return true;
		}

		@Override
		boolean activate() {
			return this.step(1);
		}

		@Override
		boolean modified() {
			return this.get.apply(this.bench.config()) != this.get.apply(FRESH);
		}

		@Override
		void reset() {
			this.choose(this.get.apply(FRESH));
		}

		@Override
		Component state() {
			return Component.translatable(this.words.apply(this.get.apply(this.bench.config())));
		}
	}

	/** A colour: its swatch in the row, and on touch a field of shades, a bar of hues, its code and a few at hand. */
	static final class Colour extends BenchRow {
		private static final int FIELD = 58;
		private static final int HUE_BAR = 9;
		private static final int[] AT_HAND = {0xFFFFFF, 0xB05CFF, 0x7C3AED, 0xEC4BB6, 0x3FDCFF, 0x57D38C, 0xFFC857, 0xD11F4A, 0x8E8AA0, 0x26202E};
		private final ToIntFunction<InventoryTweaksConfig> get;
		private final ObjIntConsumer<InventoryTweaksConfig> set;
		private boolean picking;
		private int held;
		private float hue;
		private float shade;
		private float value = 1.0F;
		private int known = -1;
		private @Nullable String code;

		Colour(final Bench bench, final String key, final int depth, final ToIntFunction<InventoryTweaksConfig> get,
			final ObjIntConsumer<InventoryTweaksConfig> set) {
			super(bench, key, depth);
			this.get = get;
			this.set = set;
		}

		private int colour() {
			return this.get.applyAsInt(this.bench.config()) & 0xFFFFFF;
		}

		/** The picker's own place in the field; read again only when the colour came from elsewhere. */
		private void follow() {
			int colour = this.colour();
			if (colour == this.known) {
				return;
			}
			float[] hsv = Color.RGBtoHSB(colour >> 16 & 255, colour >> 8 & 255, colour & 255, null);
			if (hsv[1] > 0.0F && hsv[2] > 0.0F) {
				this.hue = hsv[0];
			}
			this.shade = hsv[1];
			this.value = hsv[2];
			this.known = colour;
		}

		@Override
		int height(final Font font, final int width) {
			return this.picking ? LINE + FIELD + 38 : LINE;
		}

		@Override
		void draw(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final int width, final int mouseX, final int mouseY) {
			this.follow();
			int colour = this.colour();
			this.label(graphics, font, x, y + 6, width - 34);
			ZDraw.chamfer(graphics, x + width - 28, y + 4, 28, 12, 2, this.picking ? ZTheme.LILAC : ZTheme.mix(ZTheme.BORDER_SOFT, ZTheme.BORDER_HOT, this.light));
			ZDraw.chamfer(graphics, x + width - 27, y + 5, 26, 10, 1, 0xFF000000 | colour);
			if (!this.picking) {
				return;
			}
			int top = y + LINE;
			int fieldWidth = width - HUE_BAR - 5;
			int slices = Math.min(48, Math.max(8, fieldWidth / 3));
			for (int slice = 0; slice < slices; slice++) {
				int left = x + slice * fieldWidth / slices;
				int right = x + (slice + 1) * fieldWidth / slices;
				int full = 0xFF000000 | Color.HSBtoRGB(this.hue, slice / (float) (slices - 1), 1.0F);
				graphics.fillGradient(left, top, right, top + FIELD, full, 0xFF000000);
			}
			int dotX = x + Math.round(this.shade * (fieldWidth - 1));
			int dotY = top + Math.round((1.0F - this.value) * (FIELD - 1));
			graphics.outline(dotX - 3, dotY - 3, 7, 7, 0xFF000000);
			graphics.outline(dotX - 2, dotY - 2, 5, 5, 0xFFFFFFFF);
			int barX = x + width - HUE_BAR;
			for (int sixth = 0; sixth < 6; sixth++) {
				graphics.fillGradient(barX, top + sixth * FIELD / 6, barX + HUE_BAR, top + (sixth + 1) * FIELD / 6,
					0xFF000000 | Color.HSBtoRGB(sixth / 6.0F, 1.0F, 1.0F), 0xFF000000 | Color.HSBtoRGB((sixth + 1) / 6.0F, 1.0F, 1.0F));
			}
			int hueY = top + Math.round(this.hue * (FIELD - 1));
			graphics.fill(barX - 2, hueY - 1, barX + HUE_BAR + 2, hueY + 2, 0xFF000000);
			graphics.fill(barX - 1, hueY, barX + HUE_BAR + 1, hueY + 1, 0xFFFFFFFF);

			int handY = top + FIELD + 4;
			int step = Math.max(6, width / AT_HAND.length);
			for (int index = 0; index < AT_HAND.length; index++) {
				int left = x + index * step;
				boolean lit = inside(mouseX, mouseY, index * step, LINE + FIELD + 4, step - 2, 10);
				graphics.fill(left, handY, left + step - 2, handY + 10, lit || AT_HAND[index] == colour ? ZTheme.TEXT : ZTheme.BORDER_SOFT);
				graphics.fill(left + 1, handY + 1, left + step - 3, handY + 9, 0xFF000000 | AT_HAND[index]);
			}
			String words = this.code != null ? "#" + this.code + (System.nanoTime() / 400_000_000L % 2 == 0 ? "_" : "") : String.format(Locale.ROOT, "#%06X", colour);
			ZDraw.chamfer(graphics, x, handY + 14, 56, 14, 2, this.code != null ? ZTheme.LILAC : ZTheme.BORDER_SOFT);
			ZDraw.chamfer(graphics, x + 1, handY + 15, 54, 12, 1, 0xFF120A20);
			graphics.text(font, words, x + 5, handY + 17, ZTheme.TEXT, false);
		}

		@Override
		boolean press(final double x, final double y, final int width) {
			if (!this.usable()) {
				return false;
			}
			if (y < LINE) {
				this.picking = !this.picking;
				this.code = null;
				return true;
			}
			int fieldWidth = width - HUE_BAR - 5;
			double fieldY = y - LINE;
			if (fieldY < FIELD) {
				this.held = x < fieldWidth + 2 ? 1 : 2;
				this.code = null;
				this.drag(x, y, width);
				return true;
			}
			double handY = fieldY - FIELD - 4;
			int step = Math.max(6, width / AT_HAND.length);
			if (handY >= 0 && handY < 10) {
				int index = (int) (x / step);
				if (index >= 0 && index < AT_HAND.length) {
					this.write(AT_HAND[index], true);
				}
				return true;
			}
			if (handY >= 14 && handY < 28 && x < 56) {
				this.code = this.code == null ? "" : this.code;
				return true;
			}
			this.code = null;
			return true;
		}

		@Override
		void drag(final double x, final double y, final int width) {
			if (this.held == 1) {
				this.shade = (float) Mth.clamp(x / Math.max(1.0, width - HUE_BAR - 6.0), 0.0, 1.0);
				this.value = 1.0F - (float) Mth.clamp((y - LINE) / (FIELD - 1.0), 0.0, 1.0);
			} else if (this.held == 2) {
				this.hue = (float) Mth.clamp((y - LINE) / (FIELD - 1.0), 0.0, 0.9999);
			} else {
				return;
			}
			int colour = Color.HSBtoRGB(this.hue, this.shade, this.value) & 0xFFFFFF;
			this.known = colour;
			this.bench.change(config -> this.set.accept(config, colour), false);
		}

		@Override
		void release() {
			if (this.held != 0) {
				this.held = 0;
				int colour = this.colour();
				this.bench.change(config -> this.set.accept(config, colour), true);
			}
		}

		private void write(final int colour, final boolean done) {
			this.code = null;
			this.bench.change(config -> this.set.accept(config, colour), done);
		}

		@Override
		boolean typed(final String text) {
			if (this.code == null) {
				return false;
			}
			for (char letter : text.toCharArray()) {
				if (Character.digit(letter, 16) >= 0 && this.code.length() < 6) {
					this.code += Character.toUpperCase(letter);
				}
			}
			if (this.code.length() == 6) {
				this.write(Integer.parseInt(this.code, 16), true);
			}
			return true;
		}

		@Override
		boolean key(final KeyEvent event) {
			if (this.code == null) {
				return false;
			}
			if (event.isEscape()) {
				this.code = null;
			} else if (event.key() == InputConstants.KEY_BACKSPACE && !this.code.isEmpty()) {
				this.code = this.code.substring(0, this.code.length() - 1);
			} else if (event.isPaste()) {
				this.typed(net.minecraft.client.Minecraft.getInstance().keyboardHandler.getClipboard().replace("#", "").trim());
			}
			return true;
		}

		@Override
		void leave() {
			this.code = null;
		}

		@Override
		boolean activate() {
			return this.press(0.0, 0.0, 100);
		}

		@Override
		boolean modified() {
			return this.colour() != (this.get.applyAsInt(FRESH) & 0xFFFFFF);
		}

		@Override
		void reset() {
			this.write(this.get.applyAsInt(FRESH) & 0xFFFFFF, true);
		}

		@Override
		Component state() {
			return Component.literal(String.format(Locale.ROOT, "#%06X", this.colour()));
		}
	}

	/** Something to do. */
	static final class Action extends BenchRow {
		private final Supplier<Component> word;
		private final Runnable press;

		Action(final Bench bench, final String key, final int depth, final Supplier<Component> word, final Runnable press) {
			super(bench, key, depth);
			this.word = word;
			this.press = press;
		}

		@Override
		int height(final Font font, final int width) {
			return LINE + this.second(font, width - this.plate(font, width) - 6 - this.inset());
		}

		private int plate(final Font font, final int width) {
			return Math.min(width * 60 / 100, font.width(this.word.get()) + 12);
		}

		@Override
		void draw(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final int width, final int mouseX, final int mouseY) {
			int plate = this.plate(font, width);
			int room = width - plate - 6 - this.inset();
			this.name(graphics, font, x + this.inset(), y + 6, room);
			int lower = this.second(font, room) / 2;
			if (this.scene() != null) {
				this.scene().draw(graphics, x, y + 2 + lower, 16, this.usable() ? this.light : 0.0F);
			}
			chip(graphics, font, this.word.get().getString(), x + width - plate, y + 3 + lower, plate, 14, false, this.usable() && this.light > 0.3F);
		}

		@Override
		boolean press(final double x, final double y, final int width) {
			return this.activate();
		}

		@Override
		boolean activate() {
			if (!this.usable()) {
				return false;
			}
			this.press.run();
			return true;
		}

		@Override
		Component state() {
			return this.word.get();
		}
	}

	/** Words to read: how something is now, or what it may cost. */
	static final class Note extends BenchRow {
		private final Supplier<Component> words;
		private final boolean risk;

		Note(final Bench bench, final int depth, final boolean risk, final Supplier<Component> words) {
			super(bench, "", depth);
			this.words = words;
			this.risk = risk;
		}

		@Override
		Component name() {
			return this.words.get();
		}

		@Override
		@Nullable Component explanation() {
			return null;
		}

		private List<FormattedCharSequence> lines(final Font font, final int width) {
			return font.split(this.words.get(), Math.max(20, width - 8));
		}

		@Override
		int height(final Font font, final int width) {
			return this.lines(font, width).size() * 10 + 7;
		}

		@Override
		void draw(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final int width, final int mouseX, final int mouseY) {
			List<FormattedCharSequence> lines = this.lines(font, width);
			graphics.fill(x, y + 3, x + 2, y + 3 + lines.size() * 10, this.risk ? ZTheme.CRIMSON_BRIGHT : ZTheme.VIOLET_DEEP);
			for (int line = 0; line < lines.size(); line++) {
				graphics.text(font, lines.get(line), x + 8, y + 4 + line * 10, this.risk ? 0xFFFFB3C2 : ZTheme.TEXT_MUTED, false);
			}
		}
	}

	/** A few words over a group of options of the same part. */
	static final class Title extends BenchRow {
		Title(final Bench bench, final String key) {
			super(bench, key, 0);
		}

		@Override
		@Nullable Component explanation() {
			return null;
		}

		@Override
		int height(final Font font, final int width) {
			return 20;
		}

		@Override
		void draw(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final int width, final int mouseX, final int mouseY) {
			String words = cut(font, this.name().getString(), width - 12);
			graphics.text(font, words, x, y + 9, ZTheme.LILAC, false);
			int from = x + font.width(words) + 5;
			graphics.fill(from, y + 13, x + width, y + 14, ZTheme.BORDER_SOFT);
		}
	}

	/** A heading between groups of options, used by the search to say where each one lives. */
	static final class Heading extends BenchRow {
		private final BenchPart part;

		Heading(final Bench bench, final BenchPart part) {
			super(bench, "", 0);
			this.part = part;
		}

		@Override
		Component name() {
			return this.part.title();
		}

		@Override
		@Nullable Component explanation() {
			return null;
		}

		@Override
		int height(final Font font, final int width) {
			return 19;
		}

		@Override
		void draw(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final int width, final int mouseX, final int mouseY) {
			this.part.icon.draw(graphics, x, y + 3, 12, this.light);
			graphics.text(font, this.part.title(), x + 16, y + 6, ZTheme.LILAC, false);
			graphics.fill(x, y + 17, x + width, y + 18, ZTheme.BORDER_SOFT);
		}
	}

	/** Moves the row's light toward the pointer and its fold toward open, by time and not by frames. */
	final void animate(final boolean lit, final boolean wordy, final float seconds) {
		this.seconds = seconds;
		this.light = ZMotion.approach(this.light, lit ? 1.0F : 0.0F, 16.0F, seconds);
		float words = wordy ? 1.0F : 0.0F;
		this.told = this.told < 0.0F || Math.abs(this.told - words) < 0.01F ? words : ZMotion.approach(this.told, words, 15.0F, seconds);
		float target = this.shown() ? 1.0F : 0.0F;
		if (this.open < 0.0F) {
			this.open = target;
		} else {
			this.open = ZMotion.approach(this.open, target, 15.0F, seconds);
			if (Math.abs(this.open - target) < 0.01F) {
				this.open = target;
			}
		}
	}
}
