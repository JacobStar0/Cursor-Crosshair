package dev.JacobStar.cursorcrosshair.mixin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;

import com.mojang.blaze3d.platform.Window;
import dev.JacobStar.cursorcrosshair.CursorCrosshairController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
	@Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
	private void cursorCrosshair$hideCenteredCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (CursorCrosshairController.isActive()) {
			ci.cancel();
		}
	}

	@Redirect(
			method = "extractCrosshair",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
					ordinal = 0
			)
	)
	private void cursorCrosshair$drawCenteredVanillaCrosshair(GuiGraphicsExtractor graphics,
			RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height) {
		Window window = Minecraft.getInstance().getWindow();
		dev.JacobStar.cursorcrosshair.CrosshairRenderer.drawCrosshair(graphics, pipeline, sprite,
				CursorCrosshairController.centeredCrosshairX(window),
				CursorCrosshairController.centeredCrosshairY(window), width, height);
	}
}
