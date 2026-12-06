package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.*;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.*;
import net.minecraft.world.gen.feature.*;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** PS4 1.55 Nether for Legacy worlds; ordinary world types retain their provider's generator. */
public final class LegacyNetherChunkGenerator implements IChunkGenerator {
  private final World world;
  private final Ps4WorldSize size;
  private final Ps4NetherTerrain terrain;
  private final Ps4NetherCaves caves = new Ps4NetherCaves();
  private final LegacyNetherBridge fortress;
  private final Ps4Random random = new Ps4Random(0);
  private final Map<String, WorldGenerator> features = new HashMap<>();
  private final Ps4OreFeature quartz = new Ps4OreFeature(153,14,id -> (id & 65535) == 87);
  private final Ps4OreFeature magma = new Ps4OreFeature(213,33,id -> (id & 65535) == 87);

  public static IChunkGenerator select(IChunkGenerator original, WorldProvider provider) {
    World world = ReflectionHelper.getPrivateValue(WorldProvider.class,provider,"world","field_76579_a");
    return LegacyNetherBorder.isNether(world) ? new LegacyNetherChunkGenerator(world) : original;
  }

  public LegacyNetherChunkGenerator(World world) {
    this.world = world;size = LegacyWorldSettings.forWorld(world).size;
    terrain = new Ps4NetherTerrain(world.getSeed(),size.netherChunks());
    fortress = new LegacyNetherBridge(size);world.setSeaLevel(63);
    features.put("spring",new WorldGenHellLava(Blocks.FLOWING_LAVA,false));
    features.put("trap",new WorldGenHellLava(Blocks.FLOWING_LAVA,true));
    features.put("fire",new WorldGenFire());features.put("glowstone1",new WorldGenGlowStone1());
    features.put("glowstone2",new WorldGenGlowStone2());
    features.put("brown",new WorldGenBush(Blocks.BROWN_MUSHROOM));features.put("red",new WorldGenBush(Blocks.RED_MUSHROOM));
  }

  @Override public Chunk provideChunk(int x,int z) {
    byte[] packed = terrain.baseChunk(x,z);terrain.buildSurfaces(x,z,packed,true);caves.carve(world.getSeed(),x,z,packed);
    ChunkPrimer primer = new ChunkPrimer();
    for (int xx = 0;xx < 16;xx++) for (int zz = 0;zz < 16;zz++) for (int y = 0;y < 128;y++) {
      int id = packed[(xx * 16 + zz) * 128 + y] & 255;
      if (id != 0) primer.setBlockState(xx,y,zz,Block.getBlockById(id).getDefaultState());
    }
    if (world.getWorldInfo().isMapFeaturesEnabled()) fortress.generate(world,x,z,primer);
    Chunk chunk = new Chunk(world,primer,x,z);Arrays.fill(chunk.getBiomeArray(),(byte) Biome.getIdForBiome(Biomes.HELL));
    LegacyNetherBorder.nativeTerrain(chunk);chunk.resetRelightChecks();return chunk;
  }

  @Override public void populate(int x,int z) {
    boolean before = BlockFalling.fallInstantly;BlockFalling.fallInstantly = true;
    try {
      ForgeEventFactory.onChunkPopulate(true,this,world,random,x,z,false);
      Ps4NetherPopulation.populate(world.getSeed(),x,z,random,new Ps4NetherPopulation.Access() {
        public void fortress(Random rng,int cx,int cz) {
          if (world.getWorldInfo().isMapFeaturesEnabled()) fortress.generateStructure(world,rng,new ChunkPos(cx,cz));
        }
        public void feature(String name,Random rng,int bx,int y,int bz) {
          if (name.equals("quartz") || name.equals("magma")) {
            (name.equals("quartz") ? quartz : magma).place(new Ps4OreFeature.Access() {
              public int block(int x,int y,int z) {return LegacyBlockStates.encode(world.getBlockState(new BlockPos(x,y,z)));}
              public void setBlock(int x,int y,int z,int state,int flags) {world.setBlockState(new BlockPos(x,y,z),LegacyBlockStates.decode(state),2);}
              public int height(int x,int z) {return world.getHeight(x,z);}
              public int seaLevel() {return 63;}
            },rng,bx,y,bz);
          } else features.get(name).generate(world,rng,new BlockPos(bx,y,bz));
        }
        public void decorate(Random rng,int cx,int cz) {world.getBiome(new BlockPos(cx * 16 + 16,0,cz * 16 + 16)).decorate(world,rng,new BlockPos(cx * 16,0,cz * 16));}
      });
      ForgeEventFactory.onChunkPopulate(false,this,world,random,x,z,false);
    } finally {BlockFalling.fallInstantly = before;}
  }

  @Override public boolean generateStructures(Chunk chunk,int x,int z) {return false;}
  @Override public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType type,BlockPos pos) {
    if (type == EnumCreatureType.MONSTER && (fortress.isInsideStructure(pos)
        || fortress.isPositionInStructure(world,pos) && world.getBlockState(pos.down()).getBlock() == Blocks.NETHER_BRICK)) return fortress.getSpawnList();
    return world.getBiome(pos).getSpawnableList(type);
  }
  @Override public BlockPos getStrongholdGen(World level,String name,BlockPos pos,boolean unexplored) {
    return "Fortress".equals(name) ? fortress.getClosestStrongholdPos(level,pos,unexplored) : null;
  }
  @Override public void recreateStructures(Chunk chunk,int x,int z) {
    if (world.getWorldInfo().isMapFeaturesEnabled()) fortress.generate(world,x,z,null);
  }
}
