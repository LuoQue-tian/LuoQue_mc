package dev.polv.xcraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
public final class GameBridge {
    private GameBridge() {}
    public static boolean hasBlock(String id) { return BuiltInRegistries.BLOCK.containsKey(Identifier.parse(id)); }
    public static CreativeModeTab creativeTab(String name) { return BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Identifier.withDefaultNamespace(name)); }
    public static java.util.Set<String> blockTags(net.minecraft.world.level.block.Block block) {
        return block.defaultBlockState().typeHolder().tags().map(t -> t.location().toString()).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }
}
