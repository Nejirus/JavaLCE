package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.layers.Ps4Layers;
import java.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.*;

/** Native 1.11.2 biome IDs retain the original pre-aquatic PS4 numeric IDs. */
public final class LegacyBiomeProvider extends BiomeProvider {
  final Ps4WorldSize size;
  private final Ps4Layers layers;
  private final List<Biome> spawnBiomes;

  public LegacyBiomeProvider(long seed, LegacyWorldSettings options) {
    size = options.size;
    layers = new Ps4Layers(seed, options.size.blocks, options.scale.ordinal());
    List<Biome> allowed = new ArrayList<>();
    for (int id : new int[] {4, 5, 1, 19, 18, 21, 22}) allowed.add(resolve(id));
    spawnBiomes = Collections.unmodifiableList(allowed);
  }

  public Ps4Layers layers() {
    return layers;
  }

  public static Biome resolve(int id) {
    if (!supported(id)) throw new IllegalArgumentException("Unsupported pre-aquatic biome: " + id);
    Biome result = Biome.getBiome(id);
    if (result == null) throw new IllegalStateException("Missing 1.11.2 biome: " + id);
    return result;
  }

  public static boolean supported(int id) {
    return id >= 0 && id <= 39 || id == 127 || id >= 129 && id <= 167;
  }

  @Override
  public List<Biome> getBiomesToSpawnIn() {
    return spawnBiomes;
  }

  @Override
  public Biome getBiome(BlockPos pos) {
    return resolve(layers.blockBiome(pos.getX(), pos.getZ()));
  }

  @Override
  public Biome getBiome(BlockPos pos, Biome fallback) {
    return getBiome(pos);
  }

  private Biome[] convert(Biome[] result, int[] ids) {
    if (result == null || result.length < ids.length) result = new Biome[ids.length];
    for (int i = 0; i < ids.length; i++) result[i] = resolve(ids[i]);
    return result;
  }

  @Override
  public Biome[] getBiomesForGeneration(Biome[] result, int x, int z, int width, int height) {
    return convert(result, layers.quartArea(x, z, width, height));
  }

  @Override
  public Biome[] getBiomes(Biome[] result, int x, int z, int width, int height) {
    return getBiomes(result, x, z, width, height, false);
  }

  @Override
  public Biome[] getBiomes(Biome[] result, int x, int z, int width, int height, boolean cache) {
    return convert(result, layers.blockArea(x, z, width, height));
  }

  @Override
  public boolean areBiomesViable(int x, int z, int radius, List<Biome> allowed) {
    int minX = (x - radius) >> 2,
        minZ = (z - radius) >> 2,
        maxX = (x + radius) >> 2,
        maxZ = (z + radius) >> 2;
    for (int id : layers.quartArea(minX, minZ, maxX - minX + 1, maxZ - minZ + 1))
      if (!allowed.contains(resolve(id))) return false;
    return true;
  }

  @Override
  public BlockPos findBiomePosition(int x, int z, int radius, List<Biome> allowed, Random random) {
    int minX = (x - radius) >> 2,
        minZ = (z - radius) >> 2,
        w = ((x + radius) >> 2) - minX + 1,
        h = ((z + radius) >> 2) - minZ + 1;
    int[] ids = layers.quartArea(minX, minZ, w, h);
    BlockPos found = null;
    int selected = 0;
    for (int i = 0; i < ids.length; i++)
      if (allowed.contains(resolve(ids[i]))
          && (found == null || random.nextInt(selected + 1) == 0)) {
        found = new BlockPos((minX + i % w) * 4, 0, (minZ + i / w) * 4);
        selected++;
      }
    return found;
  }

  @Override
  public void cleanupCache() {}
}
