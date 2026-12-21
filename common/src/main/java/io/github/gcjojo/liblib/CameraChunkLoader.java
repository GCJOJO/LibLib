package io.github.gcjojo.liblib;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;

// Claude Slop
public class CameraChunkLoader {
    private static final TicketType<ChunkPos> TICKET =
            TicketType.create("liblib_camera", Comparator.comparingLong(ChunkPos::toLong), 20);

    private static final int TIMEOUT_TICKS = 100;
    private static final int ENTITY_UPDATE_TICKS = 5;
    private static final int REFRESH_TICKS = 200;

    private static final class View {
        ResourceKey<Level> dimension;
        Vec3 position;
        int lastPacketTick;
    }

    private static final Map<UUID, View> VIEWS = new HashMap<>();
    private static final Map<UUID, Integer> REFRESH_UNTIL = new HashMap<>();
    private static final Set<UUID> ALLOWED = new HashSet<>();

    private CameraChunkLoader() {}

    public static void allow(ServerPlayer player) {
        ALLOWED.add(player.getUUID());
    }

    @Nullable
    public static Vec3 getCameraPosition(ServerPlayer player) {
        View view = VIEWS.get(player.getUUID());
        return view != null && view.dimension == player.level().dimension() ? view.position : null;
    }

    public static void onClientPos(ServerPlayer player, Vec3 position) {
        if(!canUse(player) || !Level.isInSpawnableBounds(BlockPos.containing(position))) return;

        View view = VIEWS.computeIfAbsent(player.getUUID(), id -> new View());
        view.dimension = player.level().dimension();
        view.position = position;
        view.lastPacketTick = player.server.getTickCount();
    }

    public static void tick(MinecraftServer server) {
        if(server.getTickCount() % ENTITY_UPDATE_TICKS == 0) updateEntities(server);

        for(UUID id : List.copyOf(VIEWS.keySet())) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if(player == null) {
                VIEWS.remove(id);
                continue;
            }
            if(server.getTickCount() - VIEWS.get(id).lastPacketTick > TIMEOUT_TICKS) {
                stop(player);
                continue;
            }

            Vec3 position = getCameraPosition(player);
            if(position == null) continue;

            ServerLevel level = player.serverLevel();
            ChunkPos center = SectionPos.of(position).chunk();
            int viewDistance = Math.clamp(player.requestedViewDistance(), 2, server.getPlayerList().getViewDistance());

            level.getChunkSource().addRegionTicket(TICKET, center, viewDistance + 2, center);
        }
    }

    public static void stop(ServerPlayer player) {
        ALLOWED.remove(player.getUUID());
        if(VIEWS.remove(player.getUUID()) != null)
            REFRESH_UNTIL.put(player.getUUID(), player.server.getTickCount() + REFRESH_TICKS);
    }

    public static void forget(ServerPlayer player) {
        ALLOWED.remove(player.getUUID());
        VIEWS.remove(player.getUUID());
        REFRESH_UNTIL.remove(player.getUUID());
    }

    private static void updateEntities(MinecraftServer server) {
        REFRESH_UNTIL.values().removeIf(end -> server.getTickCount() > end);

        Set<UUID> ids = new HashSet<>(VIEWS.keySet());
        ids.addAll(REFRESH_UNTIL.keySet());
        for(UUID id : ids) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if(player != null) player.serverLevel().getChunkSource().move(player);
        }
    }

    private static boolean canUse(ServerPlayer player) {
        return ALLOWED.contains(player.getUUID()) ||
                player.hasPermissions(2) ||
                player.server.isSingleplayerOwner(player.getGameProfile());
    }
}
