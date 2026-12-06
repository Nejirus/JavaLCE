import dev.legacyconsole.worldgen.ps4.*;import java.nio.file.*;
public class Dump155 {public static void main(String[] args)throws Exception{
 Ps4NetherTerrain t=new Ps4NetherTerrain(101574,40);
 for(boolean fixed:new boolean[]{false,true}){
  byte[][][] chunks=new byte[8][4][];
  for(int cx=-3;cx<5;cx++)for(int cz=-3;cz<1;cz++){byte[] b=t.baseChunk(cx,cz);t.buildSurfaces(cx,cz,b,fixed);new Ps4NetherCaves().carve(101574,cx,cz,b);chunks[cx+3][cz+3]=b;}
  byte[] out=new byte[128*64*128];int i=0;for(int x=-48;x<80;x++)for(int z=-48;z<16;z++)for(int y=0;y<128;y++)out[i++]=chunks[(x>>4)+3][(z>>4)+3][((x&15)*16+(z&15))*128+y];
  Files.write(Paths.get("/workspace/scratch/fixes128/foo-155-"+(fixed?"after":"before")+".raw"),out);
 }
}}
