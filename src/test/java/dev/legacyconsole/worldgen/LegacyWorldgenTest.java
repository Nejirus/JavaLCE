package dev.legacyconsole.worldgen;

import static org.junit.Assert.*;

import dev.legacyconsole.crafting.LegacyMaps;
import dev.legacyconsole.worldgen.ps4.*;
import dev.legacyconsole.worldgen.ps4.layers.Ps4Layers;
import java.util.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.*;
import net.minecraft.profiler.Profiler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.chunk.*;
import net.minecraft.world.storage.*;
import org.junit.*;

public class LegacyWorldgenTest {
  @BeforeClass
  public static void bootstrap() {
    Bootstrap.register();
  }

  @Test
  public void nativeLevelDatReaderRestoresEveryLegacyOption() {
    for (Ps4WorldSize size : Ps4WorldSize.values())
      for (Ps4BiomeScale scale : Ps4BiomeScale.values()) {
        LegacyWorldSettings options = new LegacyWorldSettings(size, scale);
        WorldInfo original =
            new WorldInfo(
                new WorldSettings(
                        -847233189110L, GameType.SURVIVAL, true, false, LegacyWorldType.INSTANCE)
                    .setGeneratorOptions(options.toJson()),
                "Legacy test");
        net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
        tag.setString("generatorName", original.getTerrainType().getName());
        tag.setString("generatorOptions", original.getGeneratorOptions());
        tag.setLong("RandomSeed", original.getSeed());
        WorldInfo loaded = new WorldInfo(tag);
        assertSame(LegacyWorldType.INSTANCE, loaded.getTerrainType());
        LegacyWorldSettings actual = LegacyWorldSettings.parse(loaded.getGeneratorOptions());
        assertSame(size, actual.size);
        assertSame(scale, actual.scale);
        assertEquals(-847233189110L, loaded.getSeed());
      }
  }

  @Test
  public void explicitZeroAndTextSeedsArePreserved() {
    assertEquals(0, LegacyWorldSettings.explicitSeed("0"));
    assertEquals(-7, LegacyWorldSettings.explicitSeed("-7"));
    assertEquals("PS4".hashCode(), LegacyWorldSettings.explicitSeed("PS4"));
  }

  @Test
  public void preAquaticLayersEmitOnlySupportedBiomes() {
    for (Ps4WorldSize size : Ps4WorldSize.values())
      for (Ps4BiomeScale scale : Ps4BiomeScale.values())
        for (long seed : new long[] {0, 1, -12345, 8675309}) {
          Ps4Layers layers = new Ps4Layers(seed, size.blocks, scale.ordinal());
          for (int id :
              layers.quartArea(
                  -size.blocks / 8, -size.blocks / 8, size.blocks / 4, size.blocks / 4)) {
            assertTrue(
                "seed=" + seed + " unsupported biome " + id, LegacyBiomeProvider.supported(id));
            assertNotNull(LegacyBiomeProvider.resolve(id));
          }
        }
  }

  @Test
  public void nativeChunksHaveBedrockSeaLevelAndCorrectBiomeColumns() {
    for (long seed : new long[] {0, 12345, -23456}) {
      TestWorld world = new TestWorld(seed, Ps4WorldSize.CLASSIC);
      LegacyChunkGenerator generator = new LegacyChunkGenerator(world, world.settings);
      for (int[] at : new int[][] {{0, 0}, {-4, 7}, {12, -10}}) {
        Chunk chunk = generator.provideChunk(at[0], at[1]);
        int[] ids = generator.source().layers().blockArea(at[0] * 16, at[1] * 16, 16, 16);
        for (int i = 0; i < 256; i++) assertEquals(ids[i], chunk.getBiomeArray()[i] & 255);
        for (int x = 0; x < 16; x++)
          for (int z = 0; z < 16; z++) {
            assertSame(Blocks.BEDROCK, chunk.getBlockState(x, 0, z).getBlock());
            for (int y = 128; y < 256; y++)
              assertSame(Blocks.AIR, chunk.getBlockState(x, y, z).getBlock());
          }
      }
    }
  }

  @Test
  public void finiteBordersAreOriginCenteredAndOutsideChunksStayOcean() {
    for (Ps4WorldSize size : Ps4WorldSize.values()) {
      TestWorld world = new TestWorld(0, size);
      LegacyWorldEvents.applyBorder(world, size);
      assertEquals(size.minBlock(), world.getWorldBorder().minX(), 0);
      assertEquals(size.maxBlockExclusive(), world.getWorldBorder().maxZ(), 0);
      assertTrue(size.containsBlock(size.minBlock(), size.minBlock()));
      assertFalse(size.containsBlock(size.maxBlockExclusive(), 0));
      LegacyChunkGenerator generator = new LegacyChunkGenerator(world, world.settings);
      Chunk chunk = generator.provideChunk(size.blocks / 32, 0);
      for (int y = 0; y < 256; y++)
        assertSame(
            y <= 53 ? Blocks.STONE : y < 63 ? Blocks.WATER : Blocks.AIR,
            chunk.getBlockState(0, y, 0).getBlock());
    }
  }

  @Test
  public void nativeStructureClipsStopAtTheFiniteWriteBoundary() {
    for (Ps4WorldSize size : Ps4WorldSize.values()) {
      int half = size.blocks / 32;
      net.minecraft.world.gen.structure.StructureBoundingBox clip =
          LegacyStructurePopulation.clip(size, half - 1, half - 1);
      assertEquals(size.maxBlockExclusive() - 1, clip.maxX);
      assertEquals(size.maxBlockExclusive() - 1, clip.maxZ);
      clip = LegacyStructurePopulation.clip(size, -half, -half);
      assertTrue(clip.minX >= size.minBlock());
      assertTrue(clip.minZ >= size.minBlock());
    }
  }

  @Test
  public void ps4MapGridUsesTiesAwayFromZeroAndClassicInset() {
    assertEquals(0, LegacyMaps.center(0, 3));
    assertEquals(-1024, LegacyMaps.center(-512, 3));
    assertEquals(1024, LegacyMaps.center(512, 3));
    assertEquals(0, LegacyMaps.center(-511.99, 3));
    assertEquals(-64, LegacyMaps.center(-1, 0));
    assertEquals(64, LegacyMaps.center(0, 0));
    assertEquals(10, (1024 - Ps4WorldSize.CLASSIC.blocks) / 2 / 8);
  }

  @Test
  public void spawnSelectionRetainsTheConsoleReservoirAndWorldBounds() {
    int[] biomes = new int[129 * 129];
    Arrays.fill(biomes, 0);
    biomes[0] = 1;
    biomes[biomes.length - 1] = 4;
    int[] a = Ps4Spawn.select(new Random(77), 864, biomes, (x, z) -> true);
    int[] b = Ps4Spawn.select(new Random(77), 864, biomes, (x, z) -> true);
    assertArrayEquals(a, b);
    assertTrue(Ps4WorldSize.CLASSIC.containsBlock(a[0], a[1]));
    assertFalse(Ps4BalancedSeed.shouldSearch(true, true, "0"));
    assertTrue(Ps4BalancedSeed.shouldSearch(true, true, ""));
  }

  @Test
  public void villageLocatorFindsTheNearestActualFiniteGenerationCandidate() throws Exception {
    int found = 0;
    for (Ps4WorldSize size : new Ps4WorldSize[] {Ps4WorldSize.CLASSIC, Ps4WorldSize.LARGE})
      for (long seed : new long[] {0, 12345, -23456}) {
        TestWorld world = new TestWorld(seed, size, true);
        LegacyChunkGenerator generator = new LegacyChunkGenerator(world, world.settings);
        java.lang.reflect.Field field = LegacyChunkGenerator.class.getDeclaredField("features");
        field.setAccessible(true);
        Object village = ((Map<?, ?>) field.get(generator)).get(Ps4Population.Structure.VILLAGE);
        java.lang.reflect.Method eligible =
            village.getClass().getDeclaredMethod("canSpawnStructureAtCoords", int.class, int.class);
        eligible.setAccessible(true);
        BlockPos nearest = null;
        double distance = Double.MAX_VALUE;
        int half = size.blocks / 32;
        for (int x = -half; x < half; x++)
          for (int z = -half; z < half; z++)
            if ((Boolean) eligible.invoke(village, x, z)) {
              BlockPos candidate = new BlockPos(x * 16 + 8, 64, z * 16 + 8);
              double d = candidate.distanceSq(BlockPos.ORIGIN);
              if (d < distance) {
                distance = d;
                nearest = candidate;
              }
            }
        assertEquals(
            "seed=" + seed + " size=" + size,
            nearest,
            generator.getStrongholdGen(world, "Village", BlockPos.ORIGIN, false));
        if (nearest != null) found++;
      }
    assertTrue("includes worlds with villages", found > 0);
  }

  static final class TestWorld extends World {
    final LegacyWorldSettings settings;

    TestWorld(long seed, Ps4WorldSize size) {
      this(seed, size, false);
    }

    TestWorld(long seed, Ps4WorldSize size, boolean structures) {
      super(
          new SaveHandlerMP(),
          new WorldInfo(
              new WorldSettings(
                      seed, GameType.SURVIVAL, structures, false, LegacyWorldType.INSTANCE)
                  .setGeneratorOptions(new LegacyWorldSettings(size, Ps4BiomeScale.SMALL).toJson()),
              "test"),
          new WorldProviderSurface(),
          new Profiler(),
          false);
      settings = new LegacyWorldSettings(size, Ps4BiomeScale.SMALL);
      provider.setWorld(this);
    }

    protected IChunkProvider createChunkProvider() {
      return null;
    }

    protected boolean isChunkLoaded(int x, int z, boolean empty) {
      return false;
    }

    public IBlockState getBlockState(BlockPos pos) {
      return Blocks.STONE.getDefaultState();
    }
  }
}
