package dev.JacobStar.cursorcrosshair;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class ClientNotices {
	private static boolean conflictShown;
	private static long conflictUntil;
	private static long conflictStarted;
	private ClientNotices() {}

	private static void playNoticeSound() {
		var mc = Minecraft.getInstance();
		if (mc != null) mc.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
				net.minecraft.sounds.SoundEvents.UI_TOAST_IN, 1.0F, 0.35F));
	}

	public static void conflict(String key) {
		if (!conflictShown && System.currentTimeMillis() - conflictStarted >= 60_000) {
			conflictShown = true;
			conflictStarted = System.currentTimeMillis();
			conflictUntil = conflictStarted + 8000;
			playNoticeSound();
		}
	}

	public static void releaseConflict() { conflictShown = false; }

	public static boolean axiomConflict() {
		try {
			Class<?> type = Class.forName("com.moulberry.axiom.ClientEvents");
			var field = type.getField("contextMenuKeyBind");
			var axiomKey = (net.minecraft.client.KeyMapping)field.get(null);
			var activation = CursorCrosshairController.ACTIVATE_KEY;
			if (axiomKey.same(activation) && activation.isDown()) {
				conflict(activation.saveString());
				return true;
			}
		} catch (ReflectiveOperationException | LinkageError ignored) {}
		return false;
	}

	public static boolean visible() { return System.currentTimeMillis() < conflictUntil; }

	public static void render(GuiGraphicsExtractor g) {
		if (!visible()) return;
		g.nextStratum();
		var mc = Minecraft.getInstance();
		int width = mc.getWindow().getGuiScaledWidth();
		double t = Math.min(1, Math.max(0, (System.currentTimeMillis() - conflictStarted) / 350.0));
		int right = width - 2 + (int)Math.round(224 * Math.pow(1 - t, 3));
		int x = right - 218, y = 2;
		g.fill(x + 2, y + 3, right + 1, y + 57, 0x55202020);
		g.fill(x, y, right, y + 55, 0xFF151515);
		g.fill(x + 2, y + 2, right - 2, y + 53, 0xFF383838);
		g.fill(x + 3, y + 3, right - 3, y + 51, 0xFF252525);
		g.fill(x + 4, y + 4, x + 8, y + 50, 0xFFFFAA00);
		g.text(mc.font, Component.literal("Cursor Crosshair"), x + 13, y + 6, 0xFFFFFFFF);
		g.text(mc.font, Component.translatable("cursor_crosshair.notice.conflict"), x + 13, y + 20, 0xFFFFCC66);
		g.text(mc.font, Component.translatable("cursor_crosshair.notice.change_key"), x + 13, y + 36, 0xFFDDDDDD);
	}
}