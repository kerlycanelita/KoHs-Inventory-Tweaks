package dev.zymekoh.kohsinventorytweaks.render;

import dev.zymekoh.kohsinventorytweaks.config.ConfigStore;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig;
import dev.zymekoh.kohsinventorytweaks.screen.UiRender;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class AccessibilityRenderController {
	private AccessibilityRenderController() {
	}

	public static void drawFocusedSlot(
		final GuiGraphicsExtractor graphics,
		final int x,
		final int y
	) {
		InventoryTweaksConfig config = ConfigStore.get();
		if (!config.accessibilitySlotFocusEnabled) {
			return;
		}
		int alpha = config.accessibilitySlotFocusOpacity;
		if (config.accessibilitySlotFocusPulse && !InventoryAnimationController.reduceMotionEnabled()) {
			double wave = 0.78 + 0.22 * Math.sin(System.nanoTime() / 180_000_000.0);
			alpha = (int) Math.round(alpha * wave);
		}
		int color = UiRender.withAlpha(config.accessibilitySlotFocusColor, alpha);
		graphics.outline(x - 2, y - 2, 20, 20, color);
		graphics.outline(x - 1, y - 1, 18, 18, UiRender.withAlpha(0xFFFFFF, Math.min(180, alpha)));
	}

	public static void drawPreviewFocus(
		final GuiGraphicsExtractor graphics,
		final int x,
		final int y,
		final InventoryTweaksConfig config
	) {
		if (config == null || !config.accessibilitySlotFocusEnabled) {
			return;
		}
		int alpha = config.accessibilitySlotFocusOpacity;
		if (config.accessibilitySlotFocusPulse && !InventoryAnimationController.reduceMotionEnabled()) {
			alpha = (int) Math.round(alpha * (0.78 + 0.22 * Math.sin(System.nanoTime() / 180_000_000.0)));
		}
		graphics.outline(x - 2, y - 2, 20, 20, UiRender.withAlpha(config.accessibilitySlotFocusColor, alpha));
		graphics.outline(x - 1, y - 1, 18, 18, UiRender.withAlpha(0xFFFFFF, Math.min(180, alpha)));
	}
}
