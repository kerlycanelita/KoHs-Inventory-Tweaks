package dev.zymekoh.kohsinventorytweaks.mixin;

import dev.zymekoh.kohsinventorytweaks.inventory.InventoryGuiScaler;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * A tooltip placed beside its widget, which since 26.4 includes a slot reached with the keyboard: it
 * is drawn once the scaled inventory is over, so the widget's place is handed over in screen pixels.
 */
@Mixin(WidgetTooltipHolder.class)
public abstract class TooltipHolderMixin {
	@ModifyVariable(method = "createTooltipPositioner", at = @At("HEAD"), argsOnly = true)
	private ScreenRectangle kohsInventoryTweaks$widgetOnTheScreen(final ScreenRectangle widget) {
		if (!InventoryGuiScaler.isScaledSurfaceActive()) {
			return widget;
		}
		int left = InventoryGuiScaler.toScreenX(widget.left());
		int top = InventoryGuiScaler.toScreenY(widget.top());
		return new ScreenRectangle(left, top, Math.max(1, InventoryGuiScaler.toScreenX(widget.right()) - left),
			Math.max(1, InventoryGuiScaler.toScreenY(widget.bottom()) - top));
	}
}
