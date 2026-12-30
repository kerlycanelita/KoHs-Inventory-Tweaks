package dev.zymekoh.kohsinventorytweaks.mixin;

import dev.zymekoh.kohsinventorytweaks.cursor.PointerDevice;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A movement made before a screen opened does not move the pointer in it ({@link PointerDevice}). */
@Mixin(MouseHandler.class)
public abstract class PointerQueueMixin {
	@Inject(method = "onMove", at = @At("HEAD"), cancellable = true)
	private void kohsInventoryTweaks$dropOldMovement(
		final long handle, final double xpos, final double ypos, final double xrel, final double yrel, final CallbackInfo callbackInfo
	) {
		if (PointerDevice.isOld((MouseHandler) (Object) this, xpos, ypos)) {
			callbackInfo.cancel();
		}
	}
}
