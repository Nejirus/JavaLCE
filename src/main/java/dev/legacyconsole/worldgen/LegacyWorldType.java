package dev.legacyconsole.worldgen;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.*;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.chunk.IChunkGenerator;

/** The registered name is the native, persisted WorldType identifier. */
public final class LegacyWorldType extends WorldType {
  public static final LegacyWorldType INSTANCE = new LegacyWorldType();

  private LegacyWorldType() {
    super("legacy");
  }

  public static boolean isLegacy(World world) {
    return world != null && world.getWorldInfo().getTerrainType() == INSTANCE;
  }

  public static boolean isOverworld(World world) {
    return isLegacy(world) && world.provider.getDimension() == 0;
  }

  @Override
  public BiomeProvider getBiomeProvider(World world) {
    return new LegacyBiomeProvider(
        world.getSeed(), LegacyWorldSettings.parse(world.getWorldInfo().getGeneratorOptions()));
  }

  @Override
  public IChunkGenerator getChunkGenerator(World world, String options) {
    return new LegacyChunkGenerator(world, LegacyWorldSettings.parse(options));
  }

  @Override
  public int getMinimumSpawnHeight(World world) {
    return 64;
  }

  @Override
  public int getSpawnFuzz(WorldServer world, MinecraftServer server) {
    return 0;
  }

  @Override
  public double getHorizon(World world) {
    return 63.0;
  }
}
