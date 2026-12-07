package dev.polv.xcraft.integration;

import dev.polv.xcraft.Xcraft;
import dev.polv.xcraft.client.VanillaCategories;
import dev.polv.xcraft.client.VanillaCategories.Category;
import dev.polv.xcraft.config.Overrides;
import dev.polv.xcraft.config.XcraftConfig;
import dev.polv.xcraft.local.LocalAccess;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Test-only companion. Never packaged into the distributable mod. No commands are sent. */
public final class MenuIntegration {
    private static final AtomicBoolean queued = new AtomicBoolean();
    private static int ticks;
    private static boolean categoriesChecked;
    private static boolean baseline, multiplied, restored, failed;

    public static void tick(Minecraft client) {
        if (++ticks % 40 != 0 || client.player == null || failed || restored) return;
        if (!categoriesChecked && client.level != null) {
            try {
                VanillaCategories c = new VanillaCategories(client.level);
                check(c.contains(Category.NATURAL, Items.NETHER_QUARTZ_ORE), "Quartz ore must be natural");
                check(!c.contains(Category.BUILDING, Items.NETHER_QUARTZ_ORE), "Quartz ore must not be a building block");
                check(c.contains(Category.BUILDING, Items.QUARTZ_BLOCK), "Quartz block must be building");
                check(c.contains(Category.COLORED, net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("minecraft:white_wool"))), "White wool must be colored");
                check(c.contains(Category.FUNCTIONAL, Items.CHEST), "Chest must be functional");
                check(c.contains(Category.REDSTONE, Items.PISTON), "Piston must be redstone");
                categoriesChecked = true;
                Xcraft.LOGGER.info("XCRAFT_INTEGRATION PASS native categories: quartz ore, quartz block, wool, chest, piston");
            } catch (Throwable e) { failed = true; Xcraft.LOGGER.error("XCRAFT_INTEGRATION FAILED categories", e); return; }
        }
        MinecraftServer server = client.getSingleplayerServer();
        if (server == null || !queued.compareAndSet(false, true)) return;
        UUID id = client.player.getUUID();
        server.execute(() -> {
            try {
                ServerPlayer player = server.getPlayerList().getPlayer(id);
                if (player == null) return;
                int rule = XcraftConfig.override(Overrides.BLOCK, "minecraft:nether_quartz_ore") == null ? 1 :
                    XcraftConfig.override(Overrides.BLOCK, "minecraft:nether_quartz_ore");
                if (!baseline && rule == 1) {
                    check(!player.isCreative(), "Player must be survival");
                    check(!Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(player.createCommandSourceStack()), "Cheats/OP must remain disabled");
                    check(LocalAccess.allowed(server, id), "Local owner must be accepted");
                    check(!LocalAccess.allowed(server, UUID.randomUUID()), "Other UUID must be rejected");
                    breakQuartz(player, server, 1);
                    baseline = true;
                    Xcraft.LOGGER.info("XCRAFT_INTEGRATION PASS baseline: survival, no cheats, owner-only, real block break = 1 quartz");
                } else if (baseline && !multiplied && rule == 64) {
                    check(!Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(player.createCommandSourceStack()), "Menu must not grant OP");
                    breakQuartz(player, server, 64);
                    multiplied = true;
                    Xcraft.LOGGER.info("XCRAFT_INTEGRATION PASS menu-saved x64: real block break = 64 quartz, legal stacks, cheats still disabled");
                } else if (multiplied && rule == 1) {
                    breakQuartz(player, server, 1);
                    restored = true;
                    Xcraft.LOGGER.info("XCRAFT_INTEGRATION PASS restored: real block break = 1 quartz; ALL CHECKS PASSED");
                }
            } catch (Throwable e) {
                failed = true;
                Xcraft.LOGGER.error("XCRAFT_INTEGRATION FAILED", e);
            } finally { queued.set(false); }
        });
    }

    private static void breakQuartz(ServerPlayer player, MinecraftServer server, int expected) {
        var level = server.overworld();
        BlockPos pos = player.blockPosition().above(5);
        for (int offset = 5; offset <= 24 && !level.getBlockState(pos).isAir(); offset++)
            pos = player.blockPosition().above(offset);
        check(level.getBlockState(pos).isAir(), "No safe empty test position found");
        ItemStack hand = player.getMainHandItem().copy();
        AABB area = new AABB(pos).inflate(2);
        Set<UUID> existing = new HashSet<>();
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, area)) existing.add(item.getUUID());
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
            level.setBlockAndUpdate(pos, Blocks.NETHER_QUARTZ_ORE.defaultBlockState());
            check(player.gameMode.destroyBlock(pos), "Actual survival block destruction must succeed");
            int count = 0;
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, area)) {
                if (existing.contains(item.getUUID()) || !item.getItem().is(Items.QUARTZ)) continue;
                check(item.getItem().getCount() <= item.getItem().getMaxStackSize(), "No oversized item stack");
                count += item.getItem().getCount();
                item.discard();
            }
            check(count == expected, "Expected " + expected + " quartz, got " + count);
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, hand);
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }

    private static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
}
