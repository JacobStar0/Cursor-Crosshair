package dev.JacobStar.cursorcrosshair;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;

public final class CrosshairRenderer {
	private CrosshairRenderer() {}

	public static void drawCursor(GuiGraphicsExtractor graphics, Minecraft minecraft) {
		graphics.nextStratum();
		drawCrosshair(graphics, RenderPipelines.CROSSHAIR, Identifier.withDefaultNamespace("hud/crosshair"),
				CursorCrosshairController.crosshairXExact(minecraft),
				CursorCrosshairController.crosshairYExact(minecraft), 15, 15);
	}
	public static void drawCrosshair(GuiGraphicsExtractor graphics, RenderPipeline pipeline,
			Identifier sprite, double centerX, double centerY, int width, int height) {
		double left = roundToQuarterPixel(centerX - width / 2.0);
		double top = roundToQuarterPixel(centerY - height / 2.0);
		int x = (int)Math.floor(left);
		int y = (int)Math.floor(top);
		Matrix3x2fStack pose = graphics.pose();

		pose.pushMatrix();
		try {
			pose.translate((float)(left - x), (float)(top - y));
			graphics.blitSprite(pipeline, sprite, x, y, width, height);
		} finally {
			pose.popMatrix();
		}
	}

	private static double roundToQuarterPixel(double value) {
		return Math.round(value * 4.0) / 4.0;
	}
}
