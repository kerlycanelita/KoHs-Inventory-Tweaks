package dev.zymekoh.kohsinventorytweaks.mixin;

import dev.zymekoh.kohsinventorytweaks.render.AccessibilityRenderController;
import dev.zymekoh.kohsinventorytweaks.render.ItemHighlighterController;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Item highlights and the focused slot, on the widget that draws each slot since 26.4. */
@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {
	@Shadow
	@Final
	private Slot slot;

	@Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
	private void kohsInventoryTweaks$drawItemHighlightBackground(final GuiGraphicsExtractor graphics, final CallbackInfo callbackInfo) {
		if (this.slot.isActive()) {
			SlotWidget widget = (SlotWidget) (Object) this;
			ItemHighlighterController.drawContainerSlot(graphics, this.slot, widget.getX() + 1, widget.getY() + 1, false);
		}
	}

	@Inject(method = "extractWidgetRenderState", at = @At("RETURN"))
	private void kohsInventoryTweaks$drawItemHighlightBorder(final GuiGraphicsExtractor graphics, final CallbackInfo callbackInfo) {
		if (this.slot.isActive()) {
			SlotWidget widget = (SlotWidget) (Object) this;
			ItemHighlighterController.drawContainerSlot(graphics, this.slot, widget.getX() + 1, widget.getY() + 1, true);
			if (widget.isHovered()) {
				AccessibilityRenderController.drawFocusedSlot(graphics, widget.getX() + 1, widget.getY() + 1);
			}
		}
	}
}
