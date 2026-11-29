package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.*;
import java.util.*;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.*;
import net.minecraft.world.gen.ChunkProviderOverworld;
import net.minecraft.world.gen.structure.*;

/**
 * 1.11.2 chunk bridge for the translated PS4 terrain, surface, air-carver and population kernels.
 * Older native structure pieces are retained; this is not a claim of complete PS4 seed parity.
 */
public final class LegacyChunkGenerator extends ChunkProviderOverworld {
  final World world;
  private final LegacyWorldSettings settings;
  private final LegacyBiomeProvider source;
  private final Ps4Terrain terrain;
  private final Ps4BiomeSurfaces surfaces;
  private final EnumMap<Ps4Population.Structure, MapGenStructure> features =
      new EnumMap<>(Ps4Population.Structure.class);
  private final int[] stronghold;

  public LegacyChunkGenerator(World world, LegacyWorldSettings settings) {
    super(world, world.getSeed(), false, "");
    this.world = world;
    this.settings = settings;
    source = (LegacyBiomeProvider) world.getBiomeProvider();
    terrain = new Ps4Terrain(seed(), size().blocks, source.layers());
    surfaces = new Ps4BiomeSurfaces(seed());
    stronghold = Ps4Stronghold.position(seed(), size().blocks, source.layers());
    features.put(
        Ps4Population.Structure.MINESHAFT,
        new MapGenMineshaft() {
          @Override
          protected boolean canSpawnStructureAtCoords(int x, int z) {
            return size().containsChunk(x, z) && super.canSpawnStructureAtCoords(x, z);
          }
        });
    features.put(
        Ps4Population.Structure.VILLAGE,
        new MapGenVillage() {
          @Override
          protected boolean canSpawnStructureAtCoords(int x, int z) {
            int spacing = size().blocks / 16 < 128 ? 16 : 22;
            Random r =
                new Random(
                    (long) Math.floorDiv(x, spacing) * 341873128712L
                        + (long) Math.floorDiv(z, spacing) * 132897987541L
                        + seed()
                        + 10387312L);
            return size().containsChunk(x, z)
                && x == Math.floorDiv(x, spacing) * spacing + r.nextInt(spacing - 7)
                && z == Math.floorDiv(z, spacing) * spacing + r.nextInt(spacing - 7)
                && source.areBiomesViable(
                    x * 16 + 8, z * 16 + 8, settings.scale.ordinal(), VILLAGE_SPAWN_BIOMES);
          }

          @Override
          public BlockPos getClosestStrongholdPos(World w, BlockPos origin, boolean unexplored) {
            this.world = w;
            int half = size().blocks / 32, spacing = size().blocks / 16 < 128 ? 16 : 22;
            BlockPos nearest = null;
            double distance = Double.MAX_VALUE;
            for (int a = Math.floorDiv(-half, spacing); a <= Math.floorDiv(half - 1, spacing); a++)
              for (int b = Math.floorDiv(-half, spacing);
                  b <= Math.floorDiv(half - 1, spacing);
                  b++) {
                Random r =
                    new Random(
                        (long) a * 341873128712L + (long) b * 132897987541L + seed() + 10387312L);
                int x = a * spacing + r.nextInt(spacing - 7),
                    z = b * spacing + r.nextInt(spacing - 7);
                if (!canSpawnStructureAtCoords(x, z) || unexplored && w.isChunkGeneratedAt(x, z))
                  continue;
                BlockPos candidate = new BlockPos(x * 16 + 8, 64, z * 16 + 8);
                double d = candidate.distanceSq(origin);
                if (d < distance) {
                  distance = d;
                  nearest = candidate;
                }
              }
            return nearest;
          }
        });
    features.put(
        Ps4Population.Structure.STRONGHOLD,
        new MapGenStronghold() {
          @Override
          protected boolean canSpawnStructureAtCoords(int x, int z) {
            return x == stronghold[0] && z == stronghold[1];
          }

          @Override
          public BlockPos getClosestStrongholdPos(World w, BlockPos pos, boolean unexplored) {
            this.world = w;
            return new BlockPos(stronghold[0] * 16 + 8, 32, stronghold[1] * 16 + 8);
          }
        });
    features.put(
        Ps4Population.Structure.SCATTERED,
        new MapGenScatteredFeature() {
          @Override
          protected boolean canSpawnStructureAtCoords(int x, int z) {
            return size().containsChunk(x, z) && super.canSpawnStructureAtCoords(x, z);
          }
        });
    features.put(
        Ps4Population.Structure.MONUMENT,
        new StructureOceanMonument() {
          @Override
          protected boolean canSpawnStructureAtCoords(int x, int z) {
            return size().containsChunk(x, z) && super.canSpawnStructureAtCoords(x, z);
          }
        });
    features.put(
        Ps4Population.Structure.MANSION,
        new WoodlandMansion(this) {
          @Override
          protected boolean canSpawnStructureAtCoords(int x, int z) {
            return size().containsChunk(x, z) && super.canSpawnStructureAtCoords(x, z);
          }
        });
  }

  public long seed() {
    return world.getSeed();
  }

  public Ps4WorldSize size() {
    return settings.size;
  }

  public LegacyBiomeProvider source() {
    return source;
  }

  public boolean structures() {
    return world.getWorldInfo().isMapFeaturesEnabled();
  }

  @Override
  public void setBlocksInChunk(int cx, int cz, ChunkPrimer primer) {
    byte[] base = terrain.baseChunk(cx, cz);
    for (int x = 0; x < 16; x++)
      for (int z = 0; z < 16; z++)
        for (int y = 0; y < 128; y++) {
          int id = base[(x * 16 + z) * 128 + y];
          if (id != 0)
            primer.setBlockState(
                x, y, z, id == 1 ? Blocks.STONE.getDefaultState() : Blocks.WATER.getDefaultState());
        }
  }

  @Override
  public void replaceBiomeBlocks(int cx, int cz, ChunkPrimer primer, Biome[] ignored) {
    if (terrain.outside(cx * 16, cz * 16)) return;
    int[][] columns = new int[256][128];
    int[] ids = source.layers().blockArea(cx * 16, cz * 16, 16, 16);
    for (int x = 0; x < 16; x++)
      for (int z = 0; z < 16; z++)
        for (int y = 0; y < 128; y++)
          columns[x * 16 + z][y] = LegacyBlockStates.encode(primer.getBlockState(x, y, z));
    double[] noise = terrain.surfaceNoise(cx, cz);
    surfaces.chunk(
        columns,
        new Random((long) cx * 341873128712L + (long) cz * 132897987541L),
        cx,
        cz,
        ids,
        noise);
    int[] packed = new int[32768];
    for (int x = 0; x < 16; x++)
      for (int z = 0; z < 16; z++)
        System.arraycopy(columns[x * 16 + z], 0, packed, (x * 16 + z) * 128, 128);
    int[] tops = Ps4BiomeSurfaces.chunkTopTiles(ids, noise);
    java.util.function.IntBinaryOperator biome =
        (x, z) ->
            x >> 4 == cx && z >> 4 == cz
                ? ids[(x & 15) + (z & 15) * 16]
                : source.layers().blockBiome(x, z);
    Ps4Carvers.carve(seed(), cx, cz, packed, biome, (x, z) -> tops[biome.applyAsInt(x, z)]);
    for (int x = 0; x < 16; x++)
      for (int z = 0; z < 16; z++)
        for (int y = 0; y < 128; y++)
          primer.setBlockState(x, y, z, LegacyBlockStates.decode(packed[(x * 16 + z) * 128 + y]));
  }

  @Override
  public Chunk provideChunk(int cx, int cz) {
    ChunkPrimer primer = new ChunkPrimer();
    setBlocksInChunk(cx, cz, primer);
    replaceBiomeBlocks(cx, cz, primer, null);
    if (structures() && size().containsChunk(cx, cz))
      for (MapGenStructure structure : features.values()) structure.generate(world, cx, cz, primer);
    Chunk chunk = new Chunk(world, primer, cx, cz);
    int[] ids = source.layers().blockArea(cx * 16, cz * 16, 16, 16);
    for (int i = 0; i < 256; i++) chunk.getBiomeArray()[i] = (byte) ids[i];
    chunk.generateSkylightMap();
    return chunk;
  }

  @Override
  public void populate(int cx, int cz) {
    if (!size().containsChunk(cx, cz)) return;
    boolean falling = net.minecraft.block.BlockFalling.fallInstantly;
    net.minecraft.block.BlockFalling.fallInstantly = true;
    try {
      LegacyPopulation.populate(this, cx, cz);
    } finally {
      net.minecraft.block.BlockFalling.fallInstantly = falling;
    }
  }

  boolean placeStructure(Ps4Population.Structure kind, Random random, int cx, int cz) {
    MapGenStructure structure = features.get(kind);
    return structure != null
        && LegacyStructurePopulation.place(structure, world, random, cx, cz, size());
  }

  @Override
  public boolean generateStructures(Chunk chunk, int x, int z) {
    return structures()
        && size().containsChunk(x, z)
        && chunk.getInhabitedTime() < 3600
        && LegacyStructurePopulation.place(
            features.get(Ps4Population.Structure.MONUMENT),
            world,
            new Random(seed() ^ ChunkPos.asLong(x, z)),
            x,
            z,
            size());
  }

  @Override
  public void recreateStructures(Chunk chunk, int x, int z) {
    if (structures() && size().containsChunk(x, z))
      for (MapGenStructure structure : features.values()) structure.generate(world, x, z, null);
  }

  @Override
  public BlockPos getStrongholdGen(World w, String name, BlockPos pos, boolean unexplored) {
    if (!structures()) return null;
    for (MapGenStructure structure : features.values())
      if (structure.getStructureName().equals(name))
        return structure.getClosestStrongholdPos(w, pos, unexplored);
    return null;
  }

  @Override
  public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType type, BlockPos pos) {
    if (structures() && type == EnumCreatureType.MONSTER) {
      MapGenScatteredFeature scattered =
          (MapGenScatteredFeature) features.get(Ps4Population.Structure.SCATTERED);
      if (scattered.isSwampHut(pos)) return scattered.getScatteredFeatureSpawnList();
      StructureOceanMonument monument =
          (StructureOceanMonument) features.get(Ps4Population.Structure.MONUMENT);
      if (monument.isPositionInStructure(world, pos))
        return monument.getScatteredFeatureSpawnList();
    }
    return world.getBiome(pos).getSpawnableList(type);
  }
}
