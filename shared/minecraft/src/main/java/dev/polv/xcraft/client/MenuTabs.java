package dev.polv.xcraft.client;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class MenuTabs {
    static List<Button> create(int width, int active, Consumer<Screen> open) {
        int full = Math.min(580, width - 24), left = (width - full) / 2, size = (full - 8) / 3;
        String[] names = {"blocks", "mobs", "xp"};
        java.util.ArrayList<Button> result = new java.util.ArrayList<>();
        for (int i = 0; i < 3; i++) {
            final int tab = i;
            Button button = Button.builder(Component.translatable("xcraft.ui.tab." + names[i]),
                b -> open.accept(tab == 0 ? new LocalMenu() : new RewardsMenu(tab == 2)))
                .bounds(left + i * (size + 4), 40, size, 20).build();
            button.active = active != i;
            result.add(button);
        }
        return result;
    }
}
