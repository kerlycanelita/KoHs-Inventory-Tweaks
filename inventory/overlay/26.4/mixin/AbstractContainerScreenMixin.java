package dev.zymekoh.kohsinventorytweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.zymekoh.kohsinventorytweaks.config.ConfigStore;
import dev.zymekoh.kohsinventorytweaks.inventory.InventoryGuiScaler;
import dev.zymekoh.kohsinventorytweaks.inventory.NextGenInventory;
import dev.zymekoh.kohsinventorytweaks.inventory.SteadyInventory;
import dev.zymekoh.kohsinventorytweaks.render.ItemHighlighterController;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.4 draws each slot from its own widget ({@link SlotWidgetMixin}); the screen keeps the rest. */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
	// The screen looks for its slot under the raw pointer, and a scaled inventory has its slots elsewhere.
	@ModifyExpressionValue(method = "getHoveredSlot", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/MouseHandler;getScaledXPos(Lcom/mojang/blaze3d/platform/Window;)D"))
	private double kohsInventoryTweaks$pointerOnTheSurfaceX(final double x) {
		AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
		return InventoryGuiScaler.toInventoryCoordinate(x, screen.width, InventoryGuiScaler.appliedSurfaceScale(screen, ConfigStore.get()));
	}

	@ModifyExpressionValue(method = "getHoveredSlot", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/MouseHandler;getScaledYPos(Lcom/mojang/blaze3d/platform/Window;)D"))
	private double kohsInventoryTweaks$pointerOnTheSurfaceY(final double y) {
		AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
		return InventoryGuiScaler.toInventoryCoordinate(y, screen.height, InventoryGuiScaler.appliedSurfaceScale(screen, ConfigStore.get()));
	}

	@Inject(method = "extractSlots", at = @At("HEAD"))
	private void kohsInventoryTweaks$updateHighlightedHover(final GuiGraphicsExtractor graphics, final CallbackInfo callbackInfo) {
		ItemHighlighterController.updateDynamicHover((AbstractContainerScreen<?>) (Object) this);
	}

	// Before Vanilla tidies the menu up, as if the answers had gone on screen when they arrived.
	@Inject(method = "removed", at = @At("HEAD"))
	private void kohsInventoryTweaks$settleSteadyInventory(final CallbackInfo callbackInfo) {
		SteadyInventory.onScreenRemoved((AbstractContainerScreen<?>) (Object) this);
	}

	@Inject(method = "removed", at = @At("RETURN"))
	private void kohsInventoryTweaks$clearHighlightedHover(final CallbackInfo callbackInfo) {
		ItemHighlighterController.onContainerClosed();
		NextGenInventory.restore((AbstractContainerScreen<?>) (Object) this);
	}
}
