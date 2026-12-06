package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.Ps4NetherTerrain;
import dev.legacyconsole.worldgen.ps4.Ps4Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;

/** Adapts the PS4 surface's wart draw to the modern Soul Sand Valley surface. */
final class LegacyNetherWart {
 private LegacyNetherWart(){}
 static int place(ChunkAccess chunk,BiomeSource biomes,Biome valley){
  var origin=chunk.getPos();
  // Same coordinate seed, X/Z column order and downward traversal as the PS4 surface pass.
  Ps4Random random=new Ps4Random(origin.x*341873128712L+origin.z*132897987541L);
  BlockPos.MutableBlockPos ground=new BlockPos.MutableBlockPos(),plant=new BlockPos.MutableBlockPos();int placed=0;
  for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=Math.min(126,chunk.getMaxBuildHeight()-2);y>=chunk.getMinBuildHeight();y--){
   ground.set(origin.getMinBlockX()+x,y,origin.getMinBlockZ()+z);plant.set(ground.getX(),y+1,ground.getZ());
   if(!chunk.getBlockState(ground).is(Blocks.SOUL_SAND)||!chunk.getBlockState(plant).isAir()
       ||biomes.getNoiseBiome(ground.getX()>>2,y>>2,ground.getZ()>>2)!=valley)continue;
   if(Ps4NetherTerrain.naturalWart(random)){chunk.setBlockState(plant,Blocks.NETHER_WART.defaultBlockState(),false);placed++;}
  }
  return placed;
 }
}
