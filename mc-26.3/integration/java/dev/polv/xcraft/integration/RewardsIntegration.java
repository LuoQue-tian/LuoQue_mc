package dev.polv.xcraft.integration;

import dev.polv.xcraft.Xcraft;
import dev.polv.xcraft.config.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Optional development fixture: uses real loot/pickup methods, no commands. Restores all settings. */
public final class RewardsIntegration {
    private static final AtomicBoolean started = new AtomicBoolean();
    public static void tick(Minecraft client) {
        if (client.player == null || client.getSingleplayerServer() == null || !started.compareAndSet(false, true)) return;
        var server = client.getSingleplayerServer();
        UUID id = client.player.getUUID();
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null) return;
            int global = XcraftConfig.get(Multiplier.MOBS), category = XcraftConfig.get(Multiplier.PASSIVE), xp = XcraftConfig.get(Multiplier.XP);
            Integer specific = XcraftConfig.override(Overrides.MOB, "chicken");
            try {
                XcraftConfig.setOverride(Overrides.MOB, "chicken", 0);
                XcraftConfig.set(Multiplier.PASSIVE, 0);
                XcraftConfig.set(Multiplier.MOBS, 1);
                check(chicken(player) == 1, "Vanilla chicken loot must be 1");
                XcraftConfig.set(Multiplier.MOBS, 3);
                check(chicken(player) == 3, "Global x3 chicken loot must be 3");
                XcraftConfig.set(Multiplier.PASSIVE, 2);
                check(chicken(player) == 2, "Category must override global");
                XcraftConfig.setOverride(Overrides.MOB, "chicken", 4);
                check(chicken(player) == 4, "Specific must override category");
                Xcraft.LOGGER.info("REWARDS_INTEGRATION PASS real player-killed chicken loot: default=1, global=3, category=2, specific=4");
                pickup(player, 1, 5);
                pickup(player, 3, 15);
                Xcraft.LOGGER.info("REWARDS_INTEGRATION PASS real XP orb pickup: x1=5, x3=15; player inventory and XP restored");
            } catch (Throwable e) { Xcraft.LOGGER.error("REWARDS_INTEGRATION FAILED", e); }
            finally {
                XcraftConfig.set(Multiplier.MOBS, global);
                XcraftConfig.set(Multiplier.PASSIVE, category);
                XcraftConfig.set(Multiplier.XP, xp);
                XcraftConfig.setOverride(Overrides.MOB, "chicken", specific == null ? 0 : specific);
            }
        });
    }
    private static int chicken(ServerPlayer player) {
        var level = player.level();
        var chicken = (net.minecraft.world.entity.Mob) net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse("minecraft:chicken")).create(level, EntitySpawnReason.COMMAND);
        check(chicken != null, "Cannot construct chicken fixture");
        chicken.setPos(player.getX(), player.getY() + 5, player.getZ());
        chicken.setNoAi(true);
        var area = chicken.getBoundingBox().inflate(3);
        Set<UUID> existing = new HashSet<>();
        for (var item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area)) existing.add(item.getUUID());
        try {
            level.addFreshEntity(chicken);
            check(chicken.hurtServer(level, level.damageSources().playerAttack(player), 1000.0f), "Real player kill must succeed");
            int count = 0;
            for (var item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area)) {
                if (existing.contains(item.getUUID())) continue;
                check(item.getItem().getCount() <= item.getItem().getMaxStackSize(), "Illegal mob stack size");
                if (item.getItem().is(Items.CHICKEN)) count += item.getItem().getCount();
                item.discard();
            }
            return count;
        } finally { chicken.discard(); }
    }
    private static void pickup(ServerPlayer player, int multiplier, int expected) {
        int total = player.totalExperience, level = player.experienceLevel, delay = player.takeXpDelay;
        float progress = player.experienceProgress;
        Map<EquipmentSlot, ItemStack> equipment = new EnumMap<>(EquipmentSlot.class);
        ExperienceOrb orb = null;
        try {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                equipment.put(slot, player.getItemBySlot(slot).copy()); player.setItemSlot(slot, ItemStack.EMPTY);
            }
            XcraftConfig.set(Multiplier.XP, multiplier);
            player.takeXpDelay = 0;
            orb = new ExperienceOrb(player.level(), player.getX(), player.getY(), player.getZ(), 5);
            orb.playerTouch(player);
            check(player.totalExperience - total == expected, "Expected XP " + expected + ", got " + (player.totalExperience - total));
        } finally {
            if (orb != null) orb.discard();
            player.totalExperience = total; player.experienceLevel = level;
            player.experienceProgress = progress; player.takeXpDelay = delay;
            equipment.forEach(player::setItemSlot);
        }
    }
    private static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
}
