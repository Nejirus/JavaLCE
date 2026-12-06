package dev.legacyconsole.worldgen;
import dev.legacyconsole.worldgen.ps4.*;import org.junit.Test;import static org.junit.Assert.*;
public class LegacyNetherSurfaceTest {
 @Test public void correctedSurfacesCannotCreateRectangularShelvesInOtherColumns(){
  int removedShelves=0;
  for(long seed:new long[]{101574,0,12345})for(int cx=-3;cx<=4;cx++)for(int cz=-3;cz<=0;cz++){
   var terrain=new Ps4NetherTerrain(seed,40);byte[] base=terrain.baseChunk(cx,cz),literal=base.clone(),fixed=base.clone();terrain.buildSurfaces(cx,cz,literal);terrain.buildSurfaces(cx,cz,fixed,true);
   for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=6;y<122;y++){
    int i=(x*16+z)*128+y;if(base[i]==0&&literal[i]==87)removedShelves++;
    if(base[i]==0)assertTrue("seed="+seed+" chunk="+cx+","+cz+" block="+x+","+y+","+z,fixed[i]==0||fixed[i]==115);
   }
  }
  assertTrue("The reported source artifact must be represented",removedShelves>0);
 }
 @Test public void correctedWallFacesRemainClosedAtEveryWorldSize(){
  for(var size:Ps4WorldSize.values()){int half=size.netherChunks()/2;for(int[] chunk:new int[][]{{-half,0},{half-1,0},{0,-half},{0,half-1}}){
   var terrain=new Ps4NetherTerrain(101574,size.netherChunks());byte[] blocks=terrain.baseChunk(chunk[0],chunk[1]);terrain.buildSurfaces(chunk[0],chunk[1],blocks,true);
   for(int t=0;t<16;t++)for(int y=0;y<128;y++){int x=chunk[0]==-half?0:chunk[0]==half-1?15:t,z=chunk[1]==-half?0:chunk[1]==half-1?15:t;assertEquals(7,blocks[(x*16+z)*128+y]);}
  }}
 }
}
