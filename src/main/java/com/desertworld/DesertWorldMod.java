package com.desertworld;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

public class DesertWorldMod implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("desertworld");

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            try {
                ServerWorld w = server.getOverworld();
                if (!(w.getChunkManager().getChunkGenerator() instanceof FlatChunkGenerator)) return;
                if (!w.getBiome(new BlockPos(0, 64, 0)).matchesKey(BiomeKeys.DESERT)) return;
                Path flag = server.getSavePath(WorldSavePath.ROOT).resolve("desertworld_built.flag");
                if (Files.exists(flag)) return;
                LOGGER.info("Building Desert World scene (first load, may take a while)...");
                new SceneBuilder(w).build();
                Files.writeString(flag, "ok");
                LOGGER.info("Desert World scene finished.");
            } catch (Exception e) {
                LOGGER.error("Desert World build failed", e);
            }
        });
    }
}
