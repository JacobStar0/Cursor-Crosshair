package dev.JacobStar.cursorcrosshair.mixin.compat;

import dev.JacobStar.cursorcrosshair.CursorCrosshairController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.moulberry.axiom.capabilities.FastPlace", remap = false)
public abstract class AxiomFastPlaceMixin {
	@Unique private static Vec3 cursorCrosshair$start;
	@Unique private static Vec3 cursorCrosshair$end;

	@Inject(method = "handleFastPlaceInner", at = @At("HEAD"), require = 1, remap = false)
	private static void cursorCrosshair$rememberCursorDirection(ClientLevel level, LocalPlayer player,
			MultiPlayerGameMode gameMode, CallbackInfoReturnable<Boolean> cir) {
		if (CursorCrosshairController.isActive()) {
			cursorCrosshair$end = CursorCrosshairController.cursorDirection(Minecraft.getInstance());
			cursorCrosshair$start = CursorCrosshairController.beginPlacement(cursorCrosshair$end);
		}
	}

	@org.spongepowered.asm.mixin.Shadow(remap = false) private static Vec3 lastView;

	// Read the preceding cursor sample without changing Axiom's camera history.
	@Redirect(method = "interpHit", at = @At(value = "FIELD", opcode = 178,
			target = "Lcom/moulberry/axiom/capabilities/FastPlace;lastView:Lnet/minecraft/world/phys/Vec3;"),
			require = 1, remap = false)
	private static Vec3 cursorCrosshair$previousDirection() {
		return CursorCrosshairController.isActive() ? cursorCrosshair$start : lastView;
	}

	@Redirect(
			method = {"interpHit", "handleFastPlaceInner"},
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/player/LocalPlayer;getViewVector(F)Lnet/minecraft/world/phys/Vec3;"
			),
			require = 1,
			remap = false
	)
	private static Vec3 cursorCrosshair$useCursorDirection(LocalPlayer player, float partialTick) {
		return CursorCrosshairController.isActive()
				? cursorCrosshair$end
				: player.getViewVector(partialTick);
	}
}
