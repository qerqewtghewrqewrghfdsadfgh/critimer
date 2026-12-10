package com.example.critimer.mixin;

import com.example.critimer.Critimer;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    // Runs after vanilla decides whether to sprint and before the state is sent to the server.
    @Inject(method = "aiStep", at = @At("TAIL"))
    private void critimer$releaseSprint(CallbackInfo ci) {
        if (Critimer.suppressSprint) {
            ((LocalPlayer) (Object) this).setSprinting(false);
        }
    }
}
