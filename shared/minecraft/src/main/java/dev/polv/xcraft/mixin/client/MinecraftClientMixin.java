package dev.polv.xcraft.mixin.client;

import dev.polv.xcraft.client.LocalClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void xcraft$menuTick(CallbackInfo ci) {
        LocalClient.tick((Minecraft) (Object) this);
    }
}
