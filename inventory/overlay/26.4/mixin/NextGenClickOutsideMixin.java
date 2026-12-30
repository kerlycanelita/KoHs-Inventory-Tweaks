package dev.zymekoh.kohsinventorytweaks.mixin;

import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.NextGenStyle;
import dev.zymekoh.kohsinventorytweaks.inventory.NextGenInventory;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The slots of a chosen style move before each gets its widget, and clicking on them is clicking inside. */
@Mixin(AbstractRecipeBookScreen.class)
public abstract class NextGenClickOutsideMixin {
	@Inject(method = "updateSlotWidgets", at = @At("HEAD"))
	private void kohsInventoryTweaks$moveSlots(final CallbackInfo callbackInfo) {
		if ((Object) this instanceof InventoryScreen screen) {
			NextGenInventory.apply(screen);
		}
	}

	/** A slot moved outside the Vanilla panel must not read as a click outside the inventory. */
	@Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
	private void kohsInventoryTweaks$movedSlotsAreInside(final double mouseX, final double mouseY, final CallbackInfoReturnable<Boolean> callbackInfo) {
		if ((Object) this instanceof InventoryScreen screen) {
			NextGenStyle style = NextGenInventory.activeStyle(screen);
			if (style != NextGenStyle.OFF) {
				AbstractContainerScreenAccessor access = (AbstractContainerScreenAccessor) screen;
				callbackInfo.setReturnValue(NextGenInventory.clickedOutside(style, mouseX, mouseY,
					access.kohsInventoryTweaks$getLeftPos(), access.kohsInventoryTweaks$getTopPos()));
			}
		}
	}
}
