package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.Ps4Random;
import net.minecraft.core.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.chunk.*;
import org.junit.*;
import static org.junit.Assert.*;

public class LegacyNetherWartTest {
 @BeforeClass public static void boot(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();}
 private static ProtoChunk chunk(int x,int z){return new ProtoChunk(new ChunkPos(x,z),UpgradeData.EMPTY,dev.legacyconsole.worldgen.ps4.structure.Ps4Structures.HEIGHT);}
 private static void floor(ProtoChunk chunk,int y){for(int x=0;x<16;x++)for(int z=0;z<16;z++)chunk.setBlockState(new BlockPos(chunk.getPos().getMinBlockX()+x,y,chunk.getPos().getMinBlockZ()+z),Blocks.SOUL_SAND.defaultBlockState(),false);}
 @Test public void valleyUsesPs4DrawAtBothLowAndHighSurfacesWithoutOverwriting(){
  var registry=RegistryAccess.builtin().registryOrThrow(Registry.BIOME_REGISTRY);var valley=registry.getOrThrow(Biomes.SOUL_SAND_VALLEY);
  int total=0;
  for(int[] position:new int[][]{{0,0},{-3,7},{12,-14}}){
   var chunk=chunk(position[0],position[1]);floor(chunk,35);floor(chunk,90);
   var occupied=new BlockPos(chunk.getPos().getMinBlockX(),91,chunk.getPos().getMinBlockZ());chunk.setBlockState(occupied,Blocks.FIRE.defaultBlockState(),false);
   var soil=occupied.offset(1,-1,0);chunk.setBlockState(soil,Blocks.SOUL_SOIL.defaultBlockState(),false);
   var existing=occupied.offset(2,0,0);chunk.setBlockState(existing,Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE,3),false);
   Ps4Random random=new Ps4Random(position[0]*341873128712L+position[1]*132897987541L);int expected=0;
   // Independently replay the original nextInt(16)==0 draw in native column order.
   boolean[][][] plants=new boolean[16][16][2];
   for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int a=1;a>=0;a--){
    if(a==1&&z==0&&x<3)continue;
    if(random.nextInt(16)==0){plants[x][z][a]=true;expected++;}
   }
   assertEquals(expected,LegacyNetherWart.place(chunk,new FixedBiomeSource(valley),valley));total+=expected;
   for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int a=0;a<2;a++){
    if(a==1&&z==0&&x<3)continue;
    var plant=chunk.getBlockState(new BlockPos(chunk.getPos().getMinBlockX()+x,a==0?36:91,chunk.getPos().getMinBlockZ()+z));
    assertEquals(plants[x][z][a],plant.is(Blocks.NETHER_WART));if(plant.is(Blocks.NETHER_WART))assertEquals(0,(int)plant.getValue(NetherWartBlock.AGE));
   }
   assertTrue(chunk.getBlockState(occupied).is(Blocks.FIRE));assertTrue(chunk.getBlockState(soil).is(Blocks.SOUL_SOIL));assertEquals(3,(int)chunk.getBlockState(existing).getValue(NetherWartBlock.AGE));
  }
  assertTrue(total>0);
 }
 @Test public void otherBiomesStayUntouched(){
  var registry=RegistryAccess.builtin().registryOrThrow(Registry.BIOME_REGISTRY);var valley=registry.getOrThrow(Biomes.SOUL_SAND_VALLEY);
  for(var key:new net.minecraft.resources.ResourceKey[]{Biomes.NETHER_WASTES,Biomes.CRIMSON_FOREST,Biomes.WARPED_FOREST,Biomes.BASALT_DELTAS}){
   var chunk=chunk(-2,-5);floor(chunk,60);assertEquals(0,LegacyNetherWart.place(chunk,new FixedBiomeSource(registry.getOrThrow(key)),valley));
   for(int x=0;x<16;x++)for(int z=0;z<16;z++)assertTrue(chunk.getBlockState(new BlockPos(-32+x,61,-80+z)).isAir());
  }
 }
}
