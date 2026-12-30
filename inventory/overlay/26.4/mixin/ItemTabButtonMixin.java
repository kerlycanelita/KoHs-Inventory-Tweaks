package dev.zymekoh.kohsinventorytweaks.mixin;

import dev.zymekoh.kohsinventorytweaks.render.InventoryAnimationController;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ItemTabButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The recipe book's tabs are ordinary item tabs since 26.4, and so is their bounce. */
@Mixin(ItemTabButton.class)
public abstract class ItemTabButtonMixin {
	@Shadow private float animationTime;

	@Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
	private void kohsInventoryTweaks$removeTabBounce(final GuiGraphicsExtractor graphics, final CallbackInfo callbackInfo) {
		if (InventoryAnimationController.reduceMotionEnabled()) {
			this.animationTime = 0.0F;
		}
	}
}
