package dev.JacobStar.cursorcrosshair.mixin;

import dev.JacobStar.cursorcrosshair.CursorCrosshairController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
	@Inject(method = "setScreen", at = @At("HEAD"))
	private void cursorCrosshair$showMenuCursor(Screen screen, CallbackInfo ci) {
		if (screen != null) {
			CursorCrosshairController.suspendForScreen(Minecraft.getInstance());
		}
	}
}
