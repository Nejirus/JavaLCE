package dev.legacyconsole.worldgen;
import java.util.*;import java.nio.file.*;import java.io.*;
import net.minecraft.core.*;import net.minecraft.server.*;import net.minecraft.world.level.*;import net.minecraft.world.level.block.*;
import net.minecraftforge.fml.common.Mod;import net.minecraftforge.eventbus.api.SubscribeEvent;import net.minecraftforge.fmlserverevents.FMLServerStartedEvent;
@Mod.EventBusSubscriber(modid="legacyconsole")public final class NetherEdgesQa {
 static MinecraftServer pending;
 @SubscribeEvent public static void start(FMLServerStartedEvent e){pending=e.getServer();}
 @SubscribeEvent public static void tick(net.minecraftforge.event.TickEvent.ServerTickEvent e){if(e.phase==net.minecraftforge.event.TickEvent.Phase.END&&pending!=null){var s=pending;pending=null;run(s);}}
 static void run(MinecraftServer server){try{
  var world=server.getLevel(Level.NETHER);var gen=(LegacyNetherChunkGenerator)world.getChunkSource().getGenerator();var root=Path.of("/workspace/scratch/parity127");
  var ids=Map.of(Blocks.AIR,0,Blocks.CAVE_AIR,0,Blocks.NETHERRACK,87,Blocks.SOUL_SAND,88,Blocks.GRAVEL,13,Blocks.LAVA,11,Blocks.BEDROCK,7,Blocks.SOUL_SOIL,89,Blocks.NETHER_WART,115);
  try(var out=new DataOutputStream(Files.newOutputStream(root.resolve("foo-after.raw")));var biomes=new DataOutputStream(Files.newOutputStream(root.resolve("foo-biomes-after.raw")))){
   var pos=new BlockPos.MutableBlockPos();for(int x=-48;x<80;x++)for(int z=-48;z<16;z++)for(int y=0;y<128;y++){
    pos.set(x,y,z);out.writeByte(ids.getOrDefault(world.getBlockState(pos).getBlock(),127));biomes.writeByte(world.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).getId(world.getBiome(pos)));
   }
  }
  PassiveRuntimeQa.check(server);
  Files.writeString(root.resolve("nether-edges-runtime-after.txt"),"seed="+gen.seed()+" size="+gen.size()+" scale="+gen.scale()+"\n");
 }catch(Throwable t){t.printStackTrace();try{Files.writeString(Path.of("/workspace/scratch/parity127/nether-error.txt"),t.toString());}catch(Exception ignored){}}finally{server.halt(false);}}
}
