package dev.legacyconsole.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.legacyconsole.worldgen.ps4.*;
import java.util.*;
import java.util.concurrent.*;
import net.minecraft.core.*;
import net.minecraft.resources.RegistryLookupCodec;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

/** Original 128-high PS4 terrain; Java supplies the four newer biomes and their decoration. */
public final class LegacyNetherChunkGenerator extends ChunkGenerator {
 public static final Codec<LegacyNetherChunkGenerator> CODEC=RecordCodecBuilder.<LegacyNetherChunkGenerator>create(i->i.group(
  RegistryLookupCodec.<Biome>create(Registry.BIOME_REGISTRY).forGetter(g->g.source.registry()),
  Codec.LONG.fieldOf("seed").forGetter(g->g.seed),
  Ps4WorldSize.CODEC.fieldOf("size").forGetter(g->g.size),
  Codec.BOOL.fieldOf("structures").forGetter(g->g.structures),
  Ps4BiomeScale.CODEC.fieldOf("biome_scale").forGetter(g->g.scale())
 ).apply(i,LegacyNetherChunkGenerator::new)).stable();
 private final long seed;private final Ps4WorldSize size;private final boolean structures;
 private final LegacyNetherBiomeSource source;private final Ps4NetherTerrain terrain;
 private final NoiseBasedChunkGenerator modernSurfaces;private final LegacyNetherStructures plans;
 final Set<Long> nativeChunks=ConcurrentHashMap.newKeySet();
 private final Map<Long,BitSet> bedrock=new ConcurrentHashMap<>();
 private final ThreadLocal<Base> cache=new ThreadLocal<>();
 private record Base(int x,int z,byte[] blocks){}
 public LegacyNetherChunkGenerator(Registry<Biome> registry,long seed,Ps4WorldSize size,boolean structures,Ps4BiomeScale scale){this(new LegacyNetherBiomeSource(registry,seed,scale),seed,size,structures);}
 private LegacyNetherChunkGenerator(LegacyNetherBiomeSource source,long seed,Ps4WorldSize size,boolean structures){
  super(source,source,new StructureSettings(structures),seed);this.seed=seed;this.size=size;this.structures=structures;this.source=source;
  terrain=new Ps4NetherTerrain(seed,size.netherChunks());plans=new LegacyNetherStructures(this);
  modernSurfaces=new NoiseBasedChunkGenerator(source,seed,()->net.minecraft.data.BuiltinRegistries.NOISE_GENERATOR_SETTINGS.getOrThrow(NoiseGeneratorSettings.NETHER));
 }
 public long seed(){return seed;}public Ps4WorldSize size(){return size;}public boolean structures(){return structures;}
 public Ps4BiomeScale scale(){return source.scale();}public LegacyNetherBiomeSource source(){return source;}
 public LegacyNetherStructures structuresPlan(){return plans;}
 @Override protected Codec<? extends ChunkGenerator> codec(){return CODEC;}
 @Override public LegacyNetherChunkGenerator withSeed(long value){return new LegacyNetherChunkGenerator(source.registry(),value,size,structures,scale());}
 @Override public int getGenDepth(){return 128;}@Override public int getMinY(){return 0;}@Override public int getSeaLevel(){return 32;}
 @Override public int getSpawnHeight(LevelHeightAccessor level){return 64;}
 static BlockState state(int id){return switch(id){case 0->Blocks.AIR.defaultBlockState();case 7->Blocks.BEDROCK.defaultBlockState();case 10,11->Blocks.LAVA.defaultBlockState();case 13->Blocks.GRAVEL.defaultBlockState();case 87->Blocks.NETHERRACK.defaultBlockState();case 88->Blocks.SOUL_SAND.defaultBlockState();case 115->Blocks.NETHER_WART.defaultBlockState();default->throw new IllegalArgumentException("Unknown PS4 Nether tile "+id);};}
 private byte[] base(int x,int z){Base b=cache.get();if(b==null||b.x!=x||b.z!=z){b=new Base(x,z,terrain.baseChunk(x,z));cache.set(b);}return b.blocks;}
 @Override public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor,StructureFeatureManager manager,ChunkAccess chunk){
  byte[] b=base(chunk.getPos().x,chunk.getPos().z);BlockPos.MutableBlockPos p=new BlockPos.MutableBlockPos();
  Heightmap floor=chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG),surface=chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
  for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<128;y++){int id=b[(x*16+z)*128+y]&255;if(id!=0){BlockState s=state(id);chunk.setBlockState(p.set(chunk.getPos().getMinBlockX()+x,y,chunk.getPos().getMinBlockZ()+z),s,false);floor.update(x,y,z,s);surface.update(x,y,z,s);}}
  return CompletableFuture.completedFuture(chunk);
 }
 @Override public int getBaseHeight(int x,int z,Heightmap.Types type,LevelHeightAccessor height){byte[] b=base(x>>4,z>>4);int o=((x&15)*16+(z&15))*128;for(int y=127;y>=0;y--)if(type.isOpaque().test(state(b[o+y]&255)))return y+1;return 0;}
 @Override public NoiseColumn getBaseColumn(int x,int z,LevelHeightAccessor height){byte[] b=base(x>>4,z>>4);int o=((x&15)*16+(z&15))*128;BlockState[] column=new BlockState[128];for(int y=0;y<128;y++)column[y]=state(b[o+y]&255);return new NoiseColumn(0,column);}
 @Override public void buildSurfaceAndBedrock(WorldGenRegion region,ChunkAccess chunk){
  int cx=chunk.getPos().x,cz=chunk.getPos().z;byte[] b=base(cx,cz).clone();terrain.buildSurfaces(cx,cz,b,true);
  BlockPos.MutableBlockPos p=new BlockPos.MutableBlockPos();
  for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<128;y++)chunk.setBlockState(p.set(cx*16+x,y,cz*16+z),state(b[(x*16+z)*128+y]&255),false);
  if(region!=null&&size.containsNetherChunk(cx,cz)){
   boolean[] nativeColumns=new boolean[256];
   for(int x=0;x<16;x++)for(int z=0;z<16;z++){
    // Use the same block-level biome lookup and height as the modern surface builder.
    p.set(cx*16+x,chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z)+1,cz*16+z);
    nativeColumns[x*16+z]=region.getBiome(p)==source.registry().getOrThrow(Biomes.NETHER_WASTES);
   }
   modernSurfaces.buildSurfaceAndBedrock(region,chunk);
   for(int x=0;x<16;x++)for(int z=0;z<16;z++){
    boolean wastes=nativeColumns[x*16+z];
    for(int y=0;y<128;y++){int id=b[(x*16+z)*128+y]&255;p.set(cx*16+x,y,cz*16+z);if(wastes||id==7||chunk.getBlockState(p).is(Blocks.BEDROCK))chunk.setBlockState(p,state(id),false);}
   }
   LegacyNetherWart.place(chunk,source,source.registry().getOrThrow(Biomes.SOUL_SAND_VALLEY));
  }
  nativeChunks.add(chunk.getPos().toLong());
  bedrock.put(chunk.getPos().toLong(),bedrockMask(b));
 }
 private static BitSet bedrockMask(byte[] data){BitSet bits=new BitSet(data.length);for(int i=0;i<data.length;i++)if(data[i]==7)bits.set(i);return bits;}
 private void restoreBedrock(WorldGenRegion region){
  ChunkPos center=region.getCenter();BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();
  for(int cx=center.x-1;cx<=center.x+1;cx++)for(int cz=center.z-1;cz<=center.z+1;cz++){
   if(!size.containsNetherChunk(cx,cz))continue;
   final int x=cx,z=cz;long key=ChunkPos.asLong(cx,cz);
   BitSet mask=bedrock.computeIfAbsent(key,k->{byte[] b=terrain.baseChunk(x,z);terrain.buildSurfaces(x,z,b,true);return bedrockMask(b);});
   ChunkAccess chunk=region.getChunk(cx,cz);if(chunk instanceof ImposterProtoChunk wrapped)chunk=wrapped.getWrapped();
   for(int i=mask.nextSetBit(0);i>=0;i=mask.nextSetBit(i+1)){
    pos.set(cx*16+i/2048,i%128,cz*16+(i/128)%16);
    if(!chunk.getBlockState(pos).is(Blocks.BEDROCK))chunk.setBlockState(pos,Blocks.BEDROCK.defaultBlockState(),false);
   }
  }
 }
 @Override public void applyCarvers(long seed,BiomeManager biomes,ChunkAccess chunk,GenerationStep.Carving step){
  if(step!=GenerationStep.Carving.AIR)return;int cx=chunk.getPos().x,cz=chunk.getPos().z;byte[] b=new byte[32768];BlockPos.MutableBlockPos p=new BlockPos.MutableBlockPos();
  for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<128;y++){
   BlockState s=chunk.getBlockState(p.set(cx*16+x,y,cz*16+z));
   b[(x*16+z)*128+y]=(byte)(s.is(Blocks.NETHERRACK)?87:s.is(Blocks.LAVA)?11:s.isAir()?0:127);
  }
  byte[] before=b.clone();new Ps4NetherCaves().carve(this.seed,cx,cz,b);
  for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<128;y++){int i=(x*16+z)*128+y;if(before[i]!=b[i])chunk.setBlockState(p.set(cx*16+x,y,cz*16+z),Blocks.CAVE_AIR.defaultBlockState(),false);}
 }
 @Override public void createStructures(RegistryAccess registries,StructureFeatureManager manager,ChunkAccess chunk,StructureManager templates,long seed){plans.create(registries,manager,chunk,templates);}
 @Override public BlockPos findNearestMapFeature(ServerLevel level,StructureFeature<?> feature,BlockPos origin,int radius,boolean skipKnown){return plans.locate(level,feature,origin,radius,skipKnown);}
 @Override public net.minecraft.util.random.WeightedRandomList<MobSpawnSettings.SpawnerData> getMobsAt(Biome biome,StructureFeatureManager manager,net.minecraft.world.entity.MobCategory category,BlockPos pos){var spawn=net.minecraftforge.common.world.StructureSpawnManager.getStructureSpawns(manager,category,pos);return spawn==null?super.getMobsAt(biome,manager,category,pos):spawn;}
 @Override public void applyBiomeDecoration(WorldGenRegion region,StructureFeatureManager manager){if(size.containsNetherChunk(region.getCenter().x,region.getCenter().z)){super.applyBiomeDecoration(region,manager);restoreBedrock(region);}}
 @Override public void spawnOriginalMobs(WorldGenRegion region){}
}
