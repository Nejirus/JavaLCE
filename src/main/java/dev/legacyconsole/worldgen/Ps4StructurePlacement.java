package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.Ps4BiomeData;
import dev.legacyconsole.worldgen.ps4.Ps4Population.Structure;
import dev.legacyconsole.worldgen.ps4.layers.Ps4Layers;
import java.util.BitSet;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.function.IntPredicate;
import net.minecraft.util.math.ChunkPos;

/** PS4 1.55 Overworld feature cells. Coordinates in this class are chunks unless specified. */
final class Ps4StructurePlacement {
  private final long seed;
  private final Ps4WorldSize size;
  private final Ps4Layers layers;
  private final boolean compact;
  private final EnumMap<Structure, Map<Long, Optional<ChunkPos>>> cells =
      new EnumMap<>(Structure.class);

  Ps4StructurePlacement(long seed, Ps4WorldSize size, Ps4Layers layers) {
    this.seed = seed;
    this.size = size;
    this.layers = layers;
    compact = size.blocks / 16 < 128;
  }

  int spacing(Structure type) {
    switch (type) {
      case VILLAGE:
      case SCATTERED: return compact ? 16 : 32;
      case MANSION: return compact ? 32 : 80;
      case MONUMENT: return 32;
      default: throw new IllegalArgumentException("No structure cell for " + type);
    }
  }

  boolean matches(Structure type, int x, int z) {
    if (!size.containsChunk(x, z)) return false;
    int spacing = spacing(type);
    ChunkPos start = cell(type, Math.floorDiv(x, spacing), Math.floorDiv(z, spacing));
    return start != null && x == start.chunkXPos && z == start.chunkZPos;
  }

  synchronized ChunkPos cell(Structure type, int gridX, int gridZ) {
    Map<Long, Optional<ChunkPos>> byCell = cells.computeIfAbsent(type, k -> new HashMap<>());
    return byCell.computeIfAbsent(ChunkPos.asLong(gridX, gridZ),
        k -> Optional.ofNullable(select(type, gridX, gridZ))).orElse(null);
  }

  private ChunkPos select(Structure type, int gridX, int gridZ) {
    int spacing = spacing(type), originX = gridX * spacing, originZ = gridZ * spacing;
    if (type == Structure.VILLAGE || type == Structure.SCATTERED) {
      ChunkPos candidate = singleCandidate(seed, gridX, gridZ, spacing,
          type == Structure.VILLAGE ? 10387312 : 14357617);
      int x = candidate.chunkXPos, z = candidate.chunkZPos;
      if (!size.containsChunk(x, z)) return null;
      int bx = x * 16 + 8, bz = z * 16 + 8;
      boolean valid = type == Structure.VILLAGE
          ? villageArea(layers, bx, bz, 0) : templeBiome(layers.blockBiome(bx, bz));
      return valid ? new ChunkPos(x, z) : null;
    }
    boolean monument = type == Structure.MONUMENT;
    Random random = regionRandom(originX, originZ, monument ? 10387313 : 10387319);
    return firstViable(random, originX, originZ, spacing - (monument ? 5 : 6),
        compact ? 60 : 40, size.blocks / 32, (x, z) -> {
          int bx = x * 16 + 8, bz = z * 16 + 8;
          if (monument)
            return area(layers, bx, bz, 8, id -> id == 24)
                && area(layers, bx, bz, 29, id -> id == 0 || id == 24 || id == 7 || id == 10 || id == 11);
          return area(layers, bx, bz, 4, id -> id == 29 || id == 157)
              && area(layers, bx, bz, 32, id -> {
                Ps4BiomeData biome = Ps4BiomeData.getBiome(id);
                return biome != null && biome.scale < .4f;
              });
        });
  }

  private Random regionRandom(int x, int z, int salt) {
    return new Random(seed + x * 341873128712L + z * 132897987541L + salt);
  }

  static ChunkPos singleCandidate(long seed, int gridX, int gridZ, int spacing, int salt) {
    Random random = new Random(seed + gridX * 341873128712L + gridZ * 132897987541L + salt);
    return new ChunkPos(gridX * spacing + random.nextInt(spacing - 8),
        gridZ * spacing + random.nextInt(spacing - 8));
  }

  interface Viable {
    boolean test(int x, int z);
  }

  static ChunkPos firstViable(Random random, int originX, int originZ, int range,
      int attempts, int half, Viable viable) {
    BitSet seen = new BitSet(range * range);
    for (int count = 0; count < Math.min(attempts, range * range); ) {
      int dx = random.nextInt(range), dz = random.nextInt(range);
      int index = dz * range + dx;
      if (seen.get(index)) continue;
      seen.set(index);
      count++;
      int x = originX + dx, z = originZ + dz;
      if (x >= 3 - half && z >= 3 - half && x < half - 3 && z < half - 3 && viable.test(x, z))
        return new ChunkPos(x, z);
    }
    return null;
  }

  static boolean villageArea(Ps4Layers layers, int x, int z, int radius) {
    return area(layers, x, z, radius, id -> id == 1 || id == 2 || id == 35 || id == 5);
  }

  private static boolean templeBiome(int id) {
    return id == 2 || id == 17 || id == 21 || id == 22 || id == 6 || id == 12 || id == 30;
  }

  private static boolean area(Ps4Layers layers, int x, int z, int radius, IntPredicate allowed) {
    int minX = (x - radius) >> 2, minZ = (z - radius) >> 2;
    int width = ((x + radius) >> 2) - minX + 1, height = ((z + radius) >> 2) - minZ + 1;
    for (int id : layers.quartArea(minX, minZ, width, height))
      if (!allowed.test(id)) return false;
    return true;
  }
}
