package dev.zymekoh.kohsinventorytweaks.screen;

import dev.zymekoh.herzium.gui.ModIconLoader;
import dev.zymekoh.kohsinventorytweaks.ui.ZMotion;
import dev.zymekoh.kohsinventorytweaks.ui.ZTheme;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Herzium in one line: its ingredients drop into their slots one after the other, and what they make comes out. */
public final class IngredientShelf {
	private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");
	private static final int HEIGHT = 20;
	private final List<Ingredient> present = Ingredient.present();

	/** Centred in {@code width} pixels from {@code x}; {@code seconds} since it began. */
	public void draw(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final float seconds) {
		int count = this.present.size();
		int step = Math.min(20, (width - 60) / Math.max(1, count));
		int total = count * step + 56;
		int left = x + (width - total) / 2;
		for (int index = 0; index < count; index++) {
			float t = ZMotion.clamp01((seconds - 0.25F - index * 0.09F) / 0.3F);
			int slot = left + index * step;
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, slot, y + 1, 18, 18);
			if (t > 0.0F) {
				int drop = Math.round(-14.0F * (1.0F - ZMotion.easeOutBack(t)));
				this.present.get(index).draw(graphics, slot + 1, y + 2 + drop, 16, t < 1.0F ? 0.0F : 0.12F);
			}
		}
		float made = ZMotion.clamp01((seconds - 0.4F - count * 0.09F) / 0.5F);
		int arrow = left + count * step + 5;
		for (int column = 0; column < 22; column++) {
			int cut = column < 14 ? 6 : column - 14;
			graphics.fill(arrow + column, y + 3 + cut, arrow + column + 1, y + 18 - cut, column < 22 * made ? 0xFFFFFFFF : ZTheme.BORDER_SOFT);
		}
		Identifier icon = ModIconLoader.iconFor(ModIconLoader.HERZIUM, 20);
		if (icon != null && made > 0.0F) {
			float grown = ZMotion.easeOutBack(ZMotion.clamp01((seconds - 0.8F - count * 0.09F) / 0.25F));
			if (grown > 0.02F) {
				graphics.pose().pushMatrix();
				graphics.pose().translate(arrow + 38.0F, y + HEIGHT / 2.0F);
				graphics.pose().scale(grown, grown);
				graphics.blit(RenderPipelines.GUI_TEXTURED, icon, -10, -10, 0.0F, 0.0F, 20, 20, 20, 20);
				graphics.pose().popMatrix();
			}
		}
	}
}
