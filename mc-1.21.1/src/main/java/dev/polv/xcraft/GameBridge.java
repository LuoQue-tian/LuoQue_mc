package dev.polv.xcraft;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

/** Minecraft 1.21.1 registry adapters used by the shared menus. */
public final class GameBridge {
    private GameBridge() {}
    public static boolean hasBlock(String id) { return BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(id)); }
    public static CreativeModeTab creativeTab(String name) {
        return BuiltInRegistries.CREATIVE_MODE_TAB.get(ResourceLocation.withDefaultNamespace(name));
    }
    public static java.util.Set<String> blockTags(net.minecraft.world.level.block.Block block) {
        return block.defaultBlockState().getTags().map(t -> t.location().toString()).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }
}
