package dev.legacyqa;

import com.google.gson.*;
import com.mojang.authlib.GameProfile;
import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.worldgen.*;
import dev.legacyconsole.worldgen.ps4.Ps4PassiveSpawning.Category;
import java.nio.file.*;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.passive.*;
import net.minecraft.init.*;
import net.minecraft.network.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.chunk.*;
import net.minecraftforge.common.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

@Mod(modid="passiveqa",name="Private passive spawning checks",version="1",acceptableRemoteVersions="*")
public class PassiveQA {
  static final Path OUT=Paths.get("/workspace/scratch/passive147");
  private boolean ready;private int ticks;
  static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
  @Mod.EventHandler public void init(FMLInitializationEvent e){MinecraftForge.EVENT_BUS.register(this);}
  @Mod.EventHandler public void started(FMLServerStartedEvent e){ready=true;}
  @SubscribeEvent(priority=EventPriority.LOWEST) public void tick(TickEvent.ServerTickEvent e) {
    if(!ready||e.phase!=TickEvent.Phase.END||++ticks<2)return;ready=false;
    MinecraftServer server=FMLCommonHandler.instance().getMinecraftServerInstance();
    try{run(server);}catch(Throwable failure){failure.printStackTrace();try{Files.write(OUT.resolve("native-failure.txt"),failure.toString().getBytes("UTF-8"));}catch(Exception ignored){}}
    finally{server.initiateShutdown();}
  }
  static int total(WorldServer w,Category cat){int n=0;for(Entity e:w.loadedEntityList)if(!e.isDead&&LegacyPassiveSpawning.belongs(cat,e))n++;return n;}
  static Map<String,Integer> counts(WorldServer w) {Map<String,Integer> out=new LinkedHashMap<>();for(Category c:Category.values())out.put(c.name(),total(w,c));return out;}
  static void expireCache() {Map<?,?> map=ReflectionHelper.getPrivateValue(LegacyPassiveSpawning.class,null,"STATES");map.clear();}
  static void run(MinecraftServer server)throws Exception {
    WorldServer w=server.worldServerForDimension(0);check(LegacyWorldType.isOverworld(w),"Not Legacy Overworld");
    w.getGameRules().setOrCreateGameRule("doMobSpawning","false");w.getGameRules().setOrCreateGameRule("doDaylightCycle","false");w.getGameRules().setOrCreateGameRule("randomTickSpeed","0");w.setWorldTime(6000);
    int previous=total(w,Category.ANIMAL)+total(w,Category.CHICKEN)+total(w,Category.WOLF);
    check(previous==0,"QA world is not initially empty");
    BlockPos.MutableBlockPos p=new BlockPos.MutableBlockPos();
    for(int cx=-4;cx<=4;cx++)for(int cz=-4;cz<=4;cz++) {
      Chunk chunk=w.getChunkFromChunkCoords(cx,cz);Arrays.fill(chunk.getBiomeArray(),(byte)4);
      for(int x=0;x<16;x++)for(int z=0;z<16;z++) {
        p.setPos(cx*16+x,63,cz*16+z);chunk.setBlockState(p,Blocks.GRASS.getDefaultState());
        for(int y=64;y<128;y++){p.setPos(cx*16+x,y,cz*16+z);if(chunk.getBlockState(p).getBlock()!=Blocks.AIR)chunk.setBlockState(p,Blocks.AIR.getDefaultState());}
      }
      chunk.generateSkylightMap();chunk.setChunkModified();
    }
    FakePlayer player=new FakePlayer(w,new GameProfile(UUID.fromString("08f5caf6-8664-45b7-9258-f43a1dd87c39"),"Passive QA"));
    player.connection=new net.minecraft.network.NetHandlerPlayServer(server,new NetworkManager(EnumPacketDirection.SERVERBOUND),player){@Override public void sendPacket(Packet<?> packet){}};
    player.interactionManager.setGameType(GameType.SURVIVAL);player.setPosition(0,65,0);w.playerEntities.add(player);w.setSpawnPoint(new BlockPos(300,65,300));
    w.setAllowedSpawnTypes(false,true);expireCache();
    w.getGameRules().setOrCreateGameRule("doMobSpawning","true");
    int firstCycle=-1;List<Map<String,Object>> progress=new ArrayList<>();
    for(int cycle=1;cycle<=250;cycle++) {
      if(cycle%5==0)continue; // Every tested frame is outside Java's 400-tick animal cadence.
      w.getWorldInfo().setWorldTotalTime(cycle*80L);w.tick();
      int n=total(w,Category.ANIMAL)+total(w,Category.CHICKEN)+total(w,Category.WOLF);
      if(n>0&&firstCycle<0)firstCycle=cycle;
      if(cycle%25==1){Map<String,Object> row=new LinkedHashMap<>();row.put("cycle",cycle);row.put("counts",counts(w));progress.add(row);}
      if(total(w,Category.ANIMAL)==50&&total(w,Category.CHICKEN)==8&&total(w,Category.WOLF)==8)break;
    }
    Map<String,Integer> initial=counts(w);System.out.println("PASSIVE_INITIAL "+initial);
    check(firstCycle>0,"No passive animals appeared through the native world tick");
    check(total(w,Category.ANIMAL)>10,"Animal spawning remains at Java's small cap");
    check(total(w,Category.CHICKEN)>0&&total(w,Category.WOLF)>0,"Separate chicken/wolf categories did not populate");
    for(Category c:Category.values())check(total(w,c)<=c.limit,"Category cap exceeded: "+c);
    Map<Class<?>,Integer> types=new HashMap<>();for(Entity e:w.loadedEntityList)if(!e.isDead&&LegacyPassiveSpawning.belongs(Category.ANIMAL,e))types.merge(e.getClass(),1,Integer::sum);
    for(int n:types.values())check(n<=25,"Animal species exceeded its 25 cap");
    List<Entity> kill=new ArrayList<>();for(Entity e:w.loadedEntityList)if(!e.isDead&&e instanceof EntityAnimal)kill.add(e);
    for(int i=0;i<kill.size();i+=2)w.removeEntityDangerously(kill.get(i));
    Map<String,Integer> afterRemoval=counts(w);
    for(int cycle=251;cycle<=450;cycle++)if(cycle%5!=0){w.getWorldInfo().setWorldTotalTime(cycle*80L);w.tick();}
    Map<String,Integer> refilled=counts(w);System.out.println("PASSIVE_REFILLED "+refilled);
    check(refilled.get("ANIMAL")>afterRemoval.get("ANIMAL"),"Animals did not replenish");
    int before=total(w,Category.ANIMAL)+total(w,Category.CHICKEN)+total(w,Category.WOLF);
    w.getGameRules().setOrCreateGameRule("doMobSpawning","false");for(int i=0;i<10;i++){w.getWorldInfo().setWorldTotalTime((i+500)*80L);w.tick();}
    check(before==total(w,Category.ANIMAL)+total(w,Category.CHICKEN)+total(w,Category.WOLF),"doMobSpawning=false was ignored");
    Map<String,Object> report=new LinkedHashMap<>();report.put("status","passed");report.put("version",LegacyConsole.VERSION);report.put("seed",w.getSeed());report.put("controlled_forest_grass_chunks",81);report.put("native_world_tick_dispatch",true);report.put("java_400_tick_frames_excluded",true);report.put("first_animals_cycle",firstCycle);report.put("populated",initial);report.put("after_removal",afterRemoval);report.put("refilled",refilled);report.put("gamerule_respected",true);report.put("progress",progress);
    Files.write(OUT.resolve("native-passive.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report).getBytes("UTF-8"));
    w.playerEntities.remove(player);System.out.println("PASSIVE_QA_PASSED");
  }
}
