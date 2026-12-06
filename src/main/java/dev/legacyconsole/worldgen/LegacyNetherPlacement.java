package dev.legacyconsole.worldgen;
import java.util.Random;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** mcps4 1.95 NetherBridgeFeature::isFeatureChunk, recovered at 0x4a8de0. */
public final class LegacyNetherPlacement {
 private LegacyNetherPlacement(){}
 // Bastions did not exist in 1.95. Their independent stream uses Java's existing bastion salt.
 public static final long BASTION_SALT=30084232L;
 public static ChunkPos forced(long seed){Random random=new Random(seed);random.nextInt();int index=random.nextInt(49);return new ChunkPos(index%7,index/7);}
 public static boolean candidate(long seed,Ps4WorldSize size,int x,int z){
  if(!size.containsNetherChunk(x,z))return false;
  if(forced(seed).equals(new ChunkPos(x,z)))return true;
  if(size.netherChunks()<31)return false;
  Random random=new Random((long)((z&~15)^(x>>4))^seed);random.nextInt();
  return random.nextInt(3)==0&&x==(x>>4)*16+4+random.nextInt(8)&&z==(z&~15)+4+random.nextInt(8);
 }
 /** Source piece limit divides before rounding, independently of the terrain wall extent. */
 public static boolean within(Ps4WorldSize size,BoundingBox box){
  int half=(size.blocks/16/size.netherScale<<4)/2;
  return box!=null&&box.minY()>10&&box.minX()>1-half&&box.minZ()>1-half&&box.maxX()<half-1&&box.maxZ()<half-1;
 }
 public static boolean overlapsXZ(BoundingBox a,BoundingBox b){return a.intersects(b.minX()-1,b.minZ()-1,b.maxX()+1,b.maxZ()+1);}
}
