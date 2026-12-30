package dev.zymekoh.kohsinventorytweaks.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;

/**
 * The inventory's figure, looking at a pointer that is handed over. 26.4 draws it for the real
 * pointer alone, so it has a class of its own.
 */
public final class PlayerFigure {
	private PlayerFigure() {
	}

	public static void draw(
		final GuiGraphicsExtractor graphics,
		final int x0,
		final int y0,
		final int x1,
		final int y1,
		final int size,
		final float offsetY,
		final float mouseX,
		final float mouseY,
		final LivingEntity entity
	) {
		InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, x0, y0, x1, y1, size, offsetY, mouseX, mouseY, entity);
	}
}
