package dev.legacyconsole.worldgen;
import com.google.gson.*;import java.util.*;import java.nio.file.*;
import net.minecraft.core.*;import net.minecraft.server.*;import net.minecraft.server.level.*;import net.minecraft.world.level.*;import net.minecraft.world.level.block.*;import net.minecraft.world.level.levelgen.feature.StructureFeature;import net.minecraft.world.level.levelgen.structure.*;
import net.minecraftforge.fml.common.Mod;import net.minecraftforge.eventbus.api.SubscribeEvent;import net.minecraftforge.fmlserverevents.FMLServerStartedEvent;
@Mod.EventBusSubscriber(modid="legacyconsole")public final class NetherQa {
 static void check(boolean v,String text){if(!v)throw new AssertionError(text);}
 static MinecraftServer pending;
 @SubscribeEvent public static void started(FMLServerStartedEvent event){pending=event.getServer();}
 @SubscribeEvent public static void tick(net.minecraftforge.event.TickEvent.ServerTickEvent event){if(event.phase==net.minecraftforge.event.TickEvent.Phase.END&&pending!=null){var server=pending;pending=null;run(server);}}
 static void run(MinecraftServer server){Path out=Path.of("/workspace/scratch/nether124/runtime-report.json");try{
  var level=server.getLevel(Level.NETHER);check(level!=null,"Nether missing");check(level.getChunkSource().getGenerator() instanceof LegacyNetherChunkGenerator,"Saved Legacy world not upgraded");var g=(LegacyNetherChunkGenerator)level.getChunkSource().getGenerator();
  check(LegacyNetherPortal.scale(server.overworld().dimensionType(),level.dimensionType(),server.overworld().getChunkSource().getGenerator(),g)==1.0/3,"Classic portal ratio");check(level.getWorldBorder().getSize()==288,"Classic Nether border");
  var settings=server.getWorldData().worldGenSettings();var write=net.minecraft.resources.RegistryWriteOps.create(com.mojang.serialization.JsonOps.INSTANCE,server.registryAccess());
  var encoded=net.minecraft.world.level.levelgen.WorldGenSettings.CODEC.encodeStart(write,settings).getOrThrow(false,message->{});
  var read=net.minecraft.resources.RegistryReadOps.create(com.mojang.serialization.JsonOps.INSTANCE,server.getResourceManager(),server.registryAccess());
  var decoded=net.minecraft.world.level.levelgen.WorldGenSettings.CODEC.parse(read,encoded);check(decoded.result().isPresent(),"Saved settings codec failed");check(decoded.lifecycle().equals(com.mojang.serialization.Lifecycle.stable()),"Known Legacy settings triggered experimental warning");
  var registry=server.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY);List<Map<String,Object>> summaries=new ArrayList<>();int checked=0,bastionCount=0,fortressCount=0;
  for(var size:Ps4WorldSize.values())for(var scale:Ps4BiomeScale.values())for(long seed:new long[]{0,12345,-23456,82944867}){
   var gen=new LegacyNetherChunkGenerator(registry,seed,size,true,scale);var plans=gen.structuresPlan().plans(server.registryAccess(),level.getStructureManager());List<BoundingBox> boxes=new ArrayList<>();Map<String,Integer> counts=new LinkedHashMap<>();
   for(var family:plans.entrySet()){int n=0;for(var start:family.getValue().values()){
    check(start.isValid(),"Invalid saved plan");check(LegacyNetherPlacement.within(size,start.getBoundingBox()),"Structure beyond wall");
    for(var box:boxes)check(!LegacyNetherPlacement.overlapsXZ(box,start.getBoundingBox()),"Overlapping structure assemblies");boxes.add(start.getBoundingBox());n++;
   }counts.put(family.getKey()==StructureFeature.NETHER_BRIDGE?"fortresses":"bastions",n);if(family.getKey()==StructureFeature.NETHER_BRIDGE)fortressCount+=n;else bastionCount+=n;}
   check(counts.get("fortresses")>0,"Guaranteed PS4 fortress missing");summaries.add(Map.of("size",size.name(),"scale",scale.name(),"seed",seed,"counts",counts));checked++;
  }
  Files.writeString(Path.of("/workspace/scratch/nether124/plans-report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(summaries));
  check(bastionCount>0,"No bastions accepted across fixtures");
  check(summaries.stream().anyMatch(c->c.get("size").equals("CLASSIC")&&((Map<String,Integer>)c.get("counts")).get("bastions")>0),"No Classic bastion can fit");
  var bed=new BlockPos(-144,64,0);level.getChunk(-9,0);var fake=net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);fake.getAbilities().instabuild=true;
  var broken=new net.minecraftforge.event.world.BlockEvent.BreakEvent(level,bed,level.getBlockState(bed),fake);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(broken);check(broken.isCanceled(),"Creative break event allowed bedrock");
  var clicked=new net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickBlock(fake,bed,Direction.UP);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(clicked);check(clicked.isCanceled(),"Creative left-click allowed bedrock");
  int half=g.size().netherChunks()/2;for(int[] pos:new int[][]{{-half,0},{half-1,0},{0,-half},{0,half-1}}){var chunk=level.getChunk(pos[0],pos[1]);for(int t=0;t<16;t++)for(int y=0;y<128;y++){
   int x=pos[0]==-half?0:pos[0]==half-1?15:t,z=pos[1]==-half?0:pos[1]==half-1?15:t;var block=new BlockPos(pos[0]*16+x,y,pos[1]*16+z);check(chunk.getBlockState(block).is(Blocks.BEDROCK),"Open wall at "+block);check(LegacyNetherBorder.protects(level,block),"Bedrock not protected");
  }}
  // Drive native status/decoration and /locate, then verify the located start actually saves.
  for(var family:g.structuresPlan().plans(server.registryAccess(),level.getStructureManager()).entrySet())for(var start:family.getValue().values()){
   var pos=start.getChunkPos();var chunk=level.getChunk(pos.x,pos.z);check(chunk.getStartForFeature(family.getKey()).isValid(),"Plan not installed in generated chunk");
   check(g.findNearestMapFeature(level,family.getKey(),new BlockPos(0,64,0),100,false)!=null,"Locate misses generated feature");
  }
  var disabled=new LegacyNetherChunkGenerator(registry,1,Ps4WorldSize.CLASSIC,false,Ps4BiomeScale.SMALL);check(disabled.structuresPlan().plans(server.registryAccess(),level.getStructureManager()).values().stream().allMatch(Map::isEmpty),"Structure toggle ignored");
  Files.writeString(out,new GsonBuilder().setPrettyPrinting().create().toJson(Map.of("status","passed","world_profiles",checked,"fortresses",fortressCount,"bastions",bastionCount,"four_walls_closed",true,"bedrock_protected",true,"locate_and_saved_starts",true,"cases",summaries)));
 }catch(Throwable error){error.printStackTrace();try{Files.writeString(out,error.toString());}catch(Exception ignored){}}finally{server.halt(false);}}
}
