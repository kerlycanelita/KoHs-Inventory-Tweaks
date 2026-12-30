package dev.zymekoh.kohsinventorytweaks.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dev.zymekoh.herzium.gui.ModIconLoader;
import dev.zymekoh.kohsinventorytweaks.config.ConfigStore;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.ItemHighlight;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.ProfilePreset;
import dev.zymekoh.kohsinventorytweaks.cursor.CursorTarget;
import dev.zymekoh.kohsinventorytweaks.input.ConfigMenuKeyBinding;
import dev.zymekoh.kohsinventorytweaks.media.BackgroundMediaManager;
import dev.zymekoh.kohsinventorytweaks.render.InventoryTextureManager;
import dev.zymekoh.kohsinventorytweaks.ui.ZBackdrop;
import dev.zymekoh.kohsinventorytweaks.ui.ZDraw;
import dev.zymekoh.kohsinventorytweaks.ui.ZMascot;
import dev.zymekoh.kohsinventorytweaks.ui.ZMotion;
import dev.zymekoh.kohsinventorytweaks.ui.ZScene;
import dev.zymekoh.kohsinventorytweaks.ui.ZTheme;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/**
 * The settings, as a bench with your inventory on it. Touch a part of it and its options come out beside it: the
 * ingredients of its crafting table are what makes it fast, and the landing point, the size and the items that stand
 * out are set on the inventory itself. Everything is applied as it is touched and written at once: instead of asking
 * whether to save, any change can be taken back, one by one with undo or each with the rune beside it. Typing anywhere
 * looks an option up by name. Without a world it still opens, with the parts that need none.
 */
public final class BenchScreen extends Screen implements BenchRow.Bench, ZMascot.Floor {
	/** What the mod is called, in every language. */
	public static final String NAME = "KoHs Inventory Tweaks";
	private static final String KEY = "screen.kohs_inventory_tweaks.";
	private static final Identifier BACK = Identifier.withDefaultNamespace("widget/page_backward");
	private static final Identifier BACK_LIT = Identifier.withDefaultNamespace("widget/page_backward_highlighted");
	private static final Identifier FORWARD = Identifier.withDefaultNamespace("widget/page_forward");
	private static final Identifier FORWARD_LIT = Identifier.withDefaultNamespace("widget/page_forward_highlighted");
	private static final Identifier SEARCH = Identifier.withDefaultNamespace("icon/search");
	private static final long TURN_NANOS = 330_000_000L;
	private static final long ENTRANCE_NANOS = 620_000_000L;
	private static final long FLASH_NANOS = 1_100_000_000L;
	private static final long CALLOUT_NANOS = 260_000_000L;
	private static final long FLIGHT_NANOS = 380_000_000L;
	private static final int PAD = 11;

	/** The bench is left as it was: the same part comes back, and the curtain of slots only rises once a session. */
	private static BenchPart lastPart = BenchPart.SPEED;
	private static boolean raised;
	/** What the player already said yes to, until the game closes. */
	private static final Set<String> UNDERSTOOD = new HashSet<>();

	/** Something that may cost the player: it waits for a yes. */
	private record Question(String key, String yes, Runnable then, long askedAt) {
	}

	private final Screen parent;
	private final List<BenchPart> parts = new ArrayList<>();
	private final Map<BenchPart, List<BenchRow>> rows = new EnumMap<>(BenchPart.class);
	private final float[] partLight = new float[BenchPart.values().length];
	private final BenchStage stage = new BenchStage(this);
	private final ZBackdrop backdrop = new ZBackdrop();
	private final SmoothScroll scroll = new SmoothScroll();
	private final long openedAt = System.nanoTime();
	private final boolean raising;
	private InventoryTweaksConfig working;
	private BenchLayout layout;
	private BenchPart part = lastPart;
	private EditBox search;
	private String captionWords = "";
	private int captionRoom;
	private List<FormattedCharSequence> captionLines = List.of();
	private float captionSide;
	private BenchLayout.Box searchPlate;
	private String looked = "";
	private @Nullable List<BenchRow> found;
	private @Nullable BenchRow held;
	private @Nullable BenchRow focused;
	private @Nullable BenchRow over;
	private long overSince;
	private @Nullable BenchRow flashed;
	private long flashedAt;
	private long turnedAt;
	private long lastFrame;
	private int contentHeight;
	/** Every explanation is written under its option when all of them fit. */
	private boolean wordy;
	/** Otherwise the one being looked at is written at the foot of the panel, this tall, or beside its row when the list needs the foot. */
	private int foot;
	private @Nullable BenchRow footRow;
	private float footLight;
	private @Nullable String pickedItem;
	private boolean importing;
	private boolean waitingForKey;
	private @Nullable Question question;
	/** Hotbar keys held down in this window, and whether the letter that comes with the last one is still on its way. */
	private final Set<Integer> heldKeys = new HashSet<>();
	private boolean swallowLetter;
	/** Where the icon of the part just chosen flies from, and since when. */
	private int flightX;
	private int flightY;
	private long flightAt;
	private Component said = Component.empty();
	private long saidAt;
	private int tools;

	/** Open on Herzium's page, whichever part was looked at last. */
	public static BenchScreen onSpeed(final Screen parent) {
		lastPart = BenchPart.SPEED;
		return new BenchScreen(parent);
	}

	public BenchScreen(final Screen parent) {
		super(Component.translatable(KEY + "title"));
		this.parent = parent;
		ConfigStore.meetHerzium();
		this.working = ConfigStore.get().copy();
		this.raising = !raised;
		raised = true;
		for (BenchPart each : BenchPart.values()) {
			if (each.exists()) {
				this.parts.add(each);
			}
		}
	}

	@Override
	protected void init() {
		int widest = 0;
		for (BenchPart each : this.parts) {
			widest = Math.max(widest, this.font.width(each.title()));
		}
		int[] groups = new int[BenchPart.Group.values().length];
		this.parts.forEach(each -> groups[each.group.ordinal()]++);
		this.layout = BenchLayout.fit(this.width, this.height, groups, widest);
		if (!this.part.open() || !this.part.exists()) {
			this.part = BenchPart.SPEED;
		}
		BenchLayout.Box bar = this.layout.bar();
		int doneWidth = Math.min(64, Math.max(36, this.font.width(Component.translatable("gui.done")) + 18));
		this.addRenderableWidget(new GlassButton(bar.right() - doneWidth, bar.y(), doneWidth, bar.height(),
			Component.translatable("gui.done"), pressed -> this.onClose(), GlassButton.Variant.PRIMARY));
		this.tools = bar.right() - doneWidth - 6 - 3 * 26;
		// The search is as wide as its hint when the bar has room for it; with less, the hint is its first word.
		String hint = Component.translatable(KEY + "bench.search").getString();
		int most = this.tools - 4 - (bar.x() + 24 + this.font.width(NAME) + 10);
		int searchWidth = Mth.clamp(Math.max(this.width / 5, this.font.width(hint) + 28), 70, Math.max(70, Math.min(150, most)));
		if (this.font.width(hint) > searchWidth - 26 && hint.indexOf(' ') > 0) {
			hint = hint.substring(0, hint.indexOf(' '));
		}
		this.searchPlate = new BenchLayout.Box(this.tools - searchWidth - 4, bar.y(), searchWidth, bar.height());
		this.search = new EditBox(this.font, this.searchPlate.x() + 19, bar.y() + (bar.height() - 8) / 2, searchWidth - 24, 10, Component.translatable(KEY + "bench.search"));
		this.search.setBordered(false);
		this.search.setHint(Component.literal(BenchRow.cut(this.font, hint, searchWidth - 22)).withColor(0x8E7DA3));
		this.search.setMaxLength(40);
		this.search.setValue(this.looked);
		this.search.setResponder(this::look);
		this.addRenderableWidget(this.search);
		this.rows.values().forEach(each -> each.forEach(BenchRow::forgetWords));
		this.measure();
	}

	// ---- what the rows and the stage ask for -----------------------------------

	@Override
	public InventoryTweaksConfig config() {
		return this.working;
	}

	@Override
	public void change(final Consumer change, final boolean done) {
		change.accept(this.working);
		this.working.activeProfile = ProfilePreset.CUSTOM;
		if (done) {
			if (!this.working.sameValues(ConfigStore.get())) {
				ConfigStore.replaceAndSave(this.working);
				ZMascot.react(ZMascot.Mood.HAPPY);
			}
			this.working = ConfigStore.get().copy();
		}
		InventoryTextureManager.invalidateConfiguration();
	}

	/** Takes a whole configuration that another window worked on. */
	void replace(final InventoryTweaksConfig other) {
		ConfigStore.replaceAndSave(other);
		this.reload();
	}

	/** Reads the settings again: another window, a backup or an undo changed them. */
	void reload() {
		this.working = ConfigStore.get().copy();
		InventoryTextureManager.invalidateConfiguration();
	}

	BenchStage stage() {
		return this.stage;
	}

	BenchLayout layout() {
		return this.layout;
	}

	void show(final Screen next) {
		this.minecraft.setScreen(next);
	}

	void say(final String key, final Object... words) {
		this.said = Component.translatable(key, words);
		this.saidAt = System.nanoTime();
	}

	/** Asks before something that may cost the player; false when they already said yes in this session. */
	boolean ask(final String key, final String yes, final Runnable then) {
		if (UNDERSTOOD.contains(key)) {
			return false;
		}
		this.question = new Question(key, yes, then, System.nanoTime());
		return true;
	}

	private void answer(final boolean yes) {
		Question asked = this.question;
		this.question = null;
		if (asked != null && yes) {
			UNDERSTOOD.add(asked.key());
			asked.then().run();
		}
	}

	@Nullable ItemHighlight picked(final InventoryTweaksConfig config) {
		return this.pickedItem == null ? null : config.findItemHighlight(this.pickedItem);
	}

	void pickItem(final String id) {
		this.pickedItem = id;
	}

	void dropPicked() {
		String id = this.pickedItem;
		if (id != null) {
			this.change(config -> config.removeItemHighlight(id), true);
			this.pickedItem = null;
		}
	}

	/** Lights the row of an option up, after its place on the bench was touched. */
	void point(final String option) {
		for (BenchRow row : this.listed()) {
			if (row.key.equals(option)) {
				this.flashed = row;
				this.flashedAt = System.nanoTime();
			}
		}
	}

	/** The option under the hand, or the one the keyboard is on. */
	@Nullable BenchRow lookedAt() {
		return this.over != null ? this.over : this.focused;
	}

	boolean importing() {
		return this.importing;
	}

	Component backgroundStatus() {
		return this.working.customBackgroundFile == null
			? Component.translatable(KEY + "background.limits")
			: Component.translatable(KEY + "background.selected", this.working.customBackgroundFile);
	}

	void chooseBackground() {
		BenchFiles.open(Component.translatable(KEY + "background.choose").getString(), null, "Images, GIF, MP4 or MOV", selected -> {
			this.importing = true;
			this.say(KEY + "crop.preparing");
			BackgroundMediaManager.prepareAsync(Path.of(selected)).whenComplete((result, failure) -> this.minecraft.execute(() -> {
				this.importing = false;
				if (failure != null) {
					this.say(KEY + "background.error.decode");
				} else if (!result.success() || result.media() == null) {
					this.say(result.messageKey());
				} else if (this.minecraft.screen == this) {
					this.show(new BenchCropScreen(this, result.media()));
				}
			}));
		}, "png", "jpg", "jpeg", "bmp", "gif", "mp4", "mov");
	}

	void exportSettings() {
		try {
			this.say(KEY + "advanced.safety.export.ok", ConfigStore.exportSnapshot().getFileName().toString());
		} catch (java.io.IOException failure) {
			this.say(KEY + "advanced.safety.file.error");
		}
	}

	void importSettings() {
		BenchFiles.open(Component.translatable(KEY + "advanced.safety.import").getString(), ConfigStore.exportsDirectory().toAbsolutePath().toString(),
			"JSON configuration", selected -> {
				try {
					ConfigStore.importSnapshot(Path.of(selected));
					this.reload();
					this.say(KEY + "advanced.safety.import.ok");
				} catch (java.io.IOException | RuntimeException failure) {
					this.say(KEY + "advanced.safety.file.error");
				}
			}, "json");
	}

	boolean waitingForKey() {
		return this.waitingForKey;
	}

	void waitForKey() {
		this.waitingForKey = true;
	}

	// ---- moving about ------------------------------------------------------------

	private List<BenchRow> rowsOf(final BenchPart of) {
		return this.rows.computeIfAbsent(of, each -> BenchCatalogue.rows(each, this));
	}

	private List<BenchRow> listed() {
		return this.found != null ? this.found : this.rowsOf(this.part);
	}

	/** Goes to a part, and to one of its options when it is named: the list rolls to it and it lights up. */
	void open(final BenchPart next, final @Nullable String option) {
		if (next == BenchPart.KOHS) {
			this.show(new KohsScreen(this));
			return;
		}
		if (next.companion != null) {
			this.show(next.companion.open(this));
			return;
		}
		if (!next.open()) {
			this.say("herzium.bench.needs_world");
			return;
		}
		if (!this.looked.isEmpty()) {
			this.search.setValue("");
		}
		if (next != this.part) {
			this.part = next;
			lastPart = next;
			this.turnedAt = System.nanoTime();
			this.scroll.snapTo(0.0);
			this.stage.comparing = false;
			BenchLayout.Box cell = this.layout.part(this.parts.indexOf(next));
			this.flightX = cell.x() + 6;
			this.flightY = cell.y() + cell.height() / 2;
			this.flightAt = this.turnedAt;
			if (next == BenchPart.SPEED) {
				this.stage.recipe.lay();
			}
			for (BenchRow row : this.rowsOf(next)) {
				row.open = -1.0F;
			}
		}
		this.let(null);
		this.measure();
		if (option != null) {
			int y = 0;
			for (BenchRow row : this.rowsOf(next)) {
				if (row.key.equals(option) && row.shown()) {
					this.flashed = row;
					this.flashedAt = System.nanoTime();
					if (y + this.heightOf(row) > this.layout.list().height()) {
						this.scroll.snapTo(y - 20.0);
					}
					break;
				}
				y += row.shown() ? this.heightOf(row) : 0;
			}
		}
	}

	/** Lets go of the row that had the keyboard and gives it to another. */
	private void let(final @Nullable BenchRow next) {
		if (this.focused != null && this.focused != next) {
			this.focused.leave();
		}
		this.focused = next;
	}

	private void look(final String words) {
		this.looked = words.trim();
		this.let(null);
		this.scroll.snapTo(0.0);
		if (this.looked.isEmpty()) {
			this.found = null;
			this.measure();
			return;
		}
		String[] wanted = plain(this.looked).split("\\s+");
		this.found = new ArrayList<>();
		for (BenchPart each : this.parts) {
			boolean headed = false;
			for (BenchRow row : each == BenchPart.KOHS || !each.open() ? List.<BenchRow>of() : this.rowsOf(each)) {
				if (row instanceof BenchRow.Note || row instanceof BenchRow.Title || !row.shown()) {
					continue;
				}
				Component explanation = row.explanation();
				String text = plain(each.title().getString() + " " + row.name().getString() + " " + (explanation == null ? "" : explanation.getString()));
				boolean all = true;
				for (String word : wanted) {
					all &= text.contains(word);
				}
				if (all) {
					if (!headed) {
						this.found.add(new BenchRow.Heading(this, each));
						headed = true;
					}
					this.found.add(row);
				}
			}
		}
		this.measure();
	}

	private static String plain(final String text) {
		return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
	}

	private int rowWidth(final BenchRow row) {
		return Math.max(20, this.layout.list().width() - PAD - 7 - row.indent());
	}

	/** The row, with its explanation under it when there is room for them all. */
	private int heightOf(final BenchRow row) {
		int height = row.height(this.font, this.rowWidth(row));
		return row.told <= 0.0F ? height : height + Math.round(this.wordsHeight(row) * row.told);
	}

	/** How far unfolded a row is; before its first frame, all or nothing. */
	private static float openOf(final BenchRow row) {
		return row.open < 0.0F ? row.shown() ? 1.0F : 0.0F : row.open;
	}

	private int wordsHeight(final BenchRow row) {
		int lines = row.words(this.font, this.rowWidth(row) - 4).size();
		return lines == 0 ? 0 : lines * 9 + 4;
	}

	private void measure() {
		int height = 0;
		int bare = 4;
		int words = 0;
		int tallest = 0;
		for (BenchRow row : this.listed()) {
			height += Math.round(this.heightOf(row) * openOf(row));
			if (row.shown()) {
				bare += row.height(this.font, this.rowWidth(row));
				words += this.wordsHeight(row);
				tallest = Math.max(tallest, row.words(this.font, this.footWidth()).size() * 10);
			}
		}
		int room = this.layout.list().height();
		this.wordy = bare + words <= room;
		this.foot = !this.wordy && tallest > 0 && bare + tallest + 26 <= room ? tallest + 20 : 0;
		this.contentHeight = height;
		this.scroll.setMaximum(Math.max(0, height + 4 - this.layout.list().height()));
	}

	// ---- drawing -------------------------------------------------------------------

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		BenchLayout.Box view = this.found != null ? null : this.stage.window(this.layout, this.part);
		if (view == null || view.empty()) {
			this.backdrop.draw(graphics, this.width, this.height, mouseX, mouseY);
			return;
		}
		// The world itself shows through the bench, as dark as it will be there.
		int[][] around = {
			{0, 0, this.width, view.y()}, {0, view.bottom(), this.width, this.height},
			{0, view.y(), view.x(), view.bottom()}, {view.right(), view.y(), this.width, view.bottom()}
		};
		for (int[] side : around) {
			graphics.enableScissor(side[0], side[1], side[2], side[3]);
			this.backdrop.draw(graphics, this.width, this.height, mouseX, mouseY);
			graphics.disableScissor();
		}
		if (this.part != BenchPart.HOTBAR) {
			int dark = this.stage.comparing ? BenchRow.FRESH.inventoryBackdropOpacity : this.working.inventoryBackdropOpacity;
			graphics.fill(view.x(), view.y(), view.right(), view.bottom(), dark << 24);
		}
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		long now = System.nanoTime();
		float seconds = this.lastFrame == 0L ? 0.016F : Math.min(0.1F, (now - this.lastFrame) / 1.0e9F);
		this.lastFrame = now;
		this.stage.recipe.wait.drawn(now);
		this.swallowLetter = false;
		this.scroll.update();
		// While a question waits, nothing under it answers the pointer.
		int handX = this.question == null ? mouseX : -1000;
		int handY = this.question == null ? mouseY : -1000;
		this.drawBar(graphics, handX, handY);
		this.drawRail(graphics, handX, handY, seconds);
		this.drawStage(graphics, handX, handY, seconds);
		this.drawOptions(graphics, handX, handY, seconds);
		super.extractRenderState(graphics, handX, handY, a);
		this.drawTurn(graphics, now);
		this.drawFlight(graphics, now);
		this.drawCallout(graphics, now);
		this.drawSaid(graphics, now);
		this.drawEntrance(graphics, now);
		this.drawQuestion(graphics, mouseX, mouseY, now);
	}

	private void drawBar(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY) {
		BenchLayout.Box bar = this.layout.bar();
		Identifier icon = ModIconLoader.iconFor("kohs_inventory_tweaks");
		if (icon != null) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, icon, bar.x() + 2, bar.y() + (bar.height() - 16) / 2, 0.0F, 0.0F, 16, 16, 16, 16);
		}
		int x = bar.x() + 24;
		int y = bar.y() + (bar.height() - 8) / 2;
		int room = this.search.getX() - 8 - x;
		// In a window too narrow for all of it, the name without KoHs.
		String name = this.font.width(NAME) <= room ? NAME : NAME.substring(NAME.indexOf(' ') + 1);
		graphics.text(this.font, BenchRow.cut(this.font, name, room), x, y, ZTheme.TEXT, true);
		x += this.font.width(name) + 6;
		String with = with(this.font, this.searchPlate.x() - 8 - x - 9);
		if (!with.isEmpty()) {
			ZDraw.diamond(graphics, x + 1, y + 4, 2, ZTheme.VIOLET_BRIGHT);
			graphics.text(this.font, with, x + 9, y, ZTheme.TEXT_MUTED, false);
		}
		BenchLayout.Box plate = this.searchPlate;
		boolean seeking = this.search.isFocused() || plate.contains(mouseX, mouseY);
		ZDraw.chamfer(graphics, plate.x(), plate.y(), plate.width(), plate.height(), 3, this.search.isFocused() ? ZTheme.LILAC : seeking ? ZTheme.BORDER_HOT : ZTheme.BORDER_SOFT);
		ZDraw.chamfer(graphics, plate.x() + 1, plate.y() + 1, plate.width() - 2, plate.height() - 2, 2, ZTheme.SURFACE_PREVIEW);
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SEARCH, plate.x() + 4, plate.y() + (plate.height() - 12) / 2, 12, 12, seeking ? -1 : 0xB0FFFFFF);
		this.drawTool(graphics, 0, this.stage.comparing, true, mouseX, mouseY);
		this.drawTool(graphics, 1, false, ConfigStore.canUndo(), mouseX, mouseY);
		this.drawTool(graphics, 2, false, ConfigStore.canRedo(), mouseX, mouseY);
		ZDraw.energyLine(graphics, bar.x(), bar.bottom() + 2, bar.width(), ZTheme.BORDER_SOFT, ZTheme.fade(ZTheme.LILAC, 0.85F), 4.6F);
	}

	/** What comes inside, in as many words as fit after the name: none when not even the short ones do. */
	public static String with(final Font font, final int room) {
		for (String key : new String[] {"bench.with.long", "bench.with"}) {
			String words = Component.translatable(KEY + key).getString();
			if (font.width(words) <= room) {
				return words;
			}
		}
		return "";
	}

	private BenchLayout.Box tool(final int index) {
		return new BenchLayout.Box(this.tools + index * 26, this.layout.bar().y(), 24, this.layout.bar().height());
	}

	/** Compare, undo and redo: an eye, and the arrows of Minecraft's own books. */
	private void drawTool(final GuiGraphicsExtractor graphics, final int index, final boolean chosen, final boolean active, final int mouseX, final int mouseY) {
		BenchLayout.Box box = this.tool(index);
		boolean lit = active && box.contains(mouseX, mouseY);
		ZDraw.chamfer(graphics, box.x(), box.y(), box.width(), box.height(), 3, chosen ? ZTheme.CYAN : lit ? ZTheme.BORDER_HOT : ZTheme.BORDER_SOFT);
		ZDraw.chamfer(graphics, box.x() + 1, box.y() + 1, box.width() - 2, box.height() - 2, 2, lit || chosen ? ZTheme.SURFACE_HOVER : ZTheme.SURFACE);
		int tint = active ? -1 : 0x50FFFFFF;
		if (index == 0) {
			ZScene.VISIBILITY.draw(graphics, box.x() + 5, box.y() + (box.height() - 14) / 2, 14, chosen ? 1.0F : 0.2F);
		} else {
			Identifier arrow = index == 1 ? lit ? BACK_LIT : BACK : lit ? FORWARD_LIT : FORWARD;
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, arrow, box.x() + 3, box.y() + (box.height() - 10) / 2, 18, 10, tint);
		}
		if (box.contains(mouseX, mouseY)) {
			graphics.setTooltipForNextFrame(this.font, Component.translatable(KEY + "bench.tool." + (index == 0 ? "compare" : index == 1 ? "undo" : "redo")), mouseX, mouseY);
		}
	}

	private void drawRail(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float seconds) {
		for (int group = 0; group < this.layout.groups().length; group++) {
			BenchLayout.Box plate = this.layout.group(group);
			if (!plate.empty()) {
				ZDraw.glass(graphics, plate.x(), plate.y(), plate.width(), plate.height(), ZTheme.SURFACE, ZTheme.BORDER_SOFT);
			}
		}
		int icon = Math.min(16, this.layout.cell() - 2);
		for (int index = 0; index < this.parts.size(); index++) {
			BenchPart each = this.parts.get(index);
			BenchLayout.Box cell = this.layout.part(index);
			boolean chosen = this.found == null && each == this.part;
			boolean lit = cell.contains(mouseX, mouseY);
			int slot = each.ordinal();
			this.partLight[slot] = ZMotion.approach(this.partLight[slot], chosen ? 1.0F : lit ? 0.6F : 0.0F, 16.0F, seconds);
			float light = this.partLight[slot];
			if (light > 0.02F) {
				graphics.fill(cell.x() + 1, cell.y() + 1, cell.right() - 1, cell.bottom() - 1, ZTheme.fade(ZTheme.SURFACE_SELECTED, light));
				graphics.fill(cell.x() + 1, cell.y() + 2, cell.x() + 3, cell.bottom() - 2, ZTheme.fade(ZTheme.LILAC_PALE, light));
			}
			int iconX = this.layout.railWords() ? cell.x() + 6 : cell.x() + (cell.width() - icon) / 2 + 1;
			each.icon.draw(graphics, iconX, cell.y() + (cell.height() - icon) / 2, icon, light);
			if (!each.open()) {
				graphics.fill(iconX, cell.y() + (cell.height() - icon) / 2, iconX + icon, cell.y() + (cell.height() + icon) / 2, 0xA0120A20);
			}
			if (this.layout.railWords()) {
				int color = !each.available() || !each.open() ? ZTheme.TEXT_DISABLED : ZTheme.mix(ZTheme.TEXT_MUTED, ZTheme.TEXT, light);
				graphics.text(this.font, BenchRow.cut(this.font, each.title().getString(), cell.width() - icon - 14), iconX + icon + 5,
					cell.y() + (cell.height() - 8) / 2 + 1, color, false);
				if (each.companion != null) {
					// A window of its own opens behind this one.
					int slide = Math.round(2.0F * light);
					graphics.blitSprite(RenderPipelines.GUI_TEXTURED, lit ? FORWARD_LIT : FORWARD, cell.right() - 15 + slide, cell.y() + (cell.height() - 6) / 2, 11, 6);
				}
			} else if (lit) {
				graphics.setTooltipForNextFrame(this.font, each.title(), mouseX, mouseY);
			}
			if (!each.available()) {
				ZDraw.diamond(graphics, iconX + icon - 2, cell.y() + cell.height() / 2 + icon / 2 - 2, 2, ZTheme.CRIMSON_BRIGHT);
			}
		}
	}

	private void drawStage(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float seconds) {
		BenchLayout.Box box = this.layout.stage();
		if (box.empty()) {
			return;
		}
		BenchLayout.Box world = this.found == null ? this.stage.window(this.layout, this.part) : null;
		if (world != null) {
			// A plate with a window in it: the four sides around what shows through.
			graphics.fill(box.x() + 1, box.y() + 1, box.right() - 1, world.y(), ZTheme.SURFACE_PREVIEW);
			graphics.fill(box.x() + 1, world.bottom(), box.right() - 1, box.bottom() - 1, ZTheme.SURFACE_PREVIEW);
			graphics.fill(box.x() + 1, world.y(), world.x(), world.bottom(), ZTheme.SURFACE_PREVIEW);
			graphics.fill(world.right(), world.y(), box.right() - 1, world.bottom(), ZTheme.SURFACE_PREVIEW);
			graphics.outline(box.x(), box.y(), box.width(), box.height(), ZTheme.BORDER_SOFT);
			graphics.outline(world.x() - 1, world.y() - 1, world.width() + 2, world.height() + 2, ZTheme.BORDER);
		} else {
			ZDraw.glass(graphics, box.x(), box.y(), box.width(), box.height(), ZTheme.SURFACE_PREVIEW, ZTheme.BORDER_SOFT);
		}
		this.stage.draw(graphics, this.font, this.layout, this.part, mouseX, mouseY, seconds);
		this.drawCaption(graphics, this.stage.caption(this.part, mouseX, mouseY).getString(), seconds);
		this.drawTargets(graphics, mouseX, mouseY);
	}

	/** The words under the picture. They keep to the side the cat is not on, and take a second line when nothing is under them. */
	private void drawCaption(final GuiGraphicsExtractor graphics, final String words, final float seconds) {
		BenchLayout.Box caption = this.layout.caption();
		BenchLayout.Box said = this.callout(System.nanoTime());
		if (said != null && said.bottom() > caption.y()) {
			// The explanation is there: two texts in one place would be neither.
			return;
		}
		int[] cat = this.mascotFloor() == null ? null : ZMascot.standing();
		int clear = cat == null || cat[2] >= this.layout.stage().bottom() ? 0 : cat[1] - cat[0] + 6;
		boolean left = cat != null && (cat[0] + cat[1]) / 2 < caption.x() + caption.width() / 2;
		this.captionSide = ZMotion.approach(this.captionSide, left ? 1.0F : 0.0F, 9.0F, seconds);
		int room = Math.max(10, caption.width() - clear);
		boolean alone = !this.choosesTarget() && this.part != BenchPart.COLOURS;
		int most = alone ? 1 + Math.max(0, this.layout.targets().height() - 2) / 10 : 1;
		if (!words.equals(this.captionWords) || room != this.captionRoom) {
			this.captionWords = words;
			this.captionRoom = room;
			this.captionLines = this.font.split(Component.literal(words), room);
			if (this.captionLines.size() > most) {
				BenchRow.tight(words, room);
				this.captionLines = most == 1 ? this.font.split(Component.literal(BenchRow.cut(this.font, words, room)), room + 8) : this.captionLines.subList(0, most);
			}
		}
		int x = caption.x() + Math.round(clear * this.captionSide);
		for (int index = 0; index < this.captionLines.size(); index++) {
			FormattedCharSequence line = this.captionLines.get(index);
			graphics.text(this.font, line, x + (room - this.font.width(line)) / 2, caption.y() + 3 + index * 10, index == 0 && this.captionLines.size() > 1 ? ZTheme.TEXT : ZTheme.TEXT_MUTED, false);
		}
	}

	private boolean choosesTarget() {
		return this.part == BenchPart.POINTER || this.part == BenchPart.SIZE;
	}

	private BenchLayout.Box target(final int index) {
		BenchLayout.Box row = this.layout.targets();
		int size = row.height();
		int count = CursorTarget.values().length;
		int gap = Math.max(1, Math.min(4, (row.width() - size * count) / count));
		int left = row.x() + Math.max(0, (row.width() - (size + gap) * count + gap) / 2);
		return new BenchLayout.Box(left + index * (size + gap), row.y(), size, size);
	}

	/** Under the inventory: which one is on the bench. */
	private void drawTargets(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY) {
		BenchLayout.Box row = this.layout.targets();
		if (this.choosesTarget()) {
			ZScene[] scenes = {ZScene.INVENTORY, ZScene.CHEST, ZScene.CHEST, ZScene.SHULKER, ZScene.ENDER_CHEST, ZScene.BARREL};
			for (int index = 0; index < scenes.length; index++) {
				CursorTarget each = CursorTarget.values()[index];
				BenchLayout.Box box = this.target(index);
				boolean chosen = this.stage.target == each;
				boolean lit = box.contains(mouseX, mouseY);
				ZDraw.chamfer(graphics, box.x(), box.y(), box.width(), box.height(), 3, chosen ? ZTheme.LILAC : lit ? ZTheme.BORDER_HOT : ZTheme.BORDER_SOFT);
				ZDraw.chamfer(graphics, box.x() + 1, box.y() + 1, box.width() - 2, box.height() - 2, 2, chosen ? ZTheme.SURFACE_SELECTED : ZTheme.SURFACE);
				int icon = Math.min(16, box.width() - 4);
				scenes[index].draw(graphics, box.x() + (box.width() - icon) / 2, box.y() + (box.height() - icon) / 2, icon, chosen ? 0.6F : lit ? 0.4F : 0.0F);
				if (each == CursorTarget.CHEST_DOUBLE) {
					graphics.text(this.font, "2", box.right() - 7, box.bottom() - 9, ZTheme.TEXT, true);
				}
				if (lit) {
					graphics.setTooltipForNextFrame(this.font, Component.translatable(each.translationKey()), mouseX, mouseY);
				}
			}
		} else if (this.part == BenchPart.COLOURS) {
			String name = BenchRow.cut(this.font, Component.translatable(this.stage.surface().translationKey()).getString(), row.width() - 60);
			graphics.text(this.font, name, row.x() + (row.width() - this.font.width(name)) / 2, row.y() + (row.height() - 8) / 2 + 1, ZTheme.TEXT, false);
			for (int side = 0; side < 2; side++) {
				BenchLayout.Box box = this.surfaceArrow(side);
				boolean lit = box.contains(mouseX, mouseY);
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, side == 0 ? lit ? BACK_LIT : BACK : lit ? FORWARD_LIT : FORWARD, box.x() + 1, box.y() + (box.height() - 10) / 2, 18, 10);
			}
		}
	}

	private BenchLayout.Box surfaceArrow(final int side) {
		BenchLayout.Box row = this.layout.targets();
		return new BenchLayout.Box(side == 0 ? row.x() : row.right() - 20, row.y(), 20, row.height());
	}

	private void drawOptions(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float seconds) {
		BenchLayout.Box panel = this.layout.options();
		BenchLayout.Box list = this.layout.list();
		ZDraw.glass(graphics, panel.x(), panel.y(), panel.width(), panel.height(), ZTheme.SURFACE, ZTheme.BORDER_SOFT);
		Component title = this.found == null ? this.part.title() : Component.translatable(KEY + "bench.found", this.found.stream().filter(row -> !(row instanceof BenchRow.Heading)).count());
		int words = panel.x() + 8;
		if (this.found == null) {
			if (this.flightAt == 0L || System.nanoTime() - this.flightAt >= FLIGHT_NANOS) {
				this.part.icon.draw(graphics, words - 2, panel.y() + 3, 12, 0.4F);
			}
			words += 13;
		}
		graphics.text(this.font, title, words, panel.y() + 6, ZTheme.LILAC_PALE, true);
		boolean changed = this.found == null && this.anyModified();
		if (this.found == null && this.part == BenchPart.SPEED) {
			this.drawAddOn(graphics, words + this.font.width(title) + 8, panel.y() + 5, (changed ? this.resetBox().x() : panel.right()) - 6);
		}
		if (changed) {
			BenchLayout.Box reset = this.resetBox();
			BenchRow.chip(graphics, this.font, Component.translatable(KEY + "reset").getString(), reset.x(), reset.y(), reset.width(), reset.height(), false, reset.contains(mouseX, mouseY));
		}
		graphics.fill(panel.x() + 6, panel.y() + 17, panel.right() - 6, panel.y() + 18, ZTheme.BORDER_SOFT);

		boolean inList = list.contains(mouseX, mouseY) && this.held == null;
		BenchRow under = null;
		int y = list.y() + 2 - this.scroll.roundedPosition();
		graphics.enableScissor(list.x(), list.y(), list.right(), list.bottom());
		for (BenchRow row : this.listed()) {
			int width = this.rowWidth(row);
			int full = this.heightOf(row);
			int height = Math.round(full * openOf(row));
			boolean lit = inList && mouseY >= y && mouseY < y + height && !(row instanceof BenchRow.Note) && !(row instanceof BenchRow.Title);
			row.animate(lit || row == this.held || row == this.focused, this.wordy, seconds);
			full = this.heightOf(row);
			height = Math.round(full * row.open);
			if (height > 0 && y + height > list.y() && y < list.bottom()) {
				int x = list.x() + PAD + row.indent();
				if (height < full) {
					graphics.enableScissor(list.x(), Math.max(list.y(), y), list.right(), Math.min(list.bottom(), y + height));
				}
				this.drawRowGround(graphics, row, list, x, y, height);
				row.draw(graphics, this.font, x, y, width, lit ? mouseX - x : -1000, lit ? mouseY - y : -1000);
				if (row.told > 0.05F) {
					this.drawWords(graphics, row, x, y + row.height(this.font, width), width);
				}
				if (height < full) {
					graphics.disableScissor();
				}
			}
			if (lit) {
				under = row;
			}
			y += height;
		}
		graphics.disableScissor();
		this.drawFoot(graphics, seconds);
		if (this.listed().isEmpty()) {
			graphics.textWithWordWrap(this.font, Component.translatable(KEY + "bench.found.none"), list.x() + 8, list.y() + 8, list.width() - 16, ZTheme.TEXT_MUTED);
		}
		this.measure();
		ZDraw.scrollbar(graphics, list.right() - 3, list.y() + 2, list.height() - 4, this.scroll.roundedPosition(), Math.max(0, this.contentHeight + 4 - list.height()));
		if (under != this.over) {
			this.over = under;
			this.overSince = System.nanoTime();
		}
	}

	/** Whose page this is: Herzium's mark and name beside the title, or the mark alone when there is no more room. */
	private void drawAddOn(final GuiGraphicsExtractor graphics, final int x, final int y, final int limit) {
		Identifier icon = ModIconLoader.iconFor(ModIconLoader.HERZIUM, 10);
		if (icon == null || x + 10 > limit) {
			return;
		}
		graphics.blit(RenderPipelines.GUI_TEXTURED, icon, x, y, 0.0F, 0.0F, 10, 10, 10, 10);
		if (x + 14 + this.font.width("Herzium") <= limit) {
			graphics.text(this.font, "Herzium", x + 14, y + 1, ZTheme.TEXT_MUTED, false);
		}
	}

	private int footWidth() {
		return this.layout.list().width() - 14;
	}

	/** At the foot of the panel: what the option under the hand does, always in the same place. */
	private void drawFoot(final GuiGraphicsExtractor graphics, final float seconds) {
		BenchRow next = this.lookedAt();
		boolean speaks = this.foot > 0 && next != null && !next.words(this.font, this.footWidth()).isEmpty();
		if (speaks && next != this.footRow) {
			this.footRow = next;
			this.footLight = Math.min(this.footLight, 0.35F);
		}
		this.footLight = ZMotion.approach(this.footLight, speaks ? 1.0F : 0.0F, speaks ? 18.0F : 7.0F, seconds);
		if (this.foot == 0 || this.footRow == null || this.footLight < 0.03F) {
			return;
		}
		BenchLayout.Box list = this.layout.list();
		int y = list.bottom() - this.foot;
		int x = list.x() + 5;
		graphics.fill(x, y, x + Math.round((list.width() - 12) * this.footLight), y + 1, ZTheme.fade(ZTheme.BORDER, this.footLight));
		int room = this.footWidth();
		int name = x;
		if (this.footRow.scene() != null) {
			this.footRow.scene().draw(graphics, x, y + 4, 12, this.footLight);
			name += 16;
		}
		graphics.text(this.font, BenchRow.cut(this.font, this.footRow.name().getString(), room - (name - x)), name, y + 6, ZTheme.fade(ZTheme.LILAC, this.footLight), false);
		int line = y + 17;
		for (FormattedCharSequence words : this.footRow.words(this.font, room)) {
			graphics.text(this.font, words, x, line, ZTheme.fade(ZTheme.TEXT, this.footLight), false);
			line += 10;
		}
	}

	private void drawWords(final GuiGraphicsExtractor graphics, final BenchRow row, final int x, final int y, final int width) {
		int color = ZTheme.fade(ZTheme.mix(0xFF8E7DA3, ZTheme.TEXT_MUTED, row.light), row.told);
		int line = y - 2;
		for (FormattedCharSequence words : row.words(this.font, width - 4)) {
			graphics.text(this.font, words, x, line, color, false);
			line += 9;
		}
	}

	/** Under a row: its light, the flash that says "here", the branch from its parent and the rune of a change. */
	private void drawRowGround(final GuiGraphicsExtractor graphics, final BenchRow row, final BenchLayout.Box list, final int x, final int y, final int height) {
		if (row.light > 0.02F && !(row instanceof BenchRow.Heading)) {
			graphics.fill(list.x() + 1, y, list.right() - 5, y + height, ZTheme.fade(ZTheme.SURFACE_HOVER, row.light * 0.55F));
		}
		if (row == this.flashed) {
			float left = 1.0F - ZMotion.progress(this.flashedAt, FLASH_NANOS);
			if (left > 0.0F) {
				graphics.fill(list.x() + 1, y, list.right() - 5, y + height, ZTheme.alpha(ZTheme.CYAN, Math.round(70 * left)));
				graphics.fill(list.x() + 1, y, list.x() + 3, y + height, ZTheme.alpha(ZTheme.CYAN, Math.round(255 * left)));
			} else {
				this.flashed = null;
			}
		}
		if (row.depth > 0) {
			graphics.fill(x - 6, y, x - 5, y + Math.min(height, 11), ZTheme.BORDER_SOFT);
			graphics.fill(x - 6, y + 10, x - 2, y + 11, ZTheme.BORDER_SOFT);
		}
		if (row == this.focused) {
			graphics.fill(list.x() + 1, y + 2, list.x() + 2, y + height - 2, ZTheme.TEXT);
		}
		if (row.modified()) {
			ZDraw.diamond(graphics, list.x() + 5, y + 10, row.light > 0.4F ? 3 : 2, row.light > 0.4F ? ZTheme.LILAC_PALE : ZTheme.VIOLET_BRIGHT);
		}
	}

	private BenchLayout.Box resetBox() {
		BenchLayout.Box panel = this.layout.options();
		int width = this.font.width(Component.translatable(KEY + "reset")) + 12;
		return new BenchLayout.Box(panel.right() - width - 6, panel.y() + 3, width, 13);
	}

	private boolean anyModified() {
		for (BenchRow row : this.rowsOf(this.part)) {
			if (row.modified()) {
				return true;
			}
		}
		return false;
	}

	/** Whether the option under the pointer has something to say beside it. */
	private boolean says(final @Nullable BenchRow row, final long now) {
		return row != null && this.held == null && now - this.overSince >= CALLOUT_NANOS && (this.foot <= 0 && row.told <= 0.0F || this.wordsHeight(row) <= 0) && row.explanation() != null;
	}

	/** Where its explanation goes: beside it and over the inventory, under what the table is acting out, and never over another option. */
	private BenchLayout.@Nullable Box callout(final long now) {
		BenchRow row = this.over;
		int width = Math.min(236, this.layout.options().x() - 12);
		if (width < 90 || !this.says(row, now)) {
			return null;
		}
		int height = this.font.split(row.explanation(), width - 16).size() * 10 + 11;
		int highest = this.part == BenchPart.SPEED && this.found == null ? Math.max(4, this.stage.recipe.actedBottom() + 5) : 4;
		int y = Math.min(Math.max(this.yOf(row) - 4, highest), Math.max(4, this.height - height - 4));
		return new BenchLayout.Box(this.layout.options().x() - 7 - width, y, width, height);
	}

	private void drawCallout(final GuiGraphicsExtractor graphics, final long now) {
		BenchRow row = this.over;
		if (!this.says(row, now)) {
			return;
		}
		Component words = row.explanation();
		BenchLayout.Box box = this.callout(now);
		if (box == null) {
			graphics.setTooltipForNextFrame(this.font.split(words, Math.max(80, this.width - 40)), this.width / 2, this.height / 2);
			return;
		}
		float t = ZMotion.easeOutCubic(Math.min(1.0F, (now - this.overSince - CALLOUT_NANOS) / 1.3e8F));
		List<FormattedCharSequence> lines = this.font.split(words, box.width() - 16);
		int x = box.x() + Math.round(8 * (1.0F - t));
		graphics.nextStratum();
		ZDraw.glass(graphics, x, box.y(), box.width(), box.height(), 0xF6140A22, ZTheme.fade(ZTheme.LILAC, 0.4F + 0.6F * t));
		int tip = Mth.clamp(this.yOf(row) + 9, box.y() + 5, box.bottom() - 6);
		for (int step = 0; step < 5; step++) {
			graphics.fill(x + box.width() + step, tip - 4 + step, x + box.width() + step + 1, tip + 5 - step, step == 0 ? 0xF6140A22 : ZTheme.LILAC);
		}
		for (int line = 0; line < lines.size(); line++) {
			graphics.text(this.font, lines.get(line), x + 8, box.y() + 6 + line * 10, ZTheme.fade(ZTheme.TEXT, 0.3F + 0.7F * t), false);
		}
	}

	private int yOf(final BenchRow wanted) {
		int y = this.layout.list().y() + 2 - this.scroll.roundedPosition();
		for (BenchRow row : this.listed()) {
			if (row == wanted) {
				return y;
			}
			y += Math.round(this.heightOf(row) * openOf(row));
		}
		return y;
	}

	/** The icon of the part just chosen flies from the rail to the head of its options. */
	private void drawFlight(final GuiGraphicsExtractor graphics, final long now) {
		if (this.flightAt == 0L || now - this.flightAt >= FLIGHT_NANOS || this.found != null) {
			return;
		}
		if (ZMotion.reduced()) {
			this.flightAt = 0L;
			return;
		}
		float t = (now - this.flightAt) / (float) FLIGHT_NANOS;
		float along = ZMotion.smoothstep(t);
		BenchLayout.Box panel = this.layout.options();
		int size = Math.round(16 + 10 * (float) Math.sin(t * Math.PI) - 4 * along);
		float x = Mth.lerp(along, this.flightX, panel.x() + 6);
		float y = Mth.lerp(along, this.flightY - size / 2.0F, panel.y() + 3) - (float) Math.sin(t * Math.PI) * Math.min(46, this.height / 6);
		graphics.nextStratum();
		this.part.icon.draw(graphics, Math.round(x), Math.round(y), size, 1.0F);
	}

	/** From one part to another: slots cover the options and the inventory, and turn over in a wave. */
	private void drawTurn(final GuiGraphicsExtractor graphics, final long now) {
		if (this.turnedAt == 0L || now - this.turnedAt >= TURN_NANOS || ZMotion.reduced()) {
			return;
		}
		graphics.nextStratum();
		BenchLayout.Box stage = this.layout.stage();
		BenchLayout.Box options = this.layout.options();
		if (!stage.empty()) {
			wave(graphics, stage.x() + 3, stage.y() + 3, stage.width() - 6, stage.height() - 6, (now - this.turnedAt) / 1.0e6F, 7.0F, 130.0F);
		}
		wave(graphics, options.x() + 3, options.y() + 19, options.width() - 6, options.height() - 22, (now - this.turnedAt) / 1.0e6F, 7.0F, 130.0F);
	}

	private void drawEntrance(final GuiGraphicsExtractor graphics, final long now) {
		if (!this.raising || now - this.openedAt >= ENTRANCE_NANOS || ZMotion.reduced()) {
			return;
		}
		graphics.nextStratum();
		wave(graphics, 0, 0, this.width, this.height, (now - this.openedAt) / 1.0e6F, 7.5F, 170.0F);
	}

	/** Slots over an area, each closing on its own centre a little after the one before it, from corner to corner. */
	private static void wave(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height, final float millis, final float delay, final float close) {
		int columns = (width + 17) / 18;
		int rows = (height + 17) / 18;
		for (int row = 0; row < rows; row++) {
			for (int column = 0; column < columns; column++) {
				float t = (millis - (row + column) * delay) / close;
				if (t >= 1.0F) {
					continue;
				}
				int size = t <= 0.0F ? 18 : Math.round(18.0F * (1.0F - ZMotion.smoothstep(t)));
				if (size <= 0) {
					continue;
				}
				int left = x + column * 18 + (18 - size) / 2;
				int top = y + row * 18 + (18 - size) / 2;
				int right = Math.min(x + width, left + size);
				int bottom = Math.min(y + height, top + size);
				if (right <= left || bottom <= top) {
					continue;
				}
				graphics.fill(left, top, right, bottom, 0xFF05030A);
				if (right - left > 2 && bottom - top > 2) {
					graphics.fill(left + 1, top + 1, right - 1, bottom - 1, t > 0.0F && t < 0.35F ? 0xFF7C3AED : 0xFF1A0E2C);
				}
			}
		}
	}

	private void drawSaid(final GuiGraphicsExtractor graphics, final long now) {
		long age = now - this.saidAt;
		if (this.saidAt == 0L || age > 4_000_000_000L || this.said.getString().isEmpty()) {
			return;
		}
		float fade = Math.min(1.0F, Math.min(age / 1.5e8F, (4_000_000_000L - age) / 4.0e8F));
		int width = Math.min(this.width - 20, this.font.width(this.said) + 20);
		int x = (this.width - width) / 2;
		int y = this.height - 26 + Math.round(8 * (1.0F - fade));
		graphics.nextStratum();
		ZDraw.glass(graphics, x, y, width, 18, ZTheme.fade(0xF61C0F30, fade), ZTheme.fade(ZTheme.LILAC, fade));
		graphics.centeredText(this.font, BenchRow.cut(this.font, this.said.getString(), width - 12), this.width / 2, y + 5, ZTheme.fade(ZTheme.TEXT, Math.max(0.05F, fade)));
	}

	private BenchLayout.Box questionBox(final Question asked) {
		int width = Math.min(280, this.width - 24);
		int lines = this.font.split(Component.translatable(KEY + asked.key() + ".warning.description"), width - 24).size();
		int height = 34 + lines * 10 + 34;
		return new BenchLayout.Box((this.width - width) / 2, Math.max(4, (this.height - height) / 2), width, height);
	}

	private BenchLayout.Box answerBox(final BenchLayout.Box box, final boolean yes) {
		int width = (box.width() - 30) / 2;
		return new BenchLayout.Box(yes ? box.x() + 10 : box.right() - 10 - width, box.bottom() - 28, width, 18);
	}

	private void drawQuestion(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final long now) {
		Question asked = this.question;
		if (asked == null) {
			return;
		}
		float t = ZMotion.easeOutCubic(ZMotion.reduced() ? 1.0F : Math.min(1.0F, (now - asked.askedAt()) / 1.6e8F));
		graphics.nextStratum();
		graphics.fill(0, 0, this.width, this.height, ZTheme.alpha(0x05030A, Math.round(190 * t)));
		BenchLayout.Box box = this.questionBox(asked);
		int rise = Math.round(8 * (1.0F - t));
		ZDraw.glass(graphics, box.x(), box.y() + rise, box.width(), box.height(), 0xFA160A1E, ZTheme.fade(ZTheme.CRIMSON_BRIGHT, t));
		ZScene.WARNING.draw(graphics, box.x() + 10, box.y() + 8 + rise, 16, 0.6F);
		graphics.text(this.font, Component.translatable(KEY + asked.key() + ".warning.title"), box.x() + 32, box.y() + 12 + rise, ZTheme.TEXT, false);
		int line = box.y() + 30 + rise;
		for (FormattedCharSequence words : this.font.split(Component.translatable(KEY + asked.key() + ".warning.description"), box.width() - 24)) {
			graphics.text(this.font, words, box.x() + 12, line, ZTheme.TEXT_MUTED, false);
			line += 10;
		}
		for (int side = 0; side < 2; side++) {
			BenchLayout.Box button = this.answerBox(box, side == 0);
			boolean lit = button.contains(mouseX, mouseY);
			int border = side == 0 ? lit ? 0xFFFF9DB0 : ZTheme.CRIMSON_BRIGHT : lit ? ZTheme.LILAC : ZTheme.BORDER;
			ZDraw.chamfer(graphics, button.x(), button.y() + rise, button.width(), button.height(), 3, border);
			ZDraw.chamfer(graphics, button.x() + 1, button.y() + 1 + rise, button.width() - 2, button.height() - 2, 2, side == 0 ? lit ? 0xFF7A1531 : 0xFF4A0E20 : lit ? ZTheme.SURFACE_HOVER : ZTheme.SURFACE);
			Component word = Component.translatable(side == 0 ? KEY + asked.key() + ".warning." + asked.yes() : "gui.cancel");
			graphics.centeredText(this.font, BenchRow.cut(this.font, word.getString(), button.width() - 6), button.x() + button.width() / 2, button.y() + 5 + rise, ZTheme.TEXT);
		}
	}

	// ---- the hand --------------------------------------------------------------------

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (this.question == null && this.timesKeys() && this.timeKey(mapping -> mapping.matchesMouse(event), -1 - event.button())) {
			return true;
		}
		double x = event.x();
		double y = event.y();
		if (this.question != null) {
			BenchLayout.Box box = this.questionBox(this.question);
			if (this.answerBox(box, true).contains(x, y) || this.answerBox(box, false).contains(x, y)) {
				this.click();
				this.answer(this.answerBox(box, true).contains(x, y));
			}
			return true;
		}
		if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
			return super.mouseClicked(event, doubleClick);
		}
		if (super.mouseClicked(event, doubleClick)) {
			this.let(null);
			return true;
		}
		if (this.searchPlate.contains(x, y)) {
			this.setFocused(this.search);
			return true;
		}
		this.setFocused(null);
		for (int index = 0; index < 3; index++) {
			if (this.tool(index).contains(x, y)) {
				this.useTool(index);
				return true;
			}
		}
		for (int index = 0; index < this.parts.size(); index++) {
			if (this.layout.part(index).contains(x, y)) {
				this.click();
				this.open(this.parts.get(index), null);
				return true;
			}
		}
		if (this.layout.options().contains(x, y)) {
			this.pressOptions(x, y);
			return true;
		}
		this.let(null);
		if (this.pressTargets(x, y)) {
			this.click();
			return true;
		}
		if (this.stage.press(this.part, x, y)) {
			if (this.part == BenchPart.SPEED) {
				this.click();
			}
			return true;
		}
		return false;
	}

	private void useTool(final int index) {
		if (index == 0) {
			this.stage.comparing = true;
			return;
		}
		if (index == 1 ? ConfigStore.undo() : ConfigStore.redo()) {
			this.click();
			this.reload();
		}
	}

	private boolean pressTargets(final double x, final double y) {
		if (this.layout.stage().empty()) {
			return false;
		}
		if (this.choosesTarget()) {
			for (int index = 0; index < CursorTarget.values().length; index++) {
				if (this.target(index).contains(x, y)) {
					this.stage.target = CursorTarget.values()[index];
					return true;
				}
			}
		} else if (this.part == BenchPart.COLOURS) {
			for (int side = 0; side < 2; side++) {
				if (this.surfaceArrow(side).contains(x, y)) {
					this.stage.turnSurface(side == 0 ? -1 : 1);
					return true;
				}
			}
		}
		return false;
	}

	private void pressOptions(final double x, final double y) {
		if (this.found == null && this.anyModified() && this.resetBox().contains(x, y)) {
			this.click();
			InventoryTweaksConfig before = this.working;
			for (BenchRow row : this.rowsOf(this.part)) {
				if (row.modified()) {
					row.reset();
				}
			}
			if (before != this.working) {
				this.say(KEY + "bench.reset_done");
			}
			return;
		}
		BenchLayout.Box list = this.layout.list();
		if (!list.contains(x, y)) {
			return;
		}
		int top = list.y() + 2 - this.scroll.roundedPosition();
		for (BenchRow row : this.listed()) {
			int height = Math.round(this.heightOf(row) * openOf(row));
			if (y >= top && y < top + height && row.shown()) {
				int left = list.x() + PAD + row.indent();
				if (x < list.x() + PAD - 1 && row.modified()) {
					this.click();
					row.reset();
					return;
				}
				this.let(row);
				if (y - top >= row.height(this.font, this.rowWidth(row)) && !(row instanceof BenchRow.Toggle)) {
					return; // on its explanation: a slider or a colour only answers on itself
				}
				if (row.press(x - left, y - top, this.rowWidth(row))) {
					this.click();
					this.held = row;
				}
				return;
			}
			top += height;
		}
	}

	private void click() {
		net.minecraft.client.gui.components.AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
	}

	@Override
	public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
		if (this.held != null) {
			int left = this.layout.list().x() + PAD + this.held.indent();
			this.held.drag(event.x() - left, event.y() - this.yOf(this.held), this.rowWidth(this.held));
			return true;
		}
		this.stage.drag(event.x(), event.y());
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(final MouseButtonEvent event) {
		this.stage.comparing = false;
		this.heldKeys.remove(-1 - event.button());
		this.stage.release(event.x(), event.y());
		if (this.held != null) {
			BenchRow row = this.held;
			this.held = null;
			row.release();
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
		if (this.question != null) {
			return true;
		}
		if (this.layout.options().contains(x, y)) {
			this.scroll.scroll(scrollY, 26.0);
			return true;
		}
		if (this.layout.stage().contains(x, y) && scrollY != 0.0) {
			if (this.part == BenchPart.COLOURS) {
				this.stage.turnSurface(scrollY > 0.0 ? -1 : 1);
				return true;
			}
			if (this.choosesTarget()) {
				CursorTarget[] all = CursorTarget.values();
				this.stage.target = all[Math.floorMod(this.stage.target.ordinal() + (scrollY > 0.0 ? -1 : 1), all.length)];
				return true;
			}
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	// ---- the keyboard ------------------------------------------------------------------

	@Override
	public boolean keyPressed(final KeyEvent event) {
		if (this.waitingForKey) {
			this.waitingForKey = false;
			if (!event.isEscape()) {
				ConfigMenuKeyBinding.assign(this.minecraft, InputConstants.getKey(event));
				this.say(KEY + "advanced.keybind.saved");
			}
			return true;
		}
		if (this.question != null) {
			if (event.isEscape() || event.key() == InputConstants.KEY_RETURN) {
				this.answer(!event.isEscape());
			}
			return true;
		}
		if (this.focused != null && this.focused.key(event)) {
			return true;
		}
		if (this.timesKeys() && this.timeKey(mapping -> mapping.matches(event), event.key())) {
			this.swallowLetter = true;
			return true;
		}
		if (event.isEscape()) {
			if (!this.looked.isEmpty()) {
				this.search.setValue("");
				this.setFocused(null);
				return true;
			}
			this.onClose();
			return true;
		}
		if (event.hasControlDown() && (event.key() == InputConstants.KEY_Z || event.key() == InputConstants.KEY_Y)) {
			this.useTool(event.key() == InputConstants.KEY_Z && !event.hasShiftDown() ? 1 : 2);
			return true;
		}
		boolean typing = this.search.isFocused();
		switch (event.key()) {
			case InputConstants.KEY_DOWN -> this.walk(1);
			case InputConstants.KEY_UP -> this.walk(-1);
			case InputConstants.KEY_TAB -> this.nextPart(event.hasShiftDown() ? -1 : 1);
			case InputConstants.KEY_LEFT, InputConstants.KEY_RIGHT -> {
				if (typing || this.focused == null || !this.focused.step(event.key() == InputConstants.KEY_LEFT ? -1 : 1)) {
					return super.keyPressed(event);
				}
			}
			case InputConstants.KEY_RETURN, InputConstants.KEY_SPACE -> {
				if (typing && event.key() == InputConstants.KEY_SPACE || this.focused == null || !this.focused.activate()) {
					return super.keyPressed(event);
				}
				this.click();
			}
			default -> {
				return super.keyPressed(event);
			}
		}
		return true;
	}

	/** On the crafting table the hotbar keys are timed, and only there: anywhere else a number is something to look for. */
	private boolean timesKeys() {
		return this.part == BenchPart.SPEED && this.found == null && !this.search.isFocused();
	}

	/** Times a press of a hotbar key; a key held down is one press, however often the keyboard repeats it. */
	private boolean timeKey(final java.util.function.Predicate<KeyMapping> pressed, final int id) {
		for (int slot = 0; slot < this.minecraft.options.keyHotbarSlots.length; slot++) {
			if (pressed.test(this.minecraft.options.keyHotbarSlots[slot])) {
				if (this.heldKeys.add(id)) {
					this.stage.recipe.wait.press(slot, System.nanoTime());
				}
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean keyReleased(final KeyEvent event) {
		this.heldKeys.remove(event.key());
		return super.keyReleased(event);
	}

	@Override
	public void tick() {
		super.tick();
		this.stage.recipe.wait.ticked(System.nanoTime());
	}

	/** Letters typed anywhere go to the search, unless a row is waiting for them. */
	@Override
	public boolean charTyped(final CharacterEvent event) {
		if (this.swallowLetter) {
			this.swallowLetter = false;
			return true;
		}
		if (this.question != null) {
			return true;
		}
		if (this.focused != null && this.focused.typed(event.codepointAsString())) {
			return true;
		}
		if (!this.search.isFocused() && !event.codepointAsString().isBlank()) {
			this.setFocused(this.search);
		}
		return super.charTyped(event);
	}

	private void walk(final int direction) {
		List<BenchRow> all = this.listed().stream().filter(row -> row.shown() && !(row instanceof BenchRow.Note) && !(row instanceof BenchRow.Heading) && !(row instanceof BenchRow.Title)).toList();
		if (all.isEmpty()) {
			return;
		}
		int now = this.focused == null ? (direction > 0 ? -1 : all.size()) : all.indexOf(this.focused);
		BenchRow next = all.get(Mth.clamp(now + direction, 0, all.size() - 1));
		this.setFocused(null);
		this.let(next);
		int y = this.yOf(next) - this.layout.list().y();
		int height = this.heightOf(next);
		if (y < 0) {
			this.scroll.scroll(1.0, 6.0 - y);
		} else if (y + height > this.layout.list().height()) {
			this.scroll.scroll(-1.0, y + height - this.layout.list().height() + 6.0);
		}
		this.triggerImmediateNarration(false);
	}

	private void nextPart(final int direction) {
		int index = this.parts.indexOf(this.part);
		BenchPart next;
		do {
			index = Math.floorMod(index + direction, this.parts.size());
			next = this.parts.get(index);
		} while (next == BenchPart.KOHS || next.companion != null || !next.open());
		this.open(next, null);
	}

	@Override
	public Component getNarrationMessage() {
		if (this.focused == null) {
			return Component.empty().append(super.getNarrationMessage()).append(". ").append(this.part.title());
		}
		return Component.empty().append(this.focused.name()).append(": ").append(this.focused.state());
	}

	// ---- the rest -------------------------------------------------------------------------

	/** The cat walks along the foot of the stage, clear of the buttons there. */
	@Override
	public int[] mascotFloor() {
		BenchLayout.Box box = this.layout.stage();
		if (box.empty() || this.choosesTarget() || this.part == BenchPart.COLOURS) {
			return null;
		}
		return new int[] {box.bottom() - 2, box.x() + 4, box.right() - 4};
	}

	@Override
	public void onClose() {
		if (this.held != null) {
			this.held.release();
			this.held = null;
		}
		if (!this.working.sameValues(ConfigStore.get())) {
			ConfigStore.replaceAndSave(this.working);
			InventoryTextureManager.invalidateConfiguration();
		}
		this.minecraft.setScreen(this.parent);
	}

	/** Coming back from another window of the mod: it may have changed the settings. */
	@Override
	public void added() {
		super.added();
		this.reload();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}
}
