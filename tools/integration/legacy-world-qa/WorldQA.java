package dev.legacyqa;
import com.google.gson.*;
import dev.legacyconsole.*;
import dev.legacyconsole.client.*;
import dev.legacyconsole.client.ui.*;
import dev.legacyconsole.client.input.*;
import dev.legacyconsole.crafting.*;
import dev.legacyconsole.worldgen.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.entity.player.*;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.storage.*;
import net.minecraftforge.common.*;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.client.event.GuiScreenEvent;
import org.lwjgl.opengl.*;
@Mod(modid="legacyqa",name="Private Legacy world QA",version="1",clientSideOnly=true)
public final class WorldQA {
 private final Path out=Paths.get("/workspace/qa1112/world1120-published-results");
 private static final String SAVE="qa1120-published-seed-zero";
 private int stage,ticks,wait,frames,opened,profile,section;
 private boolean done,look;
 private ConsoleCreateWorld create;
 private Future<?> task;
 private volatile Throwable serverError;
 private volatile BlockPos spawn;
 private final Map<String,Object> checks=new LinkedHashMap<>();
 private final List<Map<String,Object>> cases=new ArrayList<>();
 private final int[][] profiles={{1280,720},{2560,1440},{1920,1080},{1440,1080},{3840,2160},{3024,1964}};
 @Mod.EventHandler public void init(FMLInitializationEvent e){MinecraftForge.EVENT_BUS.register(this);}
 private void check(boolean value,String why){if(!value)throw new AssertionError(why);}
 private void next(int value){stage=value;wait=0;opened=frames;}
 private Object call(Object o,String name,Class<?>[] types,Object...args)throws Exception{Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);return m.invoke(o,args);}
 private Object field(Object o,String name)throws Exception{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(name);}
 private List<GuiButton> buttons(GuiScreen s)throws Exception{return (List<GuiButton>)field(s,"field_146292_n");}
 private void shader(boolean value)throws Exception{look=value;Class<?> c=Class.forName("net.optifine.shaders.Shaders");c.getMethod("setShaderPack",String.class).invoke(null,value?"LCE-Look-1.11.2-1.1.3.zip":"OFF");c.getMethod("uninit").invoke(null);}
 private void showOptions(Minecraft mc)throws Exception{
  int[] p=profiles[profile];Display.setDisplayMode(new DisplayMode(p[0],p[1]));mc.resize(p[0],p[1]);
  mc.displayGuiScreen(create);ConsoleWorldSettings screen=new ConsoleWorldSettings(create);mc.displayGuiScreen(screen);
  if(section==1)((ControllerScreen)screen).controllerButton(PadState.R1);
 }
 private void capture(Minecraft mc,String label)throws Exception{
  Map<String,Object> row=new LinkedHashMap<>();row.put("view",label);row.put("framebuffer",new int[]{mc.displayWidth,mc.displayHeight});row.put("shader",look?"LCE Look":"OFF");
  check(GL11.glGetError()==0,"OpenGL error in "+label);
  ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",out.resolve(label+"-"+mc.displayWidth+"x"+mc.displayHeight+(look?"-look":"")+".png").toFile());cases.add(row);System.out.println("WORLD1120 CASE "+label+" "+mc.displayWidth+"x"+mc.displayHeight);
 }
 @SubscribeEvent public void draw(GuiScreenEvent.DrawScreenEvent.Pre e){if(done||stage!=2)return;try{int[] p=profiles[profile];Minecraft mc=Minecraft.getMinecraft();if(mc.displayWidth!=p[0]||mc.getFramebuffer().framebufferWidth!=p[0])mc.resize(p[0],p[1]);e.setCanceled(true);e.getGui().drawScreen(4,4,e.getRenderPartialTicks());}catch(Throwable error){fail(error);}}
 @SubscribeEvent public void render(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.END)frames++;}
 private void serverChecks(Minecraft mc,boolean reload){try{
  net.minecraft.server.integrated.IntegratedServer s=mc.getIntegratedServer();WorldServer w=s.worldServerForDimension(0);EntityPlayerMP p=s.getPlayerList().getPlayerByUUID(mc.player.getUniqueID());
  check(LegacyWorldType.isOverworld(w),"Legacy type was not persisted");check(w.getBiomeProvider() instanceof LegacyBiomeProvider,"Wrong biome provider");check(w.getSeed()==0,"Explicit seed zero was replaced");
  LegacyWorldSettings settings=LegacyWorldSettings.parse(w.getWorldInfo().getGeneratorOptions());check(settings.size==Ps4WorldSize.CLASSIC&&settings.scale==Ps4BiomeScale.SMALL,"Wrong saved generation settings");
  check(w.getWorldBorder().getDiameter()==864,"Wrong finite world border");check(w.getWorldBorder().getCenterX()==0&&w.getWorldBorder().getCenterZ()==0,"Border moved with spawn");
  check(s.worldServerForDimension(-1).getWorldBorder().getDiameter()>50000000,"Legacy border leaked into the Nether");check(!(s.worldServerForDimension(-1).getBiomeProvider() instanceof LegacyBiomeProvider),"Overworld biomes leaked into Nether");
  if(reload){check(w.getSpawnPoint().equals(spawn),"Spawn changed after reload");checks.put("reload",true);}
  else {
   spawn=w.getSpawnPoint();check(p.posX==spawn.getX()+.5&&p.posZ==spawn.getZ()+.5,"Native player spawn drifted from the console-selected position");checks.put("initial_spawn_aligned",true);check(settings.size.containsBlock(spawn.getX(),spawn.getZ()),"Spawn outside bounds");checks.put("spawn",Arrays.asList(spawn.getX(),spawn.getY(),spawn.getZ()));
   int wood=0,ores=0;int cx=spawn.getX()>>4,cz=spawn.getZ()>>4;
   for(int a=cx-1;a<=cx+1;a++)for(int b=cz-1;b<=cz+1;b++){net.minecraft.world.chunk.Chunk chunk=w.getChunkFromChunkCoords(a,b);for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=1;y<128;y++){net.minecraft.block.Block block=chunk.getBlockState(x,y,z).getBlock();if(block==Blocks.LOG||block==Blocks.LOG2)wood++;if(block==Blocks.COAL_ORE||block==Blocks.IRON_ORE||block==Blocks.GOLD_ORE||block==Blocks.REDSTONE_ORE||block==Blocks.DIAMOND_ORE)ores++;}}
   check(wood>0,"No trees were populated near spawn");check(ores>0,"No ores were populated near spawn");checks.put("logs_near_spawn",wood);checks.put("ores_near_spawn",ores);
   BlockPos stronghold=w.findNearestStructure("Stronghold",spawn,false);check(stronghold!=null&&settings.size.containsBlock(stronghold.getX(),stronghold.getZ()),"Missing finite stronghold");checks.put("stronghold",Arrays.asList(stronghold.getX(),stronghold.getY(),stronghold.getZ()));BlockPos village=w.findNearestStructure("Village",spawn,false);if(village!=null)check(settings.size.containsBlock(village.getX(),village.getZ()),"Village locator escaped the finite grid");checks.put("finite_village_lookup",true);
   net.minecraft.world.chunk.Chunk outside=w.getChunkFromChunkCoords(27,0);check(outside.getBlockState(0,0,0).getBlock()==Blocks.STONE&&outside.getBlockState(0,62,0).getBlock()==Blocks.WATER&&outside.getBlockState(0,63,0).getBlock()==Blocks.AIR,"Outside chunk is not the console ocean continuation");
  }
  p.setHeldItem(EnumHand.MAIN_HAND,new ItemStack(Items.MAP));ItemStack first=Items.MAP.onItemRightClick(w,p,EnumHand.MAIN_HAND).getResult();MapData firstData=Items.FILLED_MAP.getMapData(first,w);
  check(firstData!=null&&firstData.scale==(reload?0:3),"First-map scale/history incorrect");
  if(!reload){check(firstData.xCenter==0&&firstData.zCenter==0,"Classic map not centered on origin");p.setPositionAndUpdate(400.5,90,.5);for(int i=0;i<32;i++)Items.FILLED_MAP.updateMapData(w,p,firstData);int painted=0;for(int z=48;z<80;z++){for(int x=118;x<128;x++)check(firstData.colors[x+z*128]==0,"Map captured beyond the world limit");for(int x=105;x<117;x++)if(firstData.colors[x+z*128]!=0)painted++;}check(painted>0,"Map sampling did not paint the in-bounds control region");checks.put("classic_map_inset",true);}
  p.inventory.mainInventory.set(1,first);p.setHeldItem(EnumHand.MAIN_HAND,ItemStack.EMPTY);MapCrafting.syncOwned(p);
  w.setWorldTime(6000);p.setPositionAndUpdate(spawn.getX()+.5,80,spawn.getZ()+.5);p.capabilities.allowFlying=true;p.capabilities.isFlying=true;p.sendPlayerAbilities();w.saveAllChunks(true,null);checks.put(reload?"map_history_reloaded":"native_map_creation",true);
 }catch(Throwable error){serverError=error;throw new RuntimeException(error);}}
 @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){if(done||e.phase!=TickEvent.Phase.END)return;ticks++;wait++;Minecraft mc=Minecraft.getMinecraft();try{
  Files.createDirectories(out);if(serverError!=null)throw new RuntimeException(serverError);check(ticks<18000,"QA timed out at stage "+stage);
  if(stage==0&&ticks>100&&mc.currentScreen instanceof GuiMainMenu){dev.legacyconsole.client.loading.ConsoleStartup.finish();mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.limitFramerate=30;mc.gameSettings.renderDistanceChunks=3;mc.gameSettings.guiScale=0;mc.gameSettings.fullScreen=false;if(mc.isFullScreen())mc.toggleFullscreen();shader(false);create=new ConsoleCreateWorld(mc.currentScreen);mc.displayGuiScreen(create);call(create,"balancedSeed",new Class<?>[]{String.class},"0");call(create,"legacyWorldSize",new Class<?>[]{int.class},0);call(create,"legacyBiomeScale",new Class<?>[]{int.class},0);call(create,"setMode",new Class<?>[]{String.class},"creative");GuiTextField name=(GuiTextField)call(create,"name",new Class<?>[]{});name.setText(SAVE);ReflectionHelper.setPrivateValue(GuiCreateWorld.class,create,SAVE,"worldName","field_146330_J");next(1);}
  if(stage==1){showOptions(mc);next(2);}
  if(stage==2&&wait>12&&frames-opened>4){List<GuiButton> bs=buttons(mc.currentScreen);if(section==0){check(bs.stream().noneMatch(b->b.id==10),"Superflat shown for Legacy");check(bs.stream().anyMatch(b->b.id==12)&&bs.stream().anyMatch(b->b.id==14),"Missing finite sliders");for(GuiButton b:bs)check(b.xPosition>=0&&b.xPosition+b.width<=mc.currentScreen.width+1&&b.yPosition>=0&&b.yPosition+b.height<=mc.currentScreen.height,"Clipped options row "+b.id);}capture(mc,section==0?"world-options":"game-options");if(section++==0)next(1);else{section=0;if(++profile<profiles.length)next(1);else{profile=1;mc.displayGuiScreen(create);for(int i=0;i<32&&(Boolean)call(create,"legacyWorld",new Class<?>[]{});i++)call(create,"cycleTerrainType",new Class<?>[]{});ConsoleWorldSettings screen=new ConsoleWorldSettings(create);mc.displayGuiScreen(screen);check(buttons(screen).stream().anyMatch(b->b.id==10),"Native world options lost Superflat");checks.put("non_legacy_options",true);for(int i=0;i<32&&!(Boolean)call(create,"legacyWorld",new Class<?>[]{});i++)call(create,"cycleTerrainType",new Class<?>[]{});check((Boolean)call(create,"legacyWorld",new Class<?>[]{}),"Cannot select Legacy again");Display.setDisplayMode(new DisplayMode(1280,720));mc.resize(Display.getWidth(),Display.getHeight());call(create,"launchWorld",new Class<?>[]{});next(3);}}}
  if(stage==3&&mc.player!=null&&mc.world!=null&&wait>80){task=mc.getIntegratedServer().addScheduledTask(()->serverChecks(mc,false));next(4);}
  if(stage==4&&task.isDone()&&wait>40){task.get();mc.displayGuiScreen(null);mc.player.rotationPitch=35;mc.player.rotationYaw=25;next(5);}
  if(stage==5&&wait>80&&frames-opened>8){capture(mc,"legacy-world");shader(true);next(6);}
  if(stage==6&&wait>80&&frames-opened>8){capture(mc,"legacy-world");shader(false);mc.world.sendQuittingDisconnectingPacket();mc.loadWorld(null);mc.displayGuiScreen(new GuiMainMenu());next(7);}
  if(stage==7&&wait>80){mc.launchIntegratedServer(SAVE,SAVE,null);next(8);}
  if(stage==8&&mc.player!=null&&wait>80){task=mc.getIntegratedServer().addScheduledTask(()->serverChecks(mc,true));next(9);}
  if(stage==9&&task.isDone()&&wait>40){task.get();mc.displayGuiScreen(null);task=mc.getIntegratedServer().addScheduledTask(()->{EntityPlayerMP p=mc.getIntegratedServer().getPlayerList().getPlayerByUUID(mc.player.getUniqueID());WorldServer w=mc.getIntegratedServer().worldServerForDimension(-1);mc.getIntegratedServer().getPlayerList().transferPlayerToDimension(p,-1,new Teleporter(w){@Override public void placeInPortal(net.minecraft.entity.Entity entity,float yaw){entity.setLocationAndAngles(.5,80,.5,yaw,0);}});});next(10);}
  if(stage==10&&task.isDone()&&mc.world!=null&&mc.world.provider.getDimension()==-1&&wait>80){task.get();check(mc.world.getWorldBorder().getDiameter()>50000000,"Finite Overworld border sent to Nether client");checks.put("nether_client_border",true);task=mc.getIntegratedServer().addScheduledTask(()->{EntityPlayerMP p=mc.getIntegratedServer().getPlayerList().getPlayerByUUID(mc.player.getUniqueID());WorldServer w=mc.getIntegratedServer().worldServerForDimension(0);mc.getIntegratedServer().getPlayerList().transferPlayerToDimension(p,0,new Teleporter(w){@Override public void placeInPortal(net.minecraft.entity.Entity entity,float yaw){entity.setLocationAndAngles(.5,80,.5,yaw,0);}});});next(11);}
  if(stage==11&&task.isDone()&&mc.world!=null&&mc.world.provider.getDimension()==0&&wait>80){task.get();check(mc.world.getWorldBorder().getDiameter()==864,"Finite border was not restored on return to Overworld");checks.put("overworld_client_border",true);Map<String,Object> report=new LinkedHashMap<>();report.put("status","passed");report.put("mod_version",LegacyConsole.VERSION);report.put("forge",net.minecraftforge.common.ForgeVersion.getVersion());report.put("optifine","1.11.2 HD U G5");report.put("checks",checks);report.put("cases",cases);Files.write(out.resolve("report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report).getBytes("UTF-8"));done=true;ConsoleCreateWorld preview=new ConsoleCreateWorld(new GuiMainMenu());mc.displayGuiScreen(preview);mc.displayGuiScreen(new ConsoleWorldSettings(preview));System.out.println("WORLD1120 PASS");}

 }catch(Throwable error){fail(error);}}
 private void fail(Throwable error){done=true;error.printStackTrace();try{Files.write(out.resolve("failure.txt"),("stage="+stage+" profile="+profile+" "+error).getBytes("UTF-8"));}catch(Exception ignored){}}
}
