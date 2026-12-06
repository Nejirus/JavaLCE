package dev.legacyconsole.worldgen;
import com.google.gson.*;import java.nio.file.*;import java.util.*;
import net.minecraft.core.*;import net.minecraft.server.*;import net.minecraft.world.level.*;import net.minecraft.world.level.biome.*;import net.minecraft.world.level.block.*;
import net.minecraftforge.fml.common.Mod;import net.minecraftforge.eventbus.api.SubscribeEvent;import net.minecraftforge.fmlserverevents.FMLServerStartedEvent;
@Mod.EventBusSubscriber(modid="legacyconsole")public final class WartQa {
 static MinecraftServer pending;
 static void check(boolean result,String text){if(!result)throw new AssertionError(text);}
 @SubscribeEvent public static void started(FMLServerStartedEvent event){pending=event.getServer();}
 @SubscribeEvent public static void tick(net.minecraftforge.event.TickEvent.ServerTickEvent event){if(event.phase==net.minecraftforge.event.TickEvent.Phase.END&&pending!=null){var server=pending;pending=null;run(server);}}
 static void run(MinecraftServer server){Path report=Path.of("/workspace/scratch/nether125/runtime-report.json");try{
  var world=server.getLevel(Level.NETHER);var generator=(LegacyNetherChunkGenerator)world.getChunkSource().getGenerator();var valley=generator.source().registry().getOrThrow(Biomes.SOUL_SAND_VALLEY);
  int chunks=0,plants=0,addedOutsideNativeBand=0;List<Map<String,Object>> captures=new ArrayList<>();
  outer:for(int cx=-6;cx<=6;cx++)for(int cz=-6;cz<=6;cz++){
   if(generator.source().getNoiseBiome((cx*16+8)>>2,0,(cz*16+8)>>2)!=valley)continue;
   var chunk=world.getChunk(cx,cz);int count=0,outside=0;var pos=new BlockPos.MutableBlockPos();
   for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=1;y<128;y++){
    pos.set(cx*16+x,y,cz*16+z);
    if(!chunk.getBlockState(pos).is(Blocks.NETHER_WART)||generator.source().getNoiseBiome(pos.getX()>>2,(y-1)>>2,pos.getZ()>>2)!=valley)continue;
    count++;
    if(y<61||y>66){check(chunk.getBlockState(pos.below()).is(Blocks.SOUL_SAND),"Wart on unsupported ground "+pos);check(chunk.getBlockState(pos).getValue(NetherWartBlock.AGE)==0,"New wart age");outside++;}
   }
   plants+=count;addedOutsideNativeBand+=outside;chunks++;captures.add(Map.of("x",cx,"z",cz,"valley_wart",count,"outside_native_band",outside));
   if(chunks==12)break outer;
  }
  System.out.println("VALLEY_QA chunks="+chunks+" wart="+plants+" outside="+addedOutsideNativeBand);check(chunks>0,"No Soul Sand Valley chunks sampled");check(addedOutsideNativeBand>0,"No new valley wart survived full decoration");
  Files.writeString(report,new GsonBuilder().setPrettyPrinting().create().toJson(Map.of("status","passed","seed",12345,"size","classic","biome_scale","small","full_valley_chunks",chunks,"valley_wart",plants,"outside_native_band",addedOutsideNativeBand,"all_new_plants_supported",true,"new_plants_age",0,"chunks",captures)));
 }catch(Throwable error){error.printStackTrace();try{Files.writeString(report,error.toString());}catch(Exception ignored){}}finally{server.halt(false);}}
}
