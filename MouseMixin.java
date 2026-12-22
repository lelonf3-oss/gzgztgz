package dev.stairloop.mixin;

import dev.stairloop.client.Autopilot;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "updateMouse", at = @At("HEAD"), cancellable = true)
    private void stairloop$lockCamera(CallbackInfo ci) {
        if (Autopilot.isActive()) ci.cancel();
    }

    @Inject(method = "onMouseButton", at = @At("HEAD"), cancellable = true)
    private void stairloop$lockButtons(CallbackInfo ci) {
        if (Autopilot.isActive() && MinecraftClient.getInstance().currentScreen == null) ci.cancel();
    }

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void stairloop$lockScroll(CallbackInfo ci) {
        if (Autopilot.isActive() && MinecraftClient.getInstance().currentScreen == null) ci.cancel();
    }
}
