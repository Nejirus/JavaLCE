package dev.legacyconsole.worldgen;

import dev.legacyconsole.port.ReflectionHelper;
import dev.legacyconsole.worldgen.ps4.structure.Ps4StructureRandom;
import java.lang.reflect.Constructor;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.configurations.*;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

/** Deterministic finite plans, shared by generation, references and /locate. */
public final class LegacyNetherStructures {
 private final LegacyNetherChunkGenerator generator;
 private Map<StructureFeature<?>,Map<Long,StructureStart<?>>> plans;
 public LegacyNetherStructures(LegacyNetherChunkGenerator generator){this.generator=generator;}
 private List<ChunkPos> candidates(long seed){return candidates(seed,false);}
 private List<ChunkPos> candidates(long seed,boolean mirrored){
  List<ChunkPos> result=new ArrayList<>();int half=generator.size().netherChunks()/2;
  for(int x=-half;x<half;x++)for(int z=-half;z<half;z++)if(LegacyNetherPlacement.candidate(seed,generator.size(),mirrored?-x-1:x,mirrored?-z-1:z))result.add(new ChunkPos(x,z));
  ChunkPos draw=LegacyNetherPlacement.forced(seed),forced=mirrored?new ChunkPos(-draw.x-1,-draw.z-1):draw;
  result.sort(Comparator.<ChunkPos>comparingInt(p->p.equals(forced)?0:1).thenComparingInt(p->p.x).thenComparingInt(p->p.z));return result;
 }
 private static boolean clear(BoundingBox box,List<BoundingBox> occupied){return occupied.stream().noneMatch(other->LegacyNetherPlacement.overlapsXZ(box,other));}
 private synchronized void initialize(RegistryAccess registries,StructureManager templates){
  if(plans!=null)return;
  Map<Long,StructureStart<?>> fortresses=new LinkedHashMap<>(),bastions=new LinkedHashMap<>();List<BoundingBox> occupied=new ArrayList<>();
  if(generator.structures()){
   for(ChunkPos pos:candidates(generator.seed())){
    Fortress start=new Fortress(generator,pos);start.build();
    if(start.isValid()&&LegacyNetherPlacement.within(generator.size(),start.getBoundingBox())&&clear(start.getBoundingBox(),occupied)){
     fortresses.put(pos.toLong(),start);occupied.add(start.getBoundingBox());
    }
   }
   // Preserve PS4's guaranteed fortress. Bastions use the same grid/finite tests
   // on an independent, mirrored stream. Keeping its forced draw in the opposite
   // quadrant leaves room in Classic worlds; its spacing and finite tests match.
   // Reject whole assemblies that touch any plan, regardless of height.
   for(ChunkPos pos:candidates(generator.seed()^LegacyNetherPlacement.BASTION_SALT,true)){
    Biome biome=generator.source().getNoiseBiome(pos.x*4+2,16,pos.z*4+2);
    if(biome==generator.source().registry().getOrThrow(Biomes.BASALT_DELTAS))continue;
    var configured=net.minecraft.data.worldgen.StructureFeatures.BASTION_REMNANT;
    var start=StructureFeature.BASTION_REMNANT.getStartFactory().create(StructureFeature.BASTION_REMNANT,pos,0,generator.seed());
    start.generatePieces(registries,generator,templates,pos,biome,configured.config,generatorHeight());
    if(start.isValid()&&start.getBoundingBox().maxY()<123&&LegacyNetherPlacement.within(generator.size(),start.getBoundingBox())&&clear(start.getBoundingBox(),occupied)){
     bastions.put(pos.toLong(),start);occupied.add(start.getBoundingBox());
    }
   }
  }
  plans=Map.of(StructureFeature.NETHER_BRIDGE,Collections.unmodifiableMap(fortresses),StructureFeature.BASTION_REMNANT,Collections.unmodifiableMap(bastions));
 }
 private static LevelHeightAccessor generatorHeight(){return new LevelHeightAccessor(){public int getMinBuildHeight(){return 0;}public int getHeight(){return 128;}};}
 public Map<StructureFeature<?>,Map<Long,StructureStart<?>>> plans(RegistryAccess registries,StructureManager templates){initialize(registries,templates);return plans;}
 public void create(RegistryAccess registries,StructureFeatureManager manager,ChunkAccess chunk,StructureManager templates){
  initialize(registries,templates);
  for(var entry:plans.entrySet()){var start=entry.getValue().get(chunk.getPos().toLong());if(start!=null)manager.setStartForFeature(SectionPos.bottomOf(chunk),entry.getKey(),start,chunk);}
 }
 public BlockPos locate(ServerLevel level,StructureFeature<?> feature,BlockPos origin,int radius,boolean skipKnown){
  initialize(level.registryAccess(),level.getStructureManager());var starts=plans.get(feature);if(starts==null)return null;
  List<StructureStart<?>> ordered=new ArrayList<>(starts.values());ordered.sort(Comparator.comparingDouble(s->s.getChunkPos().getMiddleBlockPosition(64).distSqr(origin)));
  for(var start:ordered){var pos=start.getChunkPos();if(Math.max(Math.abs(pos.x-(origin.getX()>>4)),Math.abs(pos.z-(origin.getZ()>>4)))>radius)continue;
   if(skipKnown){var saved=level.getChunk(pos.x,pos.z,ChunkStatus.STRUCTURE_STARTS).getStartForFeature(feature);if(saved==null||!saved.canBeReferenced())continue;saved.addReference();}
   return pos.getMiddleBlockPosition(start.getBoundingBox().minY());
  }return null;
 }
 /** Original weight order and RNG; vanilla's matching piece classes supply block construction/NBT. */
 public static final class Fortress extends StructureStart<NoneFeatureConfiguration> {
  private final LegacyNetherChunkGenerator generator;
  public Fortress(LegacyNetherChunkGenerator generator,ChunkPos pos){super(StructureFeature.NETHER_BRIDGE,pos,0,generator.seed());this.generator=generator;}
  public void build(){
   var rng=Ps4StructureRandom.start(generator.seed(),getChunkPos().x,getChunkPos().z);
   synchronized(NetherBridgePieces.class){
    var root=new NetherBridgePieces.StartPiece(rng,getChunkPos().getBlockX(2),getChunkPos().getBlockZ(2));
    configure(root);addPiece(root);root.addChildren(root,this,rng);
    while(!root.pendingChildren.isEmpty()){var child=root.pendingChildren.remove(rng.nextInt(root.pendingChildren.size()));child.addChildren(root,this,rng);}
    moveInsideHeights(rng,48,70);
   }
  }
  @Override public StructurePiece findCollisionPiece(BoundingBox box){return LegacyNetherPlacement.within(generator.size(),box)?super.findCollisionPiece(box):pieces.get(0);}
  @Override public void generatePieces(RegistryAccess registries,ChunkGenerator generator,StructureManager templates,ChunkPos pos,Biome biome,NoneFeatureConfiguration config,LevelHeightAccessor height){}
 }
 @SuppressWarnings({"rawtypes","unchecked"})
 private static void configure(NetherBridgePieces.StartPiece root){
  root.availableBridgePieces=weights(root.availableBridgePieces,new int[]{0,1,4,5,2,3},new int[]{30,10,15,15,10,10});
  root.availableCastlePieces=weights(root.availableCastlePieces,new int[]{6,0,1,2,3,4,5},new int[]{30,25,15,5,5,10,7});
 }
 @SuppressWarnings({"rawtypes","unchecked"})
 private static List weights(List originals,int[] order,int[] chances){
  List result=new ArrayList();
  for(int i=0;i<order.length;i++){
   Object source=originals.get(order[i]);Class type=source.getClass();
   try{
    Constructor ctor=type.getDeclaredConstructor(Class.class,int.class,int.class,boolean.class);ctor.setAccessible(true);
    result.add(ctor.newInstance(ReflectionHelper.getPrivateValue(type,source,"pieceClass","f_71950_"),chances[i],
      ReflectionHelper.getPrivateValue(type,source,"maxPlaceCount","f_71953_"),ReflectionHelper.getPrivateValue(type,source,"allowInRow","f_71954_")));
   }catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot configure PS4 Nether pieces",e);}
  }return result;
 }
}
