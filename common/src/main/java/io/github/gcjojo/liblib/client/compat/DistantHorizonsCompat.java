package io.github.gcjojo.liblib.client.compat;

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfigValue;
import io.github.gcjojo.liblib.client.ClientCameraManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

public final class DistantHorizonsCompat {
    private static final float MIN_RADIUS = 0.05f;
    private static float applied = -1f;

    private DistantHorizonsCompat() {};

    public static void tick(Minecraft mc) {
        if(DhApi.Delayed.configs == null) return;

        ClientLevel level = mc.level;
        if(level == null || !ClientCameraManager.isActive())
        {
            reset();
            return;
        }

        int renderDistance = mc.options.getEffectiveRenderDistance();
        int loaded = loadedRadius(level, new ChunkPos(BlockPos.containing(ClientCameraManager.getPosition())), renderDistance);

        float radius = Math.max(MIN_RADIUS, (float) loaded / renderDistance);
        if(loaded >= renderDistance - 1) radius = 1f;

        IDhApiConfigValue<Float> overdraw = DhApi.Delayed.configs.graphics().overdrawPreventionRadius();
        float user = overdraw.getTrueValue();
        radius = Math.min(radius, user >= 0f ? user : 0.9f);

        if(radius == applied) return;
        overdraw.setValue(radius);
        applied = radius;
    }

    private static void reset() {
        if(applied < 0f) return;
        DhApi.Delayed.configs.graphics().overdrawPreventionRadius().clearValue();
        applied = -1f;
    }

    private static int loadedRadius(ClientLevel level, ChunkPos center, int max) {
        for (int r = 0; r <= max; r++)
            for (int d = -r; d <= r; d++)
                if (!loaded(level, center.x + d, center.z - r) || !loaded(level, center.x + d, center.z + r)
                        || !loaded(level, center.x - r, center.z + d) || !loaded(level, center.x + r, center.z + d))
                    return Math.max(0, r - 1);
        return max;
    }

    private static boolean loaded(ClientLevel level, int x, int z) {
        return level.getChunkSource().hasChunk(x, z);
    }
}
