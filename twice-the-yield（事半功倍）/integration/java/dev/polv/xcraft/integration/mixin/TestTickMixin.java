package dev.polv.xcraft.integration.mixin;

import dev.polv.xcraft.integration.MenuIntegration;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class TestTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void xcraft$integration(CallbackInfo ci) { dev.polv.xcraft.integration.RegressionIntegration.tick((Minecraft) (Object) this); dev.polv.xcraft.integration.RewardsIntegration.tick((Minecraft) (Object) this); dev.polv.xcraft.integration.BatchIntegration.tick((Minecraft) (Object) this); }
}
