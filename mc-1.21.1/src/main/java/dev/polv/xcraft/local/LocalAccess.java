package dev.polv.xcraft.local;

import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Access is checked against server-owned identities, never a client supplied player name. */
public final class LocalAccess {
    private LocalAccess() {}

    public static boolean allowed(MinecraftServer server, UUID playerId) {
        if (server == null || server.isDedicatedServer() || !server.isSingleplayer()) return false;
        var owner = server.getSingleplayerProfile();
        if (owner == null || !owner.getId().equals(playerId)) return false;
        ServerPlayer player = server.getPlayerList().getPlayer(playerId);
        return player != null && server.isSingleplayerOwner(player.getGameProfile());
    }
}
