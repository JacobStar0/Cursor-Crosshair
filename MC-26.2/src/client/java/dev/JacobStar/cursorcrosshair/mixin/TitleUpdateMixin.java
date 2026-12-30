package dev.JacobStar.cursorcrosshair.mixin;

import dev.JacobStar.cursorcrosshair.UpdateCheck;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleUpdateMixin extends Screen {
    protected TitleUpdateMixin() { super(Component.empty()); }

    @Unique private Button cc$close, cc$open, cc$hide;
    @Unique private long cc$entered, cc$shown;

    @Inject(method = "init", at = @At("TAIL"))
    private void cc$init(CallbackInfo ci) {
        UpdateCheck.start();
        cc$close = cc$button(Component.literal("X"), 15, 15, b -> cc$dismiss(false));
        cc$open = cc$button(Component.translatable("cursor_crosshair.notice.open"), 72, 18, b -> {
            var update = UpdateCheck.pending();
            if (update != null) clickUrlAction(minecraft, this, update.url());
        });
        cc$hide = cc$button(Component.translatable("cursor_crosshair.notice.dismiss"), 129, 18,
                b -> cc$dismiss(true));
    }

    @Unique
    private Button cc$button(Component text, int w, int h, Button.OnPress click) {
        // Register for input and narration only. The panel paints each button using its bounds.
        Button button = addWidget(Button.builder(text, click).bounds(0, 0, w, h).build());
        cc$toggle(button, false);
        return button;
    }

    @Unique
    private void cc$toggle(Button b, boolean show) {
        b.active = show;
        b.visible = show;
    }

    @Unique
    private void cc$dismiss(boolean remember) {
        cc$toggle(cc$close, false);
        cc$toggle(cc$open, false);
        cc$toggle(cc$hide, false);
        UpdateCheck.close(remember);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void cc$draw(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (cc$close == null || minecraft.gui.screen() != this || minecraft.gui.overlay() != null) return;
        long now = System.nanoTime();
        if (cc$entered == 0) cc$entered = now;
        var update = UpdateCheck.pending();
        if (update == null || now - cc$entered < 2_000_000_000L) return;
        if (cc$shown == 0) {
            cc$shown = now;
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                    net.minecraft.sounds.SoundEvents.UI_TOAST_IN, 1.0F, 0.35F));
        }
        double remaining = Math.max(0, 1 - (now - cc$shown) / 350_000_000.0);
        int x = width - 226 + (int)Math.round(226 * remaining * remaining * remaining);
        int y = 2;
        g.nextStratum();
        g.fill(x + 2, y + 3, x + 225, y + 59, 0x55000000);
        g.fill(x, y, x + 224, y + 57, 0xff111111);
        g.fill(x + 2, y + 2, x + 222, y + 55, 0xff444444);
        g.fill(x + 3, y + 3, x + 221, y + 54, 0xff242424);
        g.fill(x + 4, y + 4, x + 8, y + 53, 0xff55bb55);
        g.text(font, Component.literal("Cursor Crosshair " + update.number()), x + 13, y + 7, 0xffffffff);
        g.text(font, Component.translatable("cursor_crosshair.notice.update"), x + 13, y + 20, 0xffffcc66);
        cc$paint(g, cc$close, x + 204, y + 4);
        cc$paint(g, cc$open, x + 12, y + 33);
        cc$paint(g, cc$hide, x + 87, y + 33);
    }

    @Unique
    private void cc$paint(GuiGraphicsExtractor g, Button b, int x, int y) {
        b.setX(x);
        b.setY(y);
        cc$toggle(b, true);
        var window = minecraft.getWindow();
        boolean hover = b.isFocused() || b.isMouseOver(minecraft.mouseHandler.getScaledXPos(window),
                minecraft.mouseHandler.getScaledYPos(window));
        int w = b.getWidth(), h = b.getHeight();
        g.fill(x, y, x + w, y + h, hover ? 0xffffffff : 0xff171717);
        int bg = b == cc$open ? 0xff336b36 : 0xff494949;
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, hover ? bg + 0x151515 : bg);
        if (b == cc$close) {
            for (int i = 0; i < 7; i++) {
                g.fill(x + 4 + i, y + 4 + i, x + 5 + i, y + 5 + i, -1);
                g.fill(x + 10 - i, y + 4 + i, x + 11 - i, y + 5 + i, -1);
            }
        } else {
            g.centeredText(font, b.getMessage(), x + w / 2, y + (h - font.lineHeight + 1) / 2, -1);
        }
    }
}
