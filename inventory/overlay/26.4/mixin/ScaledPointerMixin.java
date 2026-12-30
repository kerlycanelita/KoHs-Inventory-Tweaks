package dev.zymekoh.kohsinventorytweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.zymekoh.kohsinventorytweaks.inventory.InventoryGuiScaler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Since 26.4 whatever is drawn asks the graphics where the pointer is, instead of being told: inside
 * a scaled inventory it answers in the inventory's own pixels.
 */
@Mixin(GuiGraphicsExtractor.class)
public abstract class ScaledPointerMixin {
	@Shadow
	private boolean mouseSuppressed;

	@ModifyReturnValue(method = "mouseX", at = @At("RETURN"))
	private int kohsInventoryTweaks$pointerX(final int x) {
		return this.mouseSuppressed || !InventoryGuiScaler.isScaledSurfaceActive() ? x : InventoryGuiScaler.pointerX(x);
	}

	@ModifyReturnValue(method = "mouseY", at = @At("RETURN"))
	private int kohsInventoryTweaks$pointerY(final int y) {
		return this.mouseSuppressed || !InventoryGuiScaler.isScaledSurfaceActive() ? y : InventoryGuiScaler.pointerY(y);
	}

	// Scissors are kept in screen pixels.
	@ModifyVariable(method = "containsPointInScissor", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private int kohsInventoryTweaks$scissorX(final int x) {
		return InventoryGuiScaler.isScaledSurfaceActive() ? InventoryGuiScaler.toScreenX(x) : x;
	}

	@ModifyVariable(method = "containsPointInScissor", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private int kohsInventoryTweaks$scissorY(final int y) {
		return InventoryGuiScaler.isScaledSurfaceActive() ? InventoryGuiScaler.toScreenY(y) : y;
	}
}
