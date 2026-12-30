package dev.zymekoh.kohsinventorytweaks.render;

import dev.zymekoh.kohsinventorytweaks.mixin.AbstractRecipeBookScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

/** A window drawn off the screen, exactly as Minecraft draws the one that is open. 26.4 hands it no pointer, so it has a class of its own. */
public final class ScreenRehearsal {
	private static final float AWAY = -20000.0F;
	/** Below this width the recipe book takes the inventory's place. */
	private static final int NARROW = 379;

	private ScreenRehearsal() {
	}

	public static void draw(final GuiGraphicsExtractor graphics, final InventoryScreen screen) {
		Minecraft minecraft = Minecraft.getInstance();
		// The recipe book is asked for its ghosts even when it is closed, and it has to know the game by then.
		((AbstractRecipeBookScreenAccessor) screen).kohsInventoryTweaks$getRecipeBookComponent().init(screen.width, screen.height, minecraft, screen.width < NARROW);
		graphics.pose().pushMatrix();
		try {
			graphics.pose().translate(AWAY, 0.0F);
			// The two calls Fabric hangs none of its events from: those are for windows that are open.
			screen.extractBackground(graphics, -1000, -1000, 1.0F);
			screen.extractContents(graphics, -1000, -1000, 1.0F);
		} finally {
			graphics.pose().popMatrix();
		}
	}
}
