package dev.zymekoh.kohsinventorytweaks.mixin;

import dev.zymekoh.kohsinventorytweaks.inventory.LateAnswers;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remembers the container that closes, whoever closes it: its last answers may still be on their way. */
@Mixin(LocalPlayer.class)
public abstract class ContainerClosingMixin {
	@Inject(method = "clientSideCloseContainer", at = @At("HEAD"))
	private void kohsInventoryTweaks$rememberTheContainer(final CallbackInfo callbackInfo) {
		LateAnswers.closing((LocalPlayer) (Object) this);
	}

	@Inject(method = "clientSideCloseContainer", at = @At("RETURN"))
	private void kohsInventoryTweaks$rememberWhatIsLeft(final CallbackInfo callbackInfo) {
		LateAnswers.closed((LocalPlayer) (Object) this);
	}
}
