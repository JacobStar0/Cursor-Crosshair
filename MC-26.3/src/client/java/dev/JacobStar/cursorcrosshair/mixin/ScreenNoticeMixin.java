package dev.JacobStar.cursorcrosshair.mixin;

import dev.JacobStar.cursorcrosshair.ClientNotices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(value = Gui.class, priority = 500)
public abstract class ScreenNoticeMixin {
	@Shadow @Final private GuiRenderState guiRenderState;

	// Submit after the HUD, active screen, toasts and other GUI layers.
	@Inject(method = "extractRenderState", at = @At("TAIL"), order = 1500)
	private void cursorCrosshair$finishGui(DeltaTracker delta, boolean drawHud, boolean flag, CallbackInfo ci) {
		Minecraft minecraft = Minecraft.getInstance();
		boolean drawCursor = drawHud && dev.JacobStar.cursorcrosshair.CursorCrosshairController.isActive()
				&& minecraft.gui.screen() == null && minecraft.gui.overlay() == null;
		if (!drawCursor && !ClientNotices.visible()) return;
		GuiGraphicsExtractor graphics = new GuiGraphicsExtractor(minecraft, guiRenderState, 0, 0);
		if (drawCursor) dev.JacobStar.cursorcrosshair.CrosshairRenderer.drawCursor(graphics, minecraft);
		ClientNotices.render(graphics);
	}
}