package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.*;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.*;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.*;

/** Native 1.11.2 block/light/tile-entity bridge around the PS4 population stream. */
final class LegacyPopulation
    implements Ps4Population.Access,
        Ps4BiomeDecorations.Access,
        Ps4TreeTrunk.Access,
        Ps4VineRules.Access,
        Ps4ScatterFeatures.Access,
        Ps4LakeFeature.Access,
        Ps4DungeonFeature.Access,
        Ps4SpringFeature.Access,
        Ps4LiquidFlow.Access,
        Ps4IceFeatures.Access,
        Ps4PumpkinFeature.Access,
        Ps4SnowAndIce.SnowAccess {
  private static final Ps4BlockMaterials MATERIALS = new Ps4BlockMaterials();
  private static final Ps4Population.Settings SETTINGS =
      new Ps4Population.Settings(
          EnumSet.of(
              Ps4Population.Structure.MINESHAFT,
              Ps4Population.Structure.VILLAGE,
              Ps4Population.Structure.STRONGHOLD,
              Ps4Population.Structure.SCATTERED,
              Ps4Population.Structure.MONUMENT,
              Ps4Population.Structure.MANSION),
          true,
          4,
          true,
          80,
          true,
          8);
  private final LegacyChunkGenerator generator;
  private final World world;
  private final int cx, cz;
  private final Ps4DirectionPlane horizontal = new Ps4DirectionPlane();
  private final Ps4LiquidFlow water = new Ps4LiquidFlow(false, horizontal),
      lava = new Ps4LiquidFlow(true, horizontal);
  private Ps4PopulationProfiles.Profile profile;
  private boolean immediate;

  private LegacyPopulation(LegacyChunkGenerator generator, int cx, int cz) {
    this.generator = generator;
    world = generator.world;
    this.cx = cx;
    this.cz = cz;
  }

  static void populate(LegacyChunkGenerator generator, int cx, int cz) {
    LegacyPopulation access = new LegacyPopulation(generator, cx, cz);
    Ps4Population.populate(generator.seed(), cx, cz, generator.structures(), SETTINGS, access);
  }

  private static BlockPos pos(int x, int y, int z) {
    return new BlockPos(x, y, z);
  }

  private boolean available(int x, int y, int z) {
    return y >= 0 && y < 256 && world.isBlockLoaded(pos(x, y, z), false);
  }

  private boolean writable(int x, int y, int z) {
    return available(x, y, z)
        && generator.size().containsBlock(x, z)
        && Math.abs((x >> 4) - cx) <= 1
        && Math.abs((z >> 4) - cz) <= 1;
  }

  private IBlockState state(int x, int y, int z) {
    return available(x, y, z) ? world.getBlockState(pos(x, y, z)) : Blocks.AIR.getDefaultState();
  }

  private Ps4Material material(int s) {
    return MATERIALS.forRegisteredBlock(s & 65535);
  }

  private boolean alias(int s, long id) {
    return Ps4BlockMaterials.alias(s & 65535) == id;
  }

  public int block(int x, int y, int z) {
    return LegacyBlockStates.encode(state(x, y, z));
  }

  public void setBlock(int x, int y, int z, int raw, int flags) {
    if (writable(x, y, z))
      world.setBlockState(pos(x, y, z), LegacyBlockStates.decode(raw), flags & ~1);
  }

  public int height(int x, int z) {
    return available(x, 0, z) ? world.getHeight(x, z) : 0;
  }

  public int height(int x, int y, int z) {
    return height(x, z);
  }

  public int heightXZ(int x, int z) {
    return height(x, z);
  }

  public int topSolidOrLiquid(int x, int y, int z) {
    return available(x, 0, z) ? world.getTopSolidOrLiquidBlock(pos(x, 0, z)).getY() : 0;
  }

  public int seaLevel() {
    return 63;
  }

  public boolean empty(int x, int y, int z) {
    return (block(x, y, z) & 65535) == 0;
  }

  public boolean solid(int s) {
    return material(s).solid();
  }

  public boolean liquid(int s) {
    return material(s).liquid();
  }

  public boolean replaceable(int s) {
    return material(s).replaceable();
  }

  public boolean airMaterial(int s) {
    return alias(s, 0x14188d0L);
  }

  public boolean leavesMaterial(int s) {
    return alias(s, 0x14187a0L);
  }

  public boolean waterMaterial(int s) {
    return alias(s, 0x1418330L);
  }

  public boolean lavaMaterial(int s) {
    return alias(s, 0x1418328L);
  }

  public boolean iceMaterial(int s) {
    return alias(s, 0x14188e8L);
  }

  public boolean vineMaterial(int s) {
    return alias(s, 0x1419000L);
  }

  public boolean dirtMaterial(int s) {
    return alias(s, 0x14188f0L);
  }

  public boolean grassMaterial(int s) {
    return alias(s, 0x1418fe0L);
  }

  public boolean waterFluid(int x, int y, int z) {
    return waterMaterial(block(x, y, z));
  }

  public boolean solidRender(int s) {
    return LegacyBlockStates.decode(s).isOpaqueCube();
  }

  public boolean solidBlocking(int s) {
    return material(s).solidBlocking();
  }

  public boolean solidBlocking(int x, int y, int z, boolean unloaded) {
    return available(x, y, z) ? solidBlocking(block(x, y, z)) : unloaded;
  }

  public int skyLight(int x, int y, int z) {
    return available(x, y, z) ? world.getLightFor(EnumSkyBlock.SKY, pos(x, y, z)) : 15;
  }

  public int blockLight(int x, int y, int z) {
    return available(x, y, z) ? world.getLightFor(EnumSkyBlock.BLOCK, pos(x, y, z)) : 0;
  }

  public int rawBrightness(int x, int y, int z) {
    return Math.max(skyLight(x, y, z), blockLight(x, y, z));
  }

  public float temperature(int x, int y, int z) {
    return Ps4BiomeTemperature.at(biome(x, z), x, y, z);
  }

  public int biomeTop(int x, int y, int z) {
    return Ps4PopulationProfiles.get(biome(x, z)).top();
  }

  public int biome(int x, int z) {
    return generator.source().layers().blockBiome(x, z);
  }

  public double biomeNoise(double x, double z) {
    return Ps4BiomePlants.biomeNoise(x, z);
  }

  public boolean hasCeiling() {
    return false;
  }

  public boolean hasChunk(int x, int z, boolean allowEmpty) {
    return world.isBlockLoaded(new BlockPos(x * 16, 0, z * 16), allowEmpty);
  }

  public boolean clientSide() {
    return false;
  }

  public boolean supportsFace(int s, int direction, int kind) {
    return LegacyBlockStates.decode(s).isFullCube();
  }

  public int faceShape(int s, int x, int y, int z, int direction) {
    IBlockState state = LegacyBlockStates.decode(s);
    return state
            .getBlock()
            .isSideSolid(
                state, world, pos(x, y, z), net.minecraft.util.EnumFacing.getFront(direction))
        ? 0
        : 1;
  }

  public Ps4DirectionPlane horizontalDirections() {
    return horizontal;
  }

  public void populationMode(boolean active) {}

  public boolean structure(
      Ps4Population.Structure kind, Random random, int x, int z, boolean village) {
    return generator.placeStructure(kind, random, x, z);
  }

  public void finishOutpostChunk(int x, int z) {}

  public Ps4BiomeDecorator.Tree tree(Random random) {
    return Ps4BiomeTrees.select(profile.tree(), profile.variant(), random).bind(this);
  }

  public void removeBlock(int x, int y, int z) {
    setBlock(x, y, z, 0, 2);
  }

  public Ps4DungeonFeature.Entity entity(int x, int y, int z) {
    TileEntity tile = world.getTileEntity(pos(x, y, z));
    return tile instanceof TileEntityChest
        ? Ps4DungeonFeature.Entity.CHEST
        : tile instanceof TileEntityMobSpawner
            ? Ps4DungeonFeature.Entity.SPAWNER
            : Ps4DungeonFeature.Entity.OTHER;
  }

  public void chestLoot(int x, int y, int z, String table, long seed) {
    TileEntity tile = world.getTileEntity(pos(x, y, z));
    if (tile instanceof TileEntityLockableLoot)
      ((TileEntityLockableLoot) tile).setLootTable(new ResourceLocation(table), seed);
  }

  public void spawnerMob(int x, int y, int z, Ps4DungeonFeature.Mob mob) {
    TileEntity tile = world.getTileEntity(pos(x, y, z));
    if (tile instanceof TileEntityMobSpawner)
      ((TileEntityMobSpawner) tile)
          .getSpawnerBaseLogic()
          .setEntityId(new ResourceLocation(mob.javaName));
  }

  public int precipitationHeight(int x, int z) {
    return height(x, z);
  }

  public boolean canFreeze(int x, int y, int z) {
    return Ps4SnowAndIce.canFreeze(this, x, y, z);
  }

  public void ice(int x, int y, int z) {
    setBlock(x, y, z, 79, 2);
  }

  public void snow(int x, int y, int z, boolean light, boolean accumulate) {
    Ps4SnowAndIce.placeSnow(this, x, y, z, light, accumulate);
  }

  public int blockType(int x, int y, int z) {
    return block(x, y, z) & 65535;
  }

  public int defaultState(int tile) {
    return tile;
  }

  public boolean specialSnowSupportMaterial(int s) {
    return leavesMaterial(s) || iceMaterial(s) || dirtMaterial(s);
  }

  public boolean materialBlocksMotion(int s) {
    return material(s).blocksMotion();
  }

  public int maximumSnowDepth(int x, int y, int z) {
    return Ps4PopulationProfiles.get(biome(x, z)).maximumSnowDepth();
  }

  public boolean snowEnabled() {
    return true;
  }

  public Integer chunkPrecipitationHeight(int x, int z, int bx, int by, int bz) {
    return available(bx, by, bz) ? height(bx, bz) : null;
  }

  public void immediateFluidTicks(boolean enabled) {
    immediate = enabled;
  }

  public boolean immediateFluidTicks() {
    return immediate;
  }

  public void tickFluid(int x, int y, int z, int raw, Random random) {
    ((raw & 65535) == 10 ? lava : water).tick(this, random, x, y, z, raw);
  }

  public Ps4LiquidFlow.Pair pairedBlocks(int x, int y, int z) {
    return new Ps4LiquidFlow.Pair(block(x, y, z), 0);
  }

  public int secondaryBlock(int x, int y, int z) {
    return 0;
  }

  public void setSecondary(int x, int y, int z, int raw, int flags) {}

  public void removePrimary(int x, int y, int z) {
    removeBlock(x, y, z);
  }

  public boolean blocksFluid(int raw) {
    return solidBlocking(raw);
  }

  public boolean canPassFluidFace(int x, int y, int z, int raw, int direction) {
    return !supportsFace(raw, direction, 0);
  }

  public boolean dropsInWater(int raw) {
    return !solid(raw) && !waterMaterial(raw) && !airMaterial(raw);
  }

  public void dropBlock(int x, int y, int z, int raw, int fortune) {}

  public void levelEvent(int event, int x, int y, int z, int data) {}

  public void fizz(int x, int y, int z) {}

  public void scheduleFluid(int x, int y, int z, int tile, int delay) {
    if (writable(x, y, z)) world.scheduleUpdate(pos(x, y, z), Block.getBlockById(tile), delay);
  }

  public void notifyFluidNeighbors(int x, int y, int z, int tile, int flags) {}

  public int finiteChunkCount() {
    return generator.size().blocks / 16;
  }

  public boolean hotFlowStep() {
    return false;
  }

  public boolean ultraWarm() {
    return false;
  }

  public boolean skipLavaWaterReaction() {
    return false;
  }

  public boolean lavaStoneContactMaterial(int raw) {
    return alias(raw, 0x1418330L) || alias(raw, 0x1418ff0L);
  }

  public boolean fireTickEnabled() {
    return world.getGameRules().getBoolean("doFireTick");
  }

  public int defaultBlockState(int tile) {
    return tile;
  }

  public boolean flammableMaterial(int raw) {
    return material(raw).flammable();
  }
  // Feature dispatch is appended from the audited Java PS4 translation below.
  public void lake(Random random, int x, int y, int z, int tile) {
    new Ps4LakeFeature(tile).place(this, random, x, y, z);
  }

  public void dungeon(Random random, int x, int y, int z) {
    Ps4DungeonFeature.place(this, random, x, y, z);
  }

  public void decorate(Random random, int id, int x, int z) {
    profile = Ps4PopulationProfiles.get(id);
    Ps4BiomeDecorator.Settings settings = Ps4BiomeSettings.forBiome(id);
    if (profile.decoration() == null) baseDecoration(random, settings, x, 0, z);
    else
      Ps4BiomeDecorations.decorate(
          profile.decoration(),
          profile.variant(),
          Ps4BiomeData.getBiome(id).temperature,
          this,
          random,
          settings,
          x,
          0,
          z);
  }

  public void baseDecoration(
      Random random, Ps4BiomeDecorator.Settings settings, int x, int y, int z) {
    Ps4BiomeDecorator.decorate(this, random, settings, x, y, z);
  }

  public void ores(Random random, int x, int y, int z) {
    if (Ps4BiomeData.getBiome(profile.id()).family == 7)
      Ps4OreDecorator.decorateMesa(this, random, x, z);
    else Ps4OreDecorator.decorate(this, random, x, z);
  }

  public Ps4BiomeDecorator.Grass grass(Random random) {
    int raw = Ps4BiomePlants.grass(profile.grass(), random);
    return (world, r, x, y, z) ->
        Ps4ScatterFeatures.place(Ps4ScatterFeatures.Kind.TALL_GRASS, this, r, x, y, z, raw);
  }

  public int flower(Random random, int x, int y, int z) {
    return Ps4BiomePlants.flower(profile.flowers(), profile.variant(), random, x, z);
  }

  public void place(
      Ps4BiomeDecorator.Feature feature, Random random, int x, int y, int z, int raw) {
    switch (feature) {
      case SAND:
        {
          Ps4DepositFeature.sand(this, random, x, y, z, 7, 12);
          break;
        }
      case GRAVEL:
        {
          Ps4DepositFeature.sand(this, random, x, y, z, 6, 13);
          break;
        }
      case CLAY:
        {
          Ps4DepositFeature.clay(this, random, x, y, z, 4);
          break;
        }
      case HUGE_MUSHROOM:
        {
          Ps4HugeMushroomFeature.place(this, random, x, y, z, 0, false);
          break;
        }
      case FLOWER:
        {
          Ps4ScatterFeatures.place(Ps4ScatterFeatures.Kind.FLOWER, this, random, x, y, z, raw);
          break;
        }
      case DEAD_BUSH:
        {
          Ps4ScatterFeatures.place(Ps4ScatterFeatures.Kind.DEAD_BUSH, this, random, x, y, z, 32);
          break;
        }
      case WATERLILY:
        {
          Ps4ScatterFeatures.place(Ps4ScatterFeatures.Kind.WATERLILY, this, random, x, y, z, 111);
          break;
        }
      case BROWN_MUSHROOM:
      case RED_MUSHROOM:
        {
          Ps4ScatterFeatures.place(Ps4ScatterFeatures.Kind.MUSHROOM, this, random, x, y, z, raw);
          break;
        }
      case REEDS:
        {
          Ps4ScatterFeatures.place(Ps4ScatterFeatures.Kind.REEDS, this, random, x, y, z, 83);
          break;
        }
      case PUMPKIN:
        {
          Ps4PumpkinFeature.place(this, random, x, y, z);
          break;
        }
      case CACTUS:
        {
          Ps4ScatterFeatures.place(Ps4ScatterFeatures.Kind.CACTUS, this, random, x, y, z, 81);
          break;
        }
      case KELP:
      case SEAGRASS:
        {
          throw new IllegalArgumentException("Aquatic feature in 1.11.2");
        }
      case WATER_SPRING:
      case LAVA_SPRING:
        {
          Ps4SpringFeature.place(this, random, x, y, z, raw);
          break;
        }
    }
  }

  public boolean decoration(
      Ps4BiomeDecorations.Feature feature, Random random, int x, int y, int z, int raw) {
    switch (feature) {
      case DOUBLE_PLANT:
        {
          return Ps4ScatterFeatures.place(
              Ps4ScatterFeatures.Kind.DOUBLE_PLANT, this, random, x, y, z, raw);
        }
      case BOULDER:
        {
          return Ps4BlockBlobFeature.place(this, random, x, y, z, 0, 48);
        }
      case MELON:
        {
          return Ps4MelonFeature.place(this, random, x, y, z);
        }
      case VINES:
        {
          return Ps4VinesFeature.place(this, random, x, y, z);
        }
      case PODZOL:
        {
          return Ps4PodzolFeature.place(this, random, x, y, z);
        }
      case DESERT_WELL:
        {
          return Ps4DesertWellFeature.place(this, horizontal, x, y, z);
        }
      case FOSSIL:
        {
          return new net.minecraft.world.gen.feature.WorldGenFossils()
              .generate(world, random, pos(x, y, z));
        }
      case HUGE_MUSHROOM:
        {
          return Ps4HugeMushroomFeature.place(this, random, x, y, z, 0, false);
        }
      case SILVERFISH:
        {
          return new Ps4OreFeature(97, 9, s -> (s & 65535) == 1).place(this, random, x, y, z);
        }
      case ICE_SPIKE:
        {
          return Ps4IceFeatures.spike(this, random, x, y, z, false);
        }
      case ICE_PATCH:
        {
          return Ps4IceFeatures.patch(this, random, x, y, z, 4, 174);
        }
      default:
        {
          throw new IllegalArgumentException("Unsupported 1.11.2 feature: " + feature);
        }
    }
  }
}
