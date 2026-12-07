package dev.polv.xcraft.client;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** Drawing operations used by the shared menus; each game family supplies its native backend. */
public interface MenuGraphics {
    void fill(int x1, int y1, int x2, int y2, int color);
    void drawString(Font font, String text, int x, int y, int color);
    void drawString(Font font, Component text, int x, int y, int color);
    void drawString(Font font, FormattedCharSequence text, int x, int y, int color);
    void drawCenteredString(Font font, Component text, int x, int y, int color);
    void renderItem(ItemStack item, int x, int y);
}
