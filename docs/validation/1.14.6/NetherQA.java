package dev.legacyqa;

import com.google.gson.*;
import com.mojang.authlib.GameProfile;
import dev.legacyconsole.*;
import dev.legacyconsole.worldgen.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.command.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.network.*;
import net.minecraft.network.play.server.SPacketBlockChange;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.chunk.*;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

@Mod(modid="netherqa",name="Private finite Nether checks",version="1",acceptableRemoteVersions="*")
public class NetherQA {
  static final Path OUT=Paths.get("/workspace/scratch/nether146");
  static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
  @Mod.EventHandler public void start(FMLServerStartingEvent e) {
    e.registerServerCommand(new CommandBase(){
      public String getName(){return "netherqa";}
      public String getUsage(ICommandSender s){return "netherqa";}
      public void execute(MinecraftServer server,ICommandSender sender,String[] args){
        try{run(server);}catch(Throwable error){error.printStackTrace();try{Files.write(OUT.resolve("native-failure.txt"),error.toString().getBytes("UTF-8"));}catch(Exception ignored){}}
      }
    });
  }
  private boolean ready;
  private int ticks;
  @Mod.EventHandler public void init(FMLInitializationEvent event) {MinecraftForge.EVENT_BUS.register(this);}
  @Mod.EventHandler public void started(FMLServerStartedEvent event) {ready=true;}
  @SubscribeEvent(priority=EventPriority.LOWEST) public void tick(TickEvent.ServerTickEvent event) {
    if(!ready || event.phase!=TickEvent.Phase.END || ++ticks<2)return;
    ready=false;
    MinecraftServer server=net.minecraftforge.fml.common.FMLCommonHandler.instance().getMinecraftServerInstance();
    try {run(server);} catch(Throwable error) {
      error.printStackTrace();try {Files.write(OUT.resolve("native-failure.txt"),error.toString().getBytes("UTF-8"));} catch(Exception ignored) {}
    } finally {server.initiateShutdown();}
  }
  static void run(MinecraftServer server)throws Exception {
    WorldServer world=server.worldServerForDimension(-1),overworld=server.worldServerForDimension(0);
    check(server.worldServerForDimension(1).getWorldBorder().getDiameter()==59999968,"End border was constrained");
    check(world!=null,"Nether did not load");List<Map<String,Object>> cases=new ArrayList<>();
    FakePlayer player=new FakePlayer(world,new GameProfile(UUID.fromString("08f5caf6-8664-45b7-9258-f43a1dd87c39"),"Border QA"));
    player.connection=new NetHandlerPlayServer(server,new NetworkManager(EnumPacketDirection.SERVERBOUND),player){
      @Override public void sendPacket(Packet<?> packet){}
    };
    BlockPos exterior=new BlockPos(1000,80,1000);world.setBlockState(exterior,Blocks.GOLD_BLOCK.getDefaultState(),2);
    for(Ps4WorldSize size:Ps4WorldSize.values()) {
      String options=new LegacyWorldSettings(size,Ps4BiomeScale.SMALL).toJson();
      ReflectionHelper.setPrivateValue(net.minecraft.world.storage.WorldInfo.class,overworld.getWorldInfo(),options,"generatorOptions","field_82576_c");
      check(LegacyWorldSettings.forWorld(world).size==size,"Nether lost parent generator settings");
      LegacyWorldEvents.applyBorder(world,size);
      check(LegacyNetherBorder.isNether(world),"Legacy Nether not recognized");
      check(world.provider.getMovementFactor()==size.netherScale,"Native provider did not apply portal scale");
      check(overworld.provider.getMovementFactor()==1,"Overworld portal scale changed");
      check(world.getWorldBorder().getDiameter()==size.netherBlocks(),"Incorrect Nether border width");
      check(LegacyWorldEvents.playerBorder(overworld.getWorldBorder(),world)==world.getWorldBorder(),"Dimension initialization selects wrong border");
      int half=size.netherChunks()/2;int[][] chunks={{-half,0},{half-1,0},{0,-half},{0,half-1},{-half,-half},{-half,half-1},{half-1,-half},{half-1,half-1}};
      int checked=0;Chunk saved=null;
      for(int[] at:chunks){
        Chunk chunk=world.getChunkFromChunkCoords(at[0],at[1]);
        // Test each setting on a real server world; replay Load for already
        // cached chunks when the fixture changes its saved world-size option.
        MinecraftForge.EVENT_BUS.post(new ChunkEvent.Load(chunk));
        byte[] mask=LegacyNetherBorder.mask(size,at[0],at[1]);
        for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<128;y++)
          if(mask[(x*16+z)*128+y]!=0){check(chunk.getBlockState(x,y,z).getBlock()==Blocks.BEDROCK,"Wall hole at "+Arrays.toString(at)+" "+x+","+y+","+z);checked++;}
        check(chunk.getBlockState(8,180,8).getBlock()==Blocks.AIR,"Wall leaked above native ceiling");
        saved=chunk;
      }
      int min=-size.netherBlocks()/2,max=size.netherBlocks()/2-1;
      for(BlockPos p:new BlockPos[]{new BlockPos(min,64,0),new BlockPos(max,64,0),new BlockPos(0,64,min),new BlockPos(0,64,max)}) {
        check(!world.getCollisionBoxes(player,new AxisAlignedBB(p)).isEmpty(),"No physical wall collision");
        for(GameType mode:new GameType[]{GameType.SURVIVAL,GameType.CREATIVE}){
          player.interactionManager.setGameType(mode);
          PlayerInteractEvent.LeftClickBlock click=new PlayerInteractEvent.LeftClickBlock(player,p,EnumFacing.UP,new Vec3d(p));
          MinecraftForge.EVENT_BUS.post(click);check(click.isCanceled(),"Bedrock click allowed in "+mode);
          check(!player.interactionManager.tryHarvestBlock(p),"Bedrock harvested in "+mode);
          check(world.getBlockState(p).getBlock()==Blocks.BEDROCK,"Protected wall removed");
        }
      }
      player.interactionManager.setGameType(GameType.CREATIVE);BlockPos ordinary=new BlockPos(0,90,0);
      world.setBlockState(ordinary,Blocks.NETHERRACK.getDefaultState(),2);
      check(player.interactionManager.tryHarvestBlock(ordinary),"Normal blocks became unbreakable");
      check(world.getBlockState(ordinary).getBlock()==Blocks.AIR,"Normal mining failed");
      for(BlockPos p:new BlockPos[]{new BlockPos(0,0,0),new BlockPos(0,127,0)}){
        world.setBlockState(p,Blocks.BEDROCK.getDefaultState(),2);
        check(!player.interactionManager.tryHarvestBlock(p),"Bedrock floor/ceiling can be harvested");
      }
      // Verify old data is repaired by Load, not only during first generation.
      BlockPos hole=new BlockPos(min,70,1);world.setBlockState(hole,Blocks.AIR.getDefaultState(),2);
      Chunk old=world.getChunkFromBlockCoords(hole);MinecraftForge.EVENT_BUS.post(new ChunkEvent.Load(old));
      check(world.getBlockState(hole).getBlock()==Blocks.BEDROCK,"Explored boundary chunk was not repaired");
      // Real native chunk serialization/loader, independent of another Load repair.
      IChunkLoader loader=ReflectionHelper.getPrivateValue(net.minecraft.world.gen.ChunkProviderServer.class,world.getChunkProvider(),"chunkLoader","field_73247_e");
      loader.saveChunk(world,saved);loader.saveExtraData();Chunk restored=loader.loadChunk(world,saved.xPosition,saved.zPosition);
      byte[] mask=LegacyNetherBorder.mask(size,saved.xPosition,saved.zPosition);
      for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<128;y++)if(mask[(x*16+z)*128+y]!=0)check(restored.getBlockState(x,y,z).getBlock()==Blocks.BEDROCK,"Saved wall did not survive native chunk reload");
      check(world.getBlockState(exterior).getBlock()==Blocks.GOLD_BLOCK,"Exterior saved builds were modified");
      Map<String,Object> row=new LinkedHashMap<>();row.put("size",size.name());row.put("width",size.netherBlocks());row.put("portal_scale",world.provider.getMovementFactor());row.put("wall_cells_checked",checked);row.put("sides_and_corners",chunks.length);row.put("creative_and_survival_harvest_denied",true);row.put("floor_and_ceiling_protected",true);row.put("normal_mining_retained",true);row.put("old_chunk_repaired",true);row.put("native_chunk_roundtrip",true);row.put("exterior_build_preserved",true);cases.add(row);
    }
    // Ordinary Java Nether retains vanilla Creative bedrock mining and its 8:1 ratio.
    overworld.getWorldInfo().setTerrainType(WorldType.DEFAULT);BlockPos p=new BlockPos(0,70,0);world.setBlockState(p,Blocks.BEDROCK.getDefaultState(),2);
    check(world.provider.getMovementFactor()==8,"Ordinary Nether portal ratio changed");check(player.interactionManager.tryHarvestBlock(p),"Ordinary Java creative bedrock mining changed");
    overworld.getWorldInfo().setTerrainType(LegacyWorldType.INSTANCE);
    Map<String,Object> report=new LinkedHashMap<>();report.put("status","passed");report.put("version",LegacyConsole.VERSION);report.put("seed",world.getSeed());report.put("cases",cases);report.put("ordinary_nether_retained",true);report.put("end_border",server.worldServerForDimension(1).getWorldBorder().getDiameter());
    Files.write(OUT.resolve("native-nether.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report).getBytes("UTF-8"));System.out.println("NETHER_QA_PASSED "+cases.size());
  }
}
