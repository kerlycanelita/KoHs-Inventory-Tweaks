package dev.zymekoh.kohsinventorytweaks.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import dev.zymekoh.kohsinventorytweaks.media.BackgroundMediaManager;
import dev.zymekoh.kohsinventorytweaks.media.BackgroundMediaManager.CropSettings;
import dev.zymekoh.kohsinventorytweaks.media.BackgroundMediaManager.PreparedMedia;
import dev.zymekoh.kohsinventorytweaks.ui.ZBackdrop;
import dev.zymekoh.kohsinventorytweaks.ui.ZChrome;
import dev.zymekoh.kohsinventorytweaks.ui.ZDraw;
import dev.zymekoh.kohsinventorytweaks.ui.ZTheme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Frames a picture or a video for the inventory: drag it, turn the wheel to bring it closer, and accept. */
final class BenchCropScreen extends Screen {
	private static final Identifier PICTURE = Identifier.fromNamespaceAndPath("kohs_inventory_tweaks", "dynamic/background_crop_preview");
	private static final double CLOSEST = 4.0;
	private final BenchScreen bench;
	private final PreparedMedia media;
	private final ZBackdrop backdrop = new ZBackdrop();
	private boolean uploaded;
	private double focusX = 0.5;
	private double focusY = 0.5;
	private double zoom = 1.0;
	private boolean dragging;
	private boolean working;
	private Component said = Component.empty();
	private int frameX;
	private int frameY;
	private int frameWidth;
	private int frameHeight;
	private GlassButton accept;

	BenchCropScreen(final BenchScreen bench, final PreparedMedia media) {
		super(Component.translatable("screen.kohs_inventory_tweaks.crop.title"));
		this.bench = bench;
		this.media = media;
	}

	@Override
	protected void init() {
		int top = 26;
		int bottom = this.height - 46;
		double scale = Math.min((this.width - 40) / 176.0, (bottom - top - 8) / 166.0);
		this.frameWidth = Math.max(1, (int) Math.floor(176 * scale));
		this.frameHeight = Math.max(1, (int) Math.floor(166 * scale));
		this.frameX = (this.width - this.frameWidth) / 2;
		this.frameY = top + (bottom - top - this.frameHeight) / 2;
		this.clampFocus();
		int button = Math.min(120, (this.width - 40) / 3);
		int left = (this.width - button * 3 - 12) / 2;
		this.accept = this.addRenderableWidget(new GlassButton(left, this.height - 28, button, 20,
			Component.translatable("screen.kohs_inventory_tweaks.crop.apply"), pressed -> this.apply(), GlassButton.Variant.PRIMARY));
		this.addRenderableWidget(new GlassButton(left + button + 6, this.height - 28, button, 20,
			Component.translatable("screen.kohs_inventory_tweaks.crop.center"), pressed -> {
				this.focusX = 0.5;
				this.focusY = 0.5;
				this.zoom = 1.0;
			}, GlassButton.Variant.NORMAL));
		this.addRenderableWidget(new GlassButton(left + button * 2 + 12, this.height - 28, button, 20,
			Component.translatable("gui.cancel"), pressed -> this.onClose(), GlassButton.Variant.NORMAL));
		this.accept.active = !this.working;
		if (!this.uploaded) {
			this.upload();
		}
	}

	private void upload() {
		NativeImage image = new NativeImage(this.media.previewWidth(), this.media.previewHeight(), true);
		for (int y = 0; y < this.media.previewHeight(); y++) {
			for (int x = 0; x < this.media.previewWidth(); x++) {
				image.setPixel(x, y, this.media.previewPixels()[x + y * this.media.previewWidth()]);
			}
		}
		this.minecraft.getTextureManager().register(PICTURE, new DynamicTexture(() -> "KoHs inventory crop preview", image));
		this.uploaded = true;
	}

	@Override
	public void removed() {
		if (this.uploaded) {
			this.minecraft.getTextureManager().release(PICTURE);
			this.uploaded = false;
		}
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		this.backdrop.draw(graphics, this.width, this.height, mouseX, mouseY);
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		ZChrome.screenTitle(graphics, this.font, this.title, null, this.width / 2, 9, this.width - 24);
		double scale = this.shownScale();
		graphics.pose().pushMatrix();
		graphics.pose().translate(
			(float) (this.frameX + this.frameWidth / 2.0 - this.focusX * this.media.previewWidth() * scale),
			(float) (this.frameY + this.frameHeight / 2.0 - this.focusY * this.media.previewHeight() * scale)
		);
		graphics.pose().scale((float) scale, (float) scale);
		if (this.uploaded) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, PICTURE, 0, 0, 0.0F, 0.0F, this.media.previewWidth(), this.media.previewHeight(),
				this.media.previewWidth(), this.media.previewHeight());
		}
		graphics.pose().popMatrix();
		int right = this.frameX + this.frameWidth;
		int bottom = this.frameY + this.frameHeight;
		graphics.fill(0, 22, this.width, this.frameY, 0xB8050309);
		graphics.fill(0, bottom, this.width, this.height, 0xB8050309);
		graphics.fill(0, this.frameY, this.frameX, bottom, 0xB8050309);
		graphics.fill(right, this.frameY, this.width, bottom, 0xB8050309);
		ZDraw.brackets(graphics, this.frameX - 2, this.frameY - 2, this.frameWidth + 4, this.frameHeight + 4, 14, ZTheme.LILAC_PALE);
		// The slots, faint, to see what the picture will have over it.
		for (int row = 0; row < 4; row++) {
			for (int column = 0; column < 9; column++) {
				int x = this.frameX + Math.round((7 + column * 18) * this.frameWidth / 176.0F);
				int y = this.frameY + Math.round((row < 3 ? 83 + row * 18 : 141) * this.frameHeight / 166.0F);
				graphics.outline(x, y, Math.round(18 * this.frameWidth / 176.0F), Math.round(18 * this.frameHeight / 166.0F), 0x38FFFFFF);
			}
		}
		boolean quiet = this.said.getString().isBlank();
		graphics.centeredText(this.font, quiet ? Component.translatable("screen.kohs_inventory_tweaks.bench.crop.how") : this.said,
			this.width / 2, this.height - 41, quiet ? ZTheme.TEXT_MUTED : ZTheme.LILAC_PALE);
		super.extractRenderState(graphics, mouseX, mouseY, a);
	}

	private double shownScale() {
		return Math.max(this.frameWidth / (double) this.media.previewWidth(), this.frameHeight / (double) this.media.previewHeight()) * this.zoom;
	}

	private void clampFocus() {
		double scale = this.shownScale();
		double halfX = Math.min(0.5, this.frameWidth / Math.max(2.0, 2.0 * this.media.previewWidth() * scale));
		double halfY = Math.min(0.5, this.frameHeight / Math.max(2.0, 2.0 * this.media.previewHeight() * scale));
		this.focusX = Math.max(halfX, Math.min(1.0 - halfX, this.focusX));
		this.focusY = Math.max(halfY, Math.min(1.0 - halfY, this.focusY));
	}

	private void apply() {
		if (this.working) {
			return;
		}
		this.working = true;
		this.accept.active = false;
		this.said = Component.translatable("screen.kohs_inventory_tweaks.crop.processing");
		BackgroundMediaManager.importAsync(this.media.source(), new CropSettings(this.focusX, this.focusY, this.zoom))
			.whenComplete((result, failure) -> this.minecraft.execute(() -> {
				this.working = false;
				this.accept.active = true;
				if (failure != null) {
					this.said = Component.translatable("screen.kohs_inventory_tweaks.background.error.decode");
				} else if (result.success()) {
					this.bench.change(config -> config.customBackgroundFile = result.fileName(), true);
					this.bench.say(result.messageKey());
					if (this.minecraft.screen == this) {
						this.onClose();
					}
				} else {
					this.said = Component.translatable(result.messageKey());
				}
			}));
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		this.dragging = event.button() == InputConstants.MOUSE_BUTTON_LEFT && event.y() > 22 && event.y() < this.height - 46;
		return this.dragging;
	}

	@Override
	public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
		if (!this.dragging) {
			return super.mouseDragged(event, dx, dy);
		}
		double scale = this.shownScale();
		this.focusX -= dx / Math.max(1.0, this.media.previewWidth() * scale);
		this.focusY -= dy / Math.max(1.0, this.media.previewHeight() * scale);
		this.clampFocus();
		return true;
	}

	@Override
	public boolean mouseReleased(final MouseButtonEvent event) {
		this.dragging = false;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
		this.zoom = Mth.clamp(this.zoom * Math.pow(1.12, scrollY), 1.0, CLOSEST);
		this.clampFocus();
		return true;
	}

	@Override
	public boolean keyPressed(final KeyEvent event) {
		if (event.isEscape()) {
			this.onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(this.bench);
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
