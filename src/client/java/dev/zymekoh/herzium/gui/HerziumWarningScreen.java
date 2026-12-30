package dev.zymekoh.herzium.gui;

import dev.zymekoh.herzium.compat.ExternalInputCompatibility;
import dev.zymekoh.herzium.config.HerziumConfig;
import dev.zymekoh.kohsinventorytweaks.integration.SettingsDoor;
import dev.zymekoh.kohsinventorytweaks.screen.BenchScreen;
import dev.zymekoh.kohsinventorytweaks.screen.GlassButton;
import dev.zymekoh.kohsinventorytweaks.screen.IngredientShelf;
import dev.zymekoh.kohsinventorytweaks.ui.ZBackdrop;
import dev.zymekoh.kohsinventorytweaks.ui.ZDraw;
import dev.zymekoh.kohsinventorytweaks.ui.ZTheme;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/**
 * The first thing the mod says, once: that Herzium is inside, what it is made of, what it changes and which mods it
 * met. It wears the settings' dress, because the settings are one touch away from it.
 *
 * <p>Its buttons arrive late on purpose: the same press that started the game must not dismiss it.</p>
 */
public final class HerziumWarningScreen extends Screen {
    private static final Component TITLE = Component.translatable("herzium.warning.title");
    private static final int TIP_COUNT = 7;
    private static final long BUTTON_DELAY_MS = 1_600L;
    private static final long TIP_PERIOD_MS = 4_200L;
    private static final long TIP_FADE_MS = 420L;

    private final Runnable continuation;
    private final ZBackdrop backdrop = new ZBackdrop();
    private final IngredientShelf shelf = new IngredientShelf();
    private final List<Notice> notices = new ArrayList<>();
    private final long openedAtMillis = System.nanoTime() / 1_000_000L;

    private List<FormattedCharSequence> message = List.of();
    /** The tip under the panel, in as many lines as this window needs. */
    private List<FormattedCharSequence> tip = List.of();
    private int tipIndex = -1;
    private GlassButton accept;
    private GlassButton settings;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private boolean shelved;
    private boolean completed;

    public HerziumWarningScreen(Runnable continuation) {
        super(TITLE);
        this.continuation = continuation;
    }

    @Override
    protected void init() {
        this.panelWidth = Mth.clamp(Math.round(this.width * 0.66F), Math.min(250, this.width - 12), 470);
        int room = this.panelWidth - 28;
        this.message = this.font.split(Component.translatable("herzium.warning.message"), room);
        this.tipIndex = -1;
        meetOthers();
        int notes = 0;
        for (Notice notice : this.notices) {
            notes += noticeHeight(notice, room);
        }
        int text = this.message.size() * 10;
        int bare = 28 + text + 10 + notes + 30;
        this.shelved = bare + 34 <= this.height - 30;
        this.panelHeight = Math.min(this.height - 8, bare + (this.shelved ? 34 : 0));
        this.panelX = (this.width - this.panelWidth) / 2;
        this.panelY = Math.max(4, (this.height - this.panelHeight) / 2 - (this.height > 230 ? 8 : 0));

        int each = Math.min(150, (this.panelWidth - 34) / 2);
        int y = this.panelY + this.panelHeight - 27;
        this.settings = addRenderableWidget(new GlassButton(this.width / 2 - each - 3, y, each, 20,
                Component.translatable("herzium.warning.settings"), pressed -> this.minecraft.setScreen(SettingsDoor.open(this)), GlassButton.Variant.NORMAL));
        this.accept = addRenderableWidget(new GlassButton(this.width / 2 + 3, y, each, 20,
                Component.translatable("herzium.warning.accept"), pressed -> finish(), GlassButton.Variant.PRIMARY));
        this.accept.active = this.settings.active = elapsed() >= BUTTON_DELAY_MS;
    }

    /** The mods that share something with this one, each with what it means and no more. */
    private void meetOthers() {
        this.notices.clear();
        boolean rawInputBuffer = ExternalInputCompatibility.rawInputBufferPresent();
        boolean ixeris = ExternalInputCompatibility.ixerisPresent();
        if (rawInputBuffer && ixeris) {
            this.notices.add(new Notice("rawinputbuffer", Component.translatable("herzium.warning.notice.both_pipelines"), ZTheme.CRIMSON_BRIGHT));
        } else if (rawInputBuffer) {
            this.notices.add(new Notice("rawinputbuffer", Component.translatable("herzium.warning.notice.raw_input_buffer"), ZTheme.VIOLET_BRIGHT));
        } else if (ixeris) {
            this.notices.add(new Notice("ixeris", Component.translatable("herzium.warning.notice.ixeris"), ZTheme.VIOLET_BRIGHT));
        }
        if (FabricLoader.getInstance().isModLoaded("exordium")) {
            this.notices.add(new Notice("exordium", Component.translatable("herzium.warning.notice.exordium"), ZTheme.SILVER));
        }
    }

    private int noticeHeight(Notice notice, int room) {
        return Math.max(20, this.font.split(notice.text(), Math.max(24, room - 26)).size() * 10 + 6);
    }

    private long elapsed() {
        return System.nanoTime() / 1_000_000L - this.openedAtMillis;
    }

    private void finish() {
        if (this.completed) {
            return;
        }
        this.completed = true;
        HerziumConfig.get().acknowledgeStartupWarning();
        this.continuation.run();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // There is no title screen behind it yet.
        graphics.fill(0, 0, this.width, this.height, ZTheme.VOID);
        this.backdrop.draw(graphics, this.width, this.height, mouseX, mouseY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        long elapsed = elapsed();
        if (!this.accept.active && elapsed >= BUTTON_DELAY_MS) {
            this.accept.active = true;
            this.settings.active = true;
            setInitialFocus(this.accept);
        }
        float in = ease(elapsed, 360L);
        int top = this.panelY + Math.round(8.0F * (1.0F - in));
        ZDraw.glass(graphics, this.panelX, top, this.panelWidth, this.panelHeight, ZTheme.fade(ZTheme.SURFACE, in), ZTheme.fade(ZTheme.BORDER, in));
        int x = this.panelX + 14;
        int y = top + 10;
        Identifier icon = ModIconLoader.iconFor("kohs_inventory_tweaks");
        if (icon != null) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, icon, x, y - 4, 0.0F, 0.0F, 16, 16, 16, 16, ZTheme.fade(0xFFFFFFFF, in));
        }
        graphics.text(this.font, BenchScreen.NAME, x + 22, y, ZTheme.fade(ZTheme.TEXT, in), true);
        int after = x + 22 + this.font.width(BenchScreen.NAME) + 6;
        String with = BenchScreen.with(this.font, this.panelX + this.panelWidth - 14 - after - 9);
        if (!with.isEmpty()) {
            ZDraw.diamond(graphics, after + 1, y + 4, 2, ZTheme.fade(ZTheme.VIOLET_BRIGHT, in));
            graphics.text(this.font, with, after + 9, y, ZTheme.fade(ZTheme.TEXT_MUTED, in), false);
        }
        y += 18;
        if (this.shelved) {
            this.shelf.draw(graphics, x, y, this.panelWidth - 28, elapsed / 1000.0F);
            y += 34;
        }
        for (int line = 0; line < this.message.size(); line++) {
            float fade = ease(elapsed - 200L - line * 45L, 380L);
            graphics.text(this.font, this.message.get(line), x, y + line * 10, ZTheme.fade(ZTheme.TEXT, Math.max(0.05F, fade)), false);
        }
        y += this.message.size() * 10 + 8;
        for (Notice notice : this.notices) {
            y += drawNotice(graphics, notice, x, y, ease(elapsed - 520L, 420L));
        }
        drawTip(graphics, elapsed);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private int drawNotice(GuiGraphicsExtractor graphics, Notice notice, int x, int y, float fade) {
        int room = this.panelWidth - 28;
        int height = noticeHeight(notice, room);
        Identifier icon = ModIconLoader.iconFor(notice.modId());
        if (icon != null) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, icon, x, y, 0.0F, 0.0F, 16, 16, 16, 16, ZTheme.fade(0xFFFFFFFF, fade));
        }
        graphics.fill(x + 20, y + 1, x + 22, y + height - 5, ZTheme.fade(notice.color(), fade));
        int line = y + 1;
        for (FormattedCharSequence words : this.font.split(notice.text(), Math.max(24, room - 26))) {
            graphics.text(this.font, words, x + 26, line, ZTheme.fade(ZTheme.TEXT_MUTED, Math.max(0.05F, fade)), false);
            line += 10;
        }
        return height;
    }

    private void drawTip(GuiGraphicsExtractor graphics, long elapsed) {
        int index = (int) (elapsed / TIP_PERIOD_MS % TIP_COUNT);
        if (index != this.tipIndex) {
            this.tipIndex = index;
            this.tip = this.font.split(Component.translatable("herzium.warning.tip." + index), this.width - 16);
        }
        int top = this.height - 5 - this.tip.size() * 10;
        if (top < this.panelY + this.panelHeight + 3) {
            return;
        }
        long into = elapsed % TIP_PERIOD_MS;
        float fade = Math.min(ease(into, TIP_FADE_MS), ease(TIP_PERIOD_MS - into, TIP_FADE_MS)) * ease(elapsed - 900L, 500L);
        if (fade > 0.03F) {
            for (int line = 0; line < this.tip.size(); line++) {
                graphics.centeredText(this.font, this.tip.get(line), this.width / 2, top + line * 10, ZTheme.fade(ZTheme.TEXT_MUTED, fade));
            }
        }
    }

    /** Smoothstep on a 0..1 ramp, clamped at both ends. */
    private static float ease(long elapsedMillis, long durationMillis) {
        float t = Mth.clamp((float) elapsedMillis / durationMillis, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    private record Notice(String modId, Component text, int color) {
    }
}
