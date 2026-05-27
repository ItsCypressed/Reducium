package me.itscypressed.test;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.server.world.ChunkTicketType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Test implements ModInitializer {

    public static final String MOD_ID = "Reduiceium";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final int COOLDOWN_TICKS = 20;
    private int tickCounter = 0;

    private final Map<UUID, ChunkPos> lastPlayerChunks = new HashMap<>(); // CPU SAVER

    @Override
    public void onInitialize() {
        LOGGER.info("Reduiceium has been loaded successfully"); // Tell that its been loaded successfully

        // Added Entity Culling
        ServerTickEvents.START_SERVER_TICK.register(server -> {

            if (server == null || server.getPlayerManager() == null) {
                return;
            }

            tickCounter++;

            if (tickCounter >= COOLDOWN_TICKS) {
                tickCounter = 0;

                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    ServerWorld world = player.getServerWorld();
                    ServerChunkManager chunkManager = world.getChunkManager();

                    int playerChunkX = player.getChunkPos().x;
                    int playerChunkZ = player.getChunkPos().z;

                    Vec3d lookVec = player.getRotationVector();

                    for (int x = playerChunkX - 12; x <= playerChunkX + 12; x++) {
                        for (int z = playerChunkZ - 12; z <= playerChunkz + 12; z++) {

                            double chunkCenterX = (x << 4) + 8;
                            double chunkCenterZ = (z << 4) + 8;

                            double dirX = chunkCenterX - player.getX();
                            double dirZ = chunkCenterZ - player.getZ();

                            double dotProduct = (dirX * lookVec.x) + (dirZ * lookVec.z);

                            if (dotProduct < 0) {
                                ChunkPos chunkPos = new ChunkPos(x, z);

                                chunkManager.removeTicket(ChunkTicketType.PLAYER, chunkPos, 31, chunkPos)
                            }
                        }
                    }
                }

                if (server.getTicks() % 1200 == 0) {
                    lastPlayerChunks.keySet().removeIf(uuid -> server.getPlayerManager().getPlayer(uuid) == null) // ALSO CPU SAVER
                }
            }
        })
    }
}
