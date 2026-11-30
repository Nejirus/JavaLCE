package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.*;
import java.util.*;
import dev.legacyconsole.worldgen.ps4.Ps4Population.Structure;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.gen.MapGenBase;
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
  static {
    MapGenStructureIO.registerStructure(LegacyMonumentStart.class, "legacyconsole:monument155");
    MapGenStructureIO.registerStructure(LegacyIglooStart.class, "legacyconsole:igloo155");
    MapGenStructureIO.registerStructureComponent(LegacyIgloo.class, "legacyconsole:igloo155");
  }

  final World world;
  private final LegacyWorldSettings settings;
  private final LegacyBiomeProvider source;
  private final Ps4Terrain terrain;
  private final Ps4BiomeSurfaces surfaces;
  private final EnumMap<Ps4Population.Structure, MapGenStructure> features =
      new EnumMap<>(Ps4Population.Structure.class);
  private final Ps4StructurePlacement placement;
  private final int[] stronghold;

  public LegacyChunkGenerator(World world, LegacyWorldSettings settings) {
    super(world, world.getSeed(), false, "");
    this.world = world;
    this.settings = settings;
    source = (LegacyBiomeProvider) world.getBiomeProvider();
    terrain = new Ps4Terrain(seed(), size().blocks, source.layers());
    surfaces = new Ps4BiomeSurfaces(seed());
    placement = new Ps4StructurePlacement(seed(), size(), source.layers());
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
            return placement.matches(Structure.VILLAGE, x, z);
          }

          @Override
          protected StructureStart getStructureStart(int x, int z) {
            StructureStart start = super.getStructureStart(x, z);
            if (!villageFits(start)) start.readFromNBT(new NBTTagCompound());
            return start;
          }
        });
    features.put(
        Ps4Population.Structure.STRONGHOLD,
        new MapGenStronghold() {
          @Override
          protected boolean canSpawnStructureAtCoords(int x, int z) {
            return x == stronghold[0] && z == stronghold[1];
          }
        });
    features.put(
        Ps4Population.Structure.SCATTERED,
        new MapGenScatteredFeature() {
          @Override
          protected boolean canSpawnStructureAtCoords(int x, int z) {
            return placement.matches(Structure.SCATTERED, x, z);
          }

          @Override
          protected StructureStart getStructureStart(int x, int z) {
            int biome = source.layers().blockBiome(x * 16 + 8, z * 16 + 8);
            return biome == 12 || biome == 30
                ? new LegacyIglooStart(world, rand, x, z) : super.getStructureStart(x, z);
          }
        });
    features.put(
        Ps4Population.Structure.MONUMENT,
        new StructureOceanMonument() {
          @Override
          protected boolean canSpawnStructureAtCoords(int x, int z) {
            return placement.matches(Structure.MONUMENT, x, z);
          }

          @Override
          protected StructureStart getStructureStart(int x, int z) {
            return LegacyStructureHooks.withMonumentRandom(rand,
                () -> new LegacyMonumentStart(world, rand, x, z));
          }
        });
    features.put(
        Ps4Population.Structure.MANSION,
        new WoodlandMansion(this) {
          @Override
          protected boolean canSpawnStructureAtCoords(int x, int z) {
            return placement.matches(Structure.MANSION, x, z);
          }

          @Override
          protected StructureStart getStructureStart(int x, int z) {
            Random seedRandom = new Random(seed());
            long chunkSeed = seedRandom.nextLong() * x ^ seedRandom.nextLong() * z ^ seed();
            return new WoodlandMansion.Start(world, LegacyChunkGenerator.this,
                new LegacyStructureHooks.MansionRandom(chunkSeed), x, z);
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
    for (Map.Entry<Structure, MapGenStructure> entry : features.entrySet())
      if (entry.getValue().getStructureName().equals(name))
        return locate(entry.getKey(), name, pos, unexplored);
    return null;
  }

  private boolean villageFits(StructureStart start) {
    StructureBoundingBox box = start.getBoundingBox();
    int half = size().blocks / 2;
    return box.minX >= -half && box.maxX <= half && box.minZ >= -half && box.maxZ <= half;
  }

  private BlockPos locate(Structure type, String name, BlockPos origin, boolean unexplored) {
    // Include starts persisted under earlier release rules. Never regenerate a saved piece graph.
    MapGenStructureData saved = world.getPerWorldStorage() == null ? null :
        (MapGenStructureData) world.getPerWorldStorage().getOrLoadData(MapGenStructureData.class, name);
    int y = type == Structure.STRONGHOLD ? 32 : 64;
    Set<ChunkPos> candidates = new HashSet<>();
    Set<ChunkPos> existing = new HashSet<>();
    if (saved != null) {
      NBTTagCompound data = saved.getTagCompound();
      for (String key : data.getKeySet()) {
        NBTTagCompound start = data.getCompoundTag(key);
        if (!start.hasKey("ChunkX") || !start.hasKey("ChunkZ")) continue;
        int x = start.getInteger("ChunkX"), z = start.getInteger("ChunkZ");
        if (size().containsChunk(x, z)) existing.add(new ChunkPos(x, z));
      }
      candidates.addAll(existing);
    }
    int half = size().blocks / 32;
    if (type == Structure.STRONGHOLD) {
      if (existing.isEmpty()) candidates.add(new ChunkPos(stronghold[0], stronghold[1]));
    } else if (type == Structure.MINESHAFT) {
      Random random = new Random(seed());
      long xSeed = random.nextLong(), zSeed = random.nextLong();
      for (int x = -half; x < half; x++)
        for (int z = -half; z < half; z++) {
          random.setSeed(xSeed * x ^ zSeed * z ^ seed());
          random.nextInt();
          if (random.nextDouble() < .004 && random.nextInt(80) < Math.max(Math.abs(x), Math.abs(z)))
            candidates.add(new ChunkPos(x, z));
        }
    } else {
      int spacing = placement.spacing(type);
      int min = Math.floorDiv(-half, spacing), max = Math.floorDiv(half - 1, spacing);
      for (int x = min; x <= max; x++)
        for (int z = min; z <= max; z++) {
          ChunkPos candidate = placement.cell(type, x, z);
          if (candidate != null) candidates.add(candidate);
        }
    }
    List<ChunkPos> ordered = new ArrayList<>(candidates);
    ordered.sort(Comparator.comparingDouble((ChunkPos c) -> c.getBlock(8, y, 8).distanceSq(origin))
        .thenComparingInt(c -> c.chunkXPos).thenComparingInt(c -> c.chunkZPos));
    for (ChunkPos candidate : ordered) {
      int x = candidate.chunkXPos, z = candidate.chunkZPos;
      if (unexplored && world.isChunkGeneratedAt(x, z)) continue;
      if (!existing.contains(candidate)) {
        // Already generated chunks from an older release may have no start at the new position.
        if (world.getChunkProvider() != null && world.isChunkGeneratedAt(x, z)) continue;
        if (type == Structure.VILLAGE || type == Structure.MANSION) {
          Random random = new Random();
          MapGenBase.setupChunkSeed(seed(), random, x, z);
          random.nextInt();
          if (type == Structure.VILLAGE) {
            StructureStart start = new MapGenVillage.Start(world, random, x, z, 0);
            if (!start.isSizeableStructure() || !villageFits(start)) continue;
          } else {
            int rotation = LegacyStructureHooks.mansionRotation(random, 4, world, x, z);
            int dx = rotation == 1 || rotation == 2 ? -5 : 5;
            int dz = rotation == 2 || rotation == 3 ? -5 : 5;
            ChunkPrimer primer = new ChunkPrimer();
            setBlocksInChunk(x, z, primer);
            if (Math.min(Math.min(primer.findGroundBlockIdx(7, 7), primer.findGroundBlockIdx(7 + dx, 7)),
                Math.min(primer.findGroundBlockIdx(7, 7 + dz), primer.findGroundBlockIdx(7 + dx, 7 + dz))) < 60)
              continue;
          }
        }
      }
      return candidate.getBlock(8, y, 8);
    }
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
