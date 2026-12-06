package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.Ps4Random;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.*;
import net.minecraftforge.eventbus.api.*;

/** Port of the 1.11.2 finite shell, including protection from creative mining. */
public final class LegacyNetherBorder {
 private static final String TAG="LegacyNetherTerrain195";
 public static boolean protects(Level level,BlockPos pos){return level instanceof ServerLevel server&&server.getChunkSource().getGenerator() instanceof LegacyNetherChunkGenerator&&level.getBlockState(pos).is(Blocks.BEDROCK);}
 public static byte[] mask(Ps4WorldSize size,int cx,int cz){
  int min=-size.netherChunks()/2,max=size.netherChunks()/2-1;
  if(!size.containsNetherChunk(cx,cz)||cx!=min&&cx!=max&&cz!=min&&cz!=max)return null;
  Ps4Random random=new Ps4Random(cx*341873128712L+cz*132897987541L);byte[] out=new byte[32768];
  for(int x=0;x<16;x++)for(int z=0;z<16;z++){
   random.nextDouble();random.nextDouble();random.nextDouble();
   for(int y=127;y>=0;y--){boolean wall=false;
    if(cx==min)wall|=x<=random.nextInt(4);if(cz==min)wall|=z<=random.nextInt(4);
    if(cx==max)wall|=x+random.nextInt(4)>=15;if(cz==max)wall|=z+random.nextInt(4)>=15;
    if(wall)out[(x*16+z)*128+y]=1;else if(y<127-random.nextInt(5))random.nextInt(5);
   }
  }return out;
 }
 @SubscribeEvent public void read(ChunkDataEvent.Load event){if(event.getWorld() instanceof ServerLevel level&&level.getChunkSource().getGenerator() instanceof LegacyNetherChunkGenerator generator&&event.getData().getBoolean(TAG))generator.nativeChunks.add(event.getChunk().getPos().toLong());}
 @SubscribeEvent public void save(ChunkDataEvent.Save event){if(event.getWorld() instanceof ServerLevel level&&level.getChunkSource().getGenerator() instanceof LegacyNetherChunkGenerator generator&&generator.nativeChunks.contains(event.getChunk().getPos().toLong()))event.getData().putBoolean(TAG,true);}
 @SubscribeEvent public void load(ChunkEvent.Load event){
  if(!(event.getWorld() instanceof ServerLevel level)||!(level.getChunkSource().getGenerator() instanceof LegacyNetherChunkGenerator generator))return;
  ChunkAccess chunk=event.getChunk();if(generator.nativeChunks.contains(chunk.getPos().toLong())){sealEdges(chunk,generator.size());return;}
  byte[] mask=mask(generator.size(),chunk.getPos().x,chunk.getPos().z);if(mask==null)return;
  BlockPos.MutableBlockPos p=new BlockPos.MutableBlockPos();
  for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<128;y++)if(mask[(x*16+z)*128+y]!=0)chunk.setBlockState(p.set(chunk.getPos().getMinBlockX()+x,y,chunk.getPos().getMinBlockZ()+z),Blocks.BEDROCK.defaultBlockState(),false);
  generator.nativeChunks.add(chunk.getPos().toLong());chunk.setUnsaved(true);
 }
 /** Modern decorations can target bedrock; retain the source's solid outer face on reload too. */
 private static void sealEdges(ChunkAccess chunk,Ps4WorldSize size){
  int cx=chunk.getPos().x,cz=chunk.getPos().z,half=size.netherChunks()/2;if(!size.containsNetherChunk(cx,cz))return;
  if(chunk instanceof net.minecraft.world.level.chunk.ImposterProtoChunk wrapped)chunk=wrapped.getWrapped();
  BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();boolean changed=false;
  for(int t=0;t<16;t++)for(int y=0;y<128;y++)for(int side=0;side<4;side++){
   if(side==0&&cx!=-half||side==1&&cx!=half-1||side==2&&cz!=-half||side==3&&cz!=half-1)continue;
   pos.set(cx*16+(side==0?0:side==1?15:t),y,cz*16+(side==2?0:side==3?15:t));
   if(!chunk.getBlockState(pos).is(Blocks.BEDROCK)){chunk.setBlockState(pos,Blocks.BEDROCK.defaultBlockState(),false);changed=true;}
  }if(changed)chunk.setUnsaved(true);
 }
 @SubscribeEvent public void click(PlayerInteractEvent.LeftClickBlock event){if(protects(event.getWorld(),event.getPos())){event.setUseBlock(Event.Result.DENY);event.setUseItem(Event.Result.DENY);event.setCanceled(true);}}
 @SubscribeEvent public void breaking(BlockEvent.BreakEvent event){if(event.getWorld() instanceof Level level&&protects(level,event.getPos()))event.setCanceled(true);}
}
