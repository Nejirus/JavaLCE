package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.*;
import net.minecraft.block.Block;
import net.minecraft.init.Bootstrap;
import net.minecraft.util.math.BlockPos;
import org.junit.*;
import static org.junit.Assert.*;

public class LegacyNetherSurfaceTest {
  @BeforeClass public static void boot(){Bootstrap.register();}
  @Test public void correctedSurfacesNeverFillAirInAnotherColumn(){
    int shelves=0;
    for(long seed:new long[]{101574,0,12345})for(int cx=-3;cx<=4;cx++)for(int cz=-3;cz<=0;cz++){
      Ps4NetherTerrain terrain=new Ps4NetherTerrain(seed,40);
      byte[] base=terrain.baseChunk(cx,cz),literal=base.clone(),fixed=base.clone();
      terrain.buildSurfaces(cx,cz,literal);terrain.buildSurfaces(cx,cz,fixed,true);
      for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=6;y<122;y++){
        int i=(x*16+z)*128+y;
        if(base[i]==0&&literal[i]==87)shelves++;
        if(base[i]==0)assertTrue("seed="+seed+" chunk="+cx+","+cz+" block="+x+","+y+","+z,fixed[i]==0||fixed[i]==115);
      }
    }
    assertTrue("Transposed shelf regression must be represented",shelves>0);
  }
  @Test public void allFiniteWallFacesStayClosed(){
    for(Ps4WorldSize size:Ps4WorldSize.values()){
      int half=size.netherChunks()/2;
      for(int[] c:new int[][]{{-half,0},{half-1,0},{0,-half},{0,half-1}}){
        Ps4NetherTerrain terrain=new Ps4NetherTerrain(101574,size.netherChunks());byte[] b=terrain.baseChunk(c[0],c[1]);terrain.buildSurfaces(c[0],c[1],b,true);
        for(int t=0;t<16;t++)for(int y=0;y<128;y++){
          int x=c[0]==-half?0:c[0]==half-1?15:t,z=c[1]==-half?0:c[1]==half-1?15:t;
          assertEquals(7,b[(x*16+z)*128+y]);
        }
      }
    }
  }
  @Test public void actualChunkGeneratorUsesTheCorrectedKernel(){
    LegacyNetherBorderTest.TestWorld world=new LegacyNetherBorderTest.TestWorld(Ps4WorldSize.LARGE,true,-1);
    LegacyNetherChunkGenerator generator=new LegacyNetherChunkGenerator(world);
    Ps4NetherTerrain terrain=new Ps4NetherTerrain(world.getSeed(),40);
    for(int[] c:new int[][]{{3,-1},{-2,-2},{0,0}}){
      byte[] expected=terrain.baseChunk(c[0],c[1]);terrain.buildSurfaces(c[0],c[1],expected,true);new Ps4NetherCaves().carve(world.getSeed(),c[0],c[1],expected);
      net.minecraft.world.chunk.Chunk actual=generator.provideChunk(c[0],c[1]);
      for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<128;y++)
        assertEquals(expected[(x*16+z)*128+y]&255,Block.getIdFromBlock(actual.getBlockState(new BlockPos(c[0]*16+x,y,c[1]*16+z)).getBlock()));
    }
  }
}
