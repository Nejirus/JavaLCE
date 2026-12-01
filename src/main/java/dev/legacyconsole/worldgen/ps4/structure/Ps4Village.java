package dev.legacyconsole.worldgen.ps4.structure;

import dev.legacyconsole.worldgen.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;

/** PS4 0x754540 / 0x5579a0 / 0x558130. Depth-first expansion and 2D occupancy. */
public final class Ps4Village {
 private static final Set<Integer> EXCLUDED=Set.of(3,34,131,162,48,49,0,24,44,45,42,43,46,47,13);
 private final LegacyChunkGenerator generator;private final Random random;
 private final List<Ps4TemplatePiece> pieces=new ArrayList<>();
 private final Map<Ps4TemplatePiece,Ps4Templates.Element> elements=new IdentityHashMap<>();
 private Ps4Village(LegacyChunkGenerator generator,Random random){this.generator=generator;this.random=random;}
 public static List<Ps4TemplatePiece> generate(LegacyChunkGenerator generator,LevelHeightAccessor height,Random random,int chunkX,int chunkZ){return new Ps4Village(generator,random).start(chunkX,chunkZ);}
 private int ground(int x,int z){return Math.max(63,generator.structurePreviewHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG));}
 private List<Ps4TemplatePiece> start(int cx,int cz){
  int biome=generator.source().layers().blockBiome(cx*16+8,cz*16+8);int family=dev.legacyconsole.worldgen.ps4.Ps4BiomeData.getBiome(biome).family;
  // 0x754540 switches on the stored biome category, including hill/mutated
  // variants. These families map to its DESERT/ICY/SAVANNA/TAIGA categories.
  String style=switch(family){case 1->"desert";case 5->"snowy";case 14->"savanna";case 17->"taiga";default->"plains";};
  Rotation rotation=Rotation.values()[random.nextInt(4)];var pool=Ps4Templates.pool("minecraft:village/"+style+"/town_centers");if(pool==null||pool.weighted().isEmpty())return pieces;
  var element=pool.weighted().get(random.nextInt(pool.weighted().size()));BlockPos origin=new BlockPos(cx*16+8,0,cz*16+8);BoundingBox box=Ps4Templates.box(element,origin,rotation);
  int centerX=box.getCenter().getX(),centerZ=box.getCenter().getZ();long sum=0;int count=0;
  int localX=centerX&15,localZ=centerZ&15;
  // A center at 14 includes column 15. A center at 15 samples only column 14.
  int minX=Math.max(0,localX-1),maxX=localX==15?14:localX+1;
  int minZ=Math.max(0,localZ-1),maxZ=localZ==15?14:localZ+1;
  for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++){int value=generator.structurePreviewHeight((centerX&~15)+x,(centerZ&~15)+z,Heightmap.Types.OCEAN_FLOOR_WG);if(value>0){sum+=value;count++;}}
  int y=Math.max(63,count==0?63:(int)(sum/count))-box.minY()-1;origin=origin.offset(0,y,0);
  Ps4TemplatePiece first=piece(element,origin,rotation);pieces.add(first);elements.put(first,element);expand(first,0,6);
  if(pieces.size()<2)return List.of(); // VillageStart 0x7544dc requires a child.
  // mcps4 0x754c40 validates the complete graph, after all assembly draws.
  // It accepts both faces at +/- half; it does not truncate child candidates.
  int half=generator.size().blocks/2;
  for(var placed:pieces){var bounds=placed.getBoundingBox();if(bounds.minX()< -half||bounds.maxX()>half||bounds.minZ()< -half||bounds.maxZ()>half)return List.of();}
  return List.copyOf(pieces);
 }
 private Ps4TemplatePiece piece(Ps4Templates.Element element,BlockPos pos,Rotation rotation){return new Ps4TemplatePiece(element.template(),pos,rotation,Mirror.NONE,element.projection(),element.processor(),element.feature()?element.id():"");}
 private void expand(Ps4TemplatePiece parent,int depth,int maxDepth){
  if(depth>maxDepth)return;var element=elements.get(parent);var joints=Ps4Templates.joints(element,parent.position(),parent.getRotation());Ps4StructureRandom.shuffle(joints,random);List<BoundingBox> internal=new ArrayList<>();
  for(var joint:joints){var pool=Ps4Templates.pool(joint.pool());if(pool==null)continue;var fallback=Ps4Templates.pool(pool.fallback());
   if(depth!=maxDepth&&tryPool(parent,joint,pool,internal,depth,maxDepth))continue;
   if(fallback!=null)tryPool(parent,joint,fallback,internal,depth,maxDepth);
  }
 }
 private boolean tryPool(Ps4TemplatePiece parent,Ps4Templates.Joint joint,Ps4Templates.Pool pool,List<BoundingBox> internal,int depth,int maxDepth){
  List<Ps4Templates.Element> candidates=new ArrayList<>(pool.weighted());Ps4StructureRandom.shuffle(candidates,random);
  BoundingBox parentBox=parent.getBoundingBox();BlockPos target=joint.pos().relative(joint.facing());boolean inside=parentBox.isInside(target);int ground=ground(joint.pos().getX(),joint.pos().getZ());
  for(var element:candidates){if(element.empty())return true;
   // Original array at 0x55824f, before the native descending shuffle.
   List<Rotation> rotations=new ArrayList<>(List.of(Rotation.CLOCKWISE_90,Rotation.CLOCKWISE_180,Rotation.COUNTERCLOCKWISE_90,Rotation.NONE));Ps4StructureRandom.shuffle(rotations,random);
   for(var rotation:rotations){var childJoints=Ps4Templates.joints(element,BlockPos.ZERO,rotation);Ps4StructureRandom.shuffle(childJoints,random);
    for(var child:childJoints){if(joint.facing()!=child.facing().getOpposite()||!joint.attachment().equals(child.attachment()))continue;
     BlockPos pos=target.subtract(child.pos());BoundingBox box=Ps4Templates.box(element,pos,rotation);
     int delta=joint.pos().getY()-parentBox.minY()-child.pos().getY()+joint.facing().getStepY();
     int desired=parent.projection()==0&&element.projection()==0?parentBox.minY()+delta:ground-1+delta;
     pos=pos.offset(0,desired-box.minY(),0);box=Ps4Templates.box(element,pos,rotation);
     if(inside){if(box.minX()<parentBox.minX()||box.maxX()>parentBox.maxX()||box.minZ()<parentBox.minZ()||box.maxZ()>parentBox.maxZ()||overlap(box,internal))continue;internal.add(box);}
     else {boolean collision=false;for(var old:pieces)if(intersects(box,old.getBoundingBox())){collision=true;break;}if(collision)continue;}
     // Internal occupancy is reserved before the corner-biome test on PS4.
     if(excludedCorners(box))continue;
     var placed=piece(element,pos,rotation);pieces.add(placed);elements.put(placed,element);expand(placed,depth+1,maxDepth);return true;
    }
   }
  }return false;
 }
 private boolean excludedCorners(BoundingBox box){for(int x:new int[]{box.minX(),box.maxX()})for(int z:new int[]{box.minZ(),box.maxZ()})if(EXCLUDED.contains(generator.source().layers().blockBiome(x,z)))return true;return false;}
 private static boolean intersects(BoundingBox a,BoundingBox b){return a.intersects(b.minX(),b.minZ(),b.maxX(),b.maxZ());}
 private static boolean overlap(BoundingBox box,List<BoundingBox> others){for(var other:others)if(intersects(box,other))return true;return false;}
}
