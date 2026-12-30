package dev.zymekoh.kohsinventorytweaks.mixin;

import com.mojang.blaze3d.platform.Window;
import dev.zymekoh.kohsinventorytweaks.cursor.PointerDevice;
import org.lwjgl.sdl.SDL_Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft hands the window every event it does not know; the pointer's mark is one of them ({@link PointerDevice}). */
@Mixin(Window.class)
public abstract class WindowEventMixin {
	@Inject(method = "handleEvent", at = @At("HEAD"), cancellable = true)
	private void kohsInventoryTweaks$readMark(final SDL_Event event, final CallbackInfo callbackInfo) {
		if (PointerDevice.isMark(event)) {
			callbackInfo.cancel();
		}
	}
}
