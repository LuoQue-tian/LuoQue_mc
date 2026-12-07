package dev.polv.xcraft.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** Native screen lifecycle adapter for Minecraft 1.21.x. */
public abstract class MenuScreen extends Screen {
    protected MenuScreen(Component title) { super(title); }
    protected void openMenu(Screen screen) { minecraft.setScreen(screen); }
    protected Screen currentScreen() { return minecraft.screen; }
    @Override public void render(GuiGraphics graphics, int x, int y, float delta) { draw(new Canvas(graphics), x, y, delta); }
    @Override public void renderBackground(GuiGraphics graphics, int x, int y, float delta) { drawBackground(new Canvas(graphics), x, y, delta); }
    protected void draw(MenuGraphics graphics, int x, int y, float delta) { super.render(((Canvas) graphics).nativeGraphics(), x, y, delta); }
    protected void drawBackground(MenuGraphics graphics, int x, int y, float delta) { graphics.fill(0, 0, width, height, 0x99000000); }
    private record Canvas(GuiGraphics nativeGraphics) implements MenuGraphics {
        public void fill(int x1, int y1, int x2, int y2, int color) { nativeGraphics.fill(x1, y1, x2, y2, color); }
        public void drawString(Font font, String text, int x, int y, int color) { nativeGraphics.drawString(font, text, x, y, color); }
        public void drawString(Font font, Component text, int x, int y, int color) { nativeGraphics.drawString(font, text, x, y, color); }
        public void drawString(Font font, FormattedCharSequence text, int x, int y, int color) { nativeGraphics.drawString(font, text, x, y, color); }
        public void drawCenteredString(Font font, Component text, int x, int y, int color) { nativeGraphics.drawCenteredString(font, text, x, y, color); }
        public void renderItem(ItemStack item, int x, int y) { nativeGraphics.renderItem(item, x, y); }
    }
}
