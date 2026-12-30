package dev.JacobStar.cursorcrosshair.mixin.compat;

import com.mojang.blaze3d.platform.InputConstants;
import dev.JacobStar.cursorcrosshair.CursorCrosshairController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.moulberry.axiom.editor.keybinds.Keybind", remap = false)
public abstract class AxiomKeybindMixin {
	@Shadow private int key;

	@Inject(method = {"isDown", "isDownIgnoreMods", "isDownRaw", "isPressed", "isPressedIgnoreMods"},
			at = @At("HEAD"), cancellable = true, require = 0, remap = false)
	private void cursorCrosshair$avoidActivationConflict(CallbackInfoReturnable<Boolean> cir) {
		if (CursorCrosshairController.isActive()
				&& CursorCrosshairController.ACTIVATE_KEY.matches(InputConstants.Type.KEYBOARD.getOrCreate(key))) {
			cir.setReturnValue(false);
		}
	}
}
