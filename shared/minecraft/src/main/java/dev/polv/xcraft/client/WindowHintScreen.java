package dev.polv.xcraft.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Keep controls accessible when the game's scaled viewport is too small. */
public final class WindowHintScreen extends MenuScreen {
    public WindowHintScreen() { super(Component.translatable("xcraft.ui.title")); }
    public static boolean fits(int width, int height) { return width >= 360 && height >= 310; }
    @Override protected void init() {
        Button open = addRenderableWidget(Button.builder(Component.translatable("xcraft.ui.open_menu"),
            b -> openMenu(new LocalMenu())).bounds(width / 2 - 100, height - 58, 98, 20).build());
        open.active = fits(width, height);
        addRenderableWidget(Button.builder(Component.translatable("xcraft.ui.back"), b -> onClose())
            .bounds(width / 2 + 2, height - 58, 98, 20).build());
    }
    @Override public void drawBackground(MenuGraphics g, int x, int y, float delta) { g.fill(0, 0, width, height, 0xdd101923); }
    @Override public void draw(MenuGraphics g, int x, int y, float delta) {
        super.draw(g, x, y, delta);
        g.drawCenteredString(font, title, width / 2, 24, 0xffffffff);
        int yy = 54;
        for (var line : font.split(Component.translatable("xcraft.ui.window_hint"), Math.max(80, width - 32))) {
            g.drawString(font, line, 16, yy, 0xffb8cadd); yy += 13;
        }
    }
}
