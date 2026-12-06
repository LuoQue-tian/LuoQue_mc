package dev.polv.xcraft.client;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

/** Uses the game's own tab contents, so classifications do not depend on translated names. */
public final class VanillaCategories {
    public enum Category {
        ALL("all", null), BUILDING("building", "building_blocks"),
        COLORED("colored", "colored_blocks"), NATURAL("natural", "natural_blocks"),
        FUNCTIONAL("functional", "functional_blocks"), REDSTONE("redstone", "redstone_blocks");

        public final String key;
        private final String tab;
        Category(String key, String tab) { this.key = key; this.tab = tab; }
    }

    private final Map<Category, Set<Item>> contents = new EnumMap<>(Category.class);

    public VanillaCategories(ClientLevel level) {
        CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), false, level.registryAccess());
        for (Category category : Category.values()) {
            Set<Item> items = new HashSet<>();
            if (category.tab != null) {
                CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(
                    Identifier.withDefaultNamespace(category.tab));
                if (tab != null) tab.getDisplayItems().forEach(stack -> items.add(stack.getItem()));
            }
            contents.put(category, Set.copyOf(items));
        }
    }

    public boolean contains(Category category, Item item) {
        return category == Category.ALL || contents.get(category).contains(item);
    }
}
