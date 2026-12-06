package dev.polv.xcraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** Loaded exclusively by client mixins; no Fabric API or extra GUI library is required. */
public final class LocalClient {
    private static KeyMapping menu;
    private LocalClient() {}

    public static KeyMapping key() {
        if (menu == null) menu = new KeyMapping("key.xcraft.local_menu", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F12, KeyMapping.Category.MISC);
        return menu;
    }

    public static void tick(Minecraft client) {
        while (key().consumeClick()) {
            if (client.screen == null && client.player != null && client.isLocalServer()
                && client.getSingleplayerServer() != null) client.setScreen(new LocalMenu());
        }
    }
}
