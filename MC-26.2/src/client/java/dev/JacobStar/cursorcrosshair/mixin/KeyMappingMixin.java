package dev.JacobStar.cursorcrosshair.mixin;

import dev.JacobStar.cursorcrosshair.CursorCrosshairController;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
	@Inject(method = "setDown", at = @At("HEAD"), cancellable = true)
	private void cursorCrosshair$prioritizeActivation(boolean down, CallbackInfo ci) {
		KeyMapping self = (KeyMapping)(Object)this;
		if (down && self != CursorCrosshairController.ACTIVATE_KEY
				&& CursorCrosshairController.isActive()
				&& self.saveString().equals(CursorCrosshairController.ACTIVATE_KEY.saveString())) {
			ci.cancel();
		}
	}
}
