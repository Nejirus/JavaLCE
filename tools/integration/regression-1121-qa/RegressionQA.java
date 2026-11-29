package dev.legacyqa;

import com.google.gson.*;
import dev.legacyconsole.*;
import dev.legacyconsole.client.*;
import dev.legacyconsole.client.input.*;
import dev.legacyconsole.client.loading.*;
import dev.legacyconsole.client.ui.*;
import dev.legacyconsole.worldgen.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.init.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.storage.*;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.opengl.*;

/** Private production-client regression fixture. Never packaged in the release mod. */
@Mod(modid="legacyqa",name="Private 1.12.1 regression QA",version="1",clientSideOnly=true)
public final class RegressionQA {
  private final Path out=Paths.get("/workspace/qa1112/regression1121-results");
  private int stage,ticks,wait,frames,opened,scenario,profile;
  private boolean done,sawBalanced,look;
  private Future<?> task;
  private volatile Throwable serverError;
  private final List<Map<String,Object>> worlds=new ArrayList<>();
  private final Map<String,Object> checks=new LinkedHashMap<>();
  private final Set<String> progressKinds=new LinkedHashSet<>();
  private final Set<String> captures=new LinkedHashSet<>();
  private final String[] seeds={"TNT","-8428197595225861141",""};
  private final String[] saves={"qa1121-tnt-classic-small","qa1121-log-large-medium","qa1121-blank-balanced-classic"};
  private final int[][] profiles={{1280,720},{2560,1440},{1920,1080},{1440,1080},{3840,2160},{3024,1964}};
  private ConsoleCreateWorld create;
  private ConsolePlayScreen play;
  private GuiScreen parent;
  private GuiConnecting connecting;
  private GuiScreenWorking working;
  private ServerSocket sink;
  private volatile Socket accepted;
  private long balancedSeed;

  @Mod.EventHandler public void init(FMLInitializationEvent e){MinecraftForge.EVENT_BUS.register(this);}
  private static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
  private void next(int value){stage=value;wait=0;opened=frames;System.out.println("REGRESSION1121 STAGE "+stage+" scenario="+scenario);}
  private Object call(Object target,String name,Class<?>[] types,Object...args)throws Exception{Method m=target.getClass().getDeclaredMethod(name,types);m.setAccessible(true);return m.invoke(target,args);}
  private static Object field(Object target,String name)throws Exception{Field f=target.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(target);}
  private void primary(GuiScreen screen)throws Exception{ReflectionHelper.findMethod(GuiScreen.class,"actionPerformed","func_146284_a",GuiButton.class).invoke(screen,new GuiButton(0,0,0,"Launch"));}
  private void shader(boolean value)throws Exception{look=value;Class<?> c=Class.forName("net.optifine.shaders.Shaders");c.getMethod("setShaderPack",String.class).invoke(null,value?"LCE-Look-1.11.2-1.1.3.zip":"OFF");c.getMethod("uninit").invoke(null);}
  private void capture(Minecraft mc,String label)throws Exception{
    check(GL11.glGetError()==0,"OpenGL error in "+label);
    ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",out.resolve(label+".png").toFile());captures.add(label);
    System.out.println("REGRESSION1121 CAPTURE "+label+" "+mc.displayWidth+"x"+mc.displayHeight);
  }
  private final class Probe extends LoadingScreenRenderer {
    Probe(Minecraft mc){super(mc);}
    @Override public void setLoadingProgress(int amount){
      super.setLoadingProgress(amount);
      try{
        Field f=ConsoleLoading.class.getDeclaredField("lastKind");f.setAccessible(true);String kind=f.get(null).toString();progressKinds.add(kind);
        String key="native-progress-"+kind.toLowerCase(Locale.ROOT);
        Minecraft game=Minecraft.getMinecraft(); boolean spawnProgress=kind.equals("ENTERING")&&game.getIntegratedServer()!=null&&game.getIntegratedServer().currentTask!=null&&game.getIntegratedServer().percentDone>10;
        if(!kind.equals("NONE")&&!captures.contains(key)&&(amount>0||spawnProgress||kind.equals("LEAVING")||kind.equals("RELOADING"))){
          Framebuffer fb=ReflectionHelper.getPrivateValue(LoadingScreenRenderer.class,this,"framebuffer","field_146588_g");
          check(GL11.glGetError()==0,"OpenGL error in native "+kind);
          ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(fb.framebufferWidth,fb.framebufferHeight,fb),"png",out.resolve(key+".png").toFile());captures.add(key);if(spawnProgress)checks.put("native_spawn_progress",game.getIntegratedServer().percentDone);
        }
      }catch(Throwable error){serverError=error;}
    }
  }
  private void configure(Minecraft mc)throws Exception{
    create=new ConsoleCreateWorld(new ConsoleMainMenu());mc.displayGuiScreen(create);
    call(create,"balancedSeed",new Class<?>[]{String.class},seeds[scenario]);
    call(create,"legacyWorldSize",new Class<?>[]{int.class},scenario==1?3:0);
    call(create,"legacyBiomeScale",new Class<?>[]{int.class},scenario==1?1:0);
    call(create,"setMode",new Class<?>[]{String.class},"creative");
    ((GuiTextField)call(create,"name",new Class<?>[]{})).setText(saves[scenario]);
    ReflectionHelper.setPrivateValue(GuiCreateWorld.class,create,saves[scenario],"worldName","field_146330_J");
  }
  private void leave(Minecraft mc){mc.world.sendQuittingDisconnectingPacket();mc.loadWorld(null);mc.displayGuiScreen(new ConsoleMainMenu());}
  private void serverChecks(Minecraft mc,boolean reload){try{
    WorldServer world=mc.getIntegratedServer().worldServerForDimension(0);
    check(LegacyWorldType.isOverworld(world),"Legacy type missing");check(world.getBiomeProvider() instanceof LegacyBiomeProvider,"Legacy biome provider missing");
    LegacyWorldSettings options=LegacyWorldSettings.parse(world.getWorldInfo().getGeneratorOptions());
    check(options.size==(scenario==1?Ps4WorldSize.LARGE:Ps4WorldSize.CLASSIC),"Wrong size");check(options.scale==(scenario==1?Ps4BiomeScale.MEDIUM:Ps4BiomeScale.SMALL),"Wrong biome scale");
    long expected=scenario==0?83226L:scenario==1?-8428197595225861141L:reload?balancedSeed:world.getSeed();
    check(world.getSeed()==expected,"Wrong seed "+world.getSeed()+" expected "+expected);
    if(scenario==2&&!reload)balancedSeed=world.getSeed();
    BlockPos spawn=world.getSpawnPoint();check(options.size.containsBlock(spawn.getX(),spawn.getZ()),"Spawn outside finite border");
    check(world.getWorldBorder().getDiameter()==options.size.blocks,"Wrong border diameter");
    int pumpkins=0;Set<String> facing=new LinkedHashSet<>();
    int[][] chunks=scenario==1?new int[][]{{-2,-4},{-3,-3},{-3,-4},{11,10},{10,10},{11,9}}:new int[][]{{spawn.getX()>>4,spawn.getZ()>>4},{(spawn.getX()>>4)+1,spawn.getZ()>>4},{spawn.getX()>>4,(spawn.getZ()>>4)+1}};
    for(int[] chunk:chunks){net.minecraft.world.chunk.Chunk c=world.getChunkFromChunkCoords(chunk[0],chunk[1]);for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=1;y<128;y++)if(c.getBlockState(x,y,z).getBlock()==Blocks.PUMPKIN){pumpkins++;facing.add(c.getBlockState(x,y,z).getValue(net.minecraft.block.BlockPumpkin.FACING).getName());}}
    world.saveAllChunks(true,null);world.setWorldTime(6000);
    net.minecraft.entity.player.EntityPlayerMP p=mc.getIntegratedServer().getPlayerList().getPlayerByUUID(mc.player.getUniqueID());p.setPositionAndUpdate(spawn.getX()+.5,80,spawn.getZ()+.5);p.capabilities.allowFlying=true;p.capabilities.isFlying=true;p.sendPlayerAbilities();
    Map<String,Object> row=new LinkedHashMap<>();row.put("scenario",scenario);row.put("input",seeds[scenario]);row.put("seed",world.getSeed());row.put("reload",reload);row.put("world_ticks",world.getTotalWorldTime());row.put("size",options.size.toString());row.put("biomes",options.scale.toString());row.put("spawn",Arrays.asList(spawn.getX(),spawn.getY(),spawn.getZ()));row.put("populated_chunks_checked",chunks);row.put("pumpkins",pumpkins);row.put("pumpkin_facings",facing);worlds.add(row);
  }catch(Throwable error){serverError=error;throw new RuntimeException(error);}}
  @SubscribeEvent public void pre(GuiScreenEvent.DrawScreenEvent.Pre e){if(done||stage!=26)return;try{int[] p=profiles[profile];Minecraft mc=Minecraft.getMinecraft();if(mc.displayWidth!=p[0]||mc.getFramebuffer().framebufferWidth!=p[0])mc.resize(p[0],p[1]);}catch(Throwable error){fail(error);}}
  @SubscribeEvent public void render(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.END)frames++;}
  @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){if(done||e.phase!=TickEvent.Phase.END)return;ticks++;wait++;Minecraft mc=Minecraft.getMinecraft();try{
    Files.createDirectories(out);if(stage>0&&stage<25&&!(mc.loadingScreen instanceof Probe))mc.loadingScreen=new Probe(mc);if(serverError!=null)throw new RuntimeException(serverError);check(ticks<18000,"Timed out stage "+stage);
    switch(stage){
      case 0:if(ticks>100&&mc.currentScreen instanceof GuiMainMenu){ConsoleStartup.finish();mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.limitFramerate=30;mc.gameSettings.renderDistanceChunks=3;mc.gameSettings.guiScale=0;mc.gameSettings.fullScreen=false;if(mc.isFullScreen())mc.toggleFullscreen();shader(false);mc.loadingScreen=new Probe(mc);next(1);}break;
      case 1:if(wait>12&&frames-opened>4){capture(mc,"menu-title");mc.displayGuiScreen(new ConsoleHelpOptions(new ConsoleMainMenu()));next(28);}break;
      case 2:if(wait>12&&frames-opened>4){capture(mc,"menu-create");mc.displayGuiScreen(new ConsoleWorldSettings(create));next(3);}break;
      case 3:if(wait>12&&frames-opened>4){capture(mc,"menu-world-options");play=new ConsolePlayScreen(new ConsoleMainMenu(),0);mc.displayGuiScreen(play);next(4);}break;
      case 4:if(wait>12&&frames-opened>4){capture(mc,"menu-play");ConsoleJoinGame join=new ConsoleJoinGame(play,new ServerData("QA server","127.0.0.1",false));Field f=ConsoleJoinGame.class.getDeclaredField("started");f.setAccessible(true);f.set(join,true);mc.displayGuiScreen(join);next(5);}break;
      case 5:if(wait>12&&frames-opened>4){capture(mc,"menu-join");configure(mc);primary(create);next(6);}break;
      case 6:if(mc.currentScreen instanceof ConsoleBalancedSeed)sawBalanced=true;if(mc.player!=null&&mc.world!=null&&wait>180){task=mc.getIntegratedServer().addScheduledTask(()->serverChecks(mc,false));next(7);}break;
      case 7:if(task.isDone()&&wait>40){task.get();mc.displayGuiScreen(null);mc.player.rotationPitch=35;mc.player.rotationYaw=25;next(8);}break;
      case 8:if(wait>60&&frames-opened>6){capture(mc,"world-"+scenario);if(scenario==0){shader(true);next(9);}else{leave(mc);next(scenario==1?17:19);}}break;
      case 9:if(wait>60&&frames-opened>6){capture(mc,"world-tnt-look");shader(false);mc.displayGuiScreen(new ConsolePauseMenu());next(10);}break;
      case 10:if(wait>12&&frames-opened>4){capture(mc,"menu-pause-day");task=mc.getIntegratedServer().addScheduledTask(()->mc.getIntegratedServer().worldServerForDimension(0).setWorldTime(18000));next(11);}break;
      case 11:if(task.isDone()&&wait>50){task.get();capture(mc,"menu-pause-night");leave(mc);next(12);}break;
      case 12:if(wait>50){play=new ConsolePlayScreen(new ConsoleMainMenu(),0);mc.displayGuiScreen(play);WorldSummary summary=null;for(WorldSummary candidate:mc.getSaveLoader().getSaveList())if(candidate.getFileName().equals(saves[0]))summary=candidate;check(summary!=null,"Saved TNT world not found");mc.displayGuiScreen(new ConsoleLoadWorld(play,summary));next(13);}break;
      case 13:if(wait>12&&frames-opened>4){capture(mc,"menu-load");primary(mc.currentScreen);next(14);}break;
      case 14:if(mc.player!=null&&mc.world!=null&&wait>100){task=mc.getIntegratedServer().addScheduledTask(()->serverChecks(mc,true));next(15);}break;
      case 15:if(task.isDone()&&wait>40){task.get();leave(mc);next(16);}break;
      case 16:if(wait>50){scenario=1;configure(mc);primary(create);next(6);}break;
      case 17:if(wait>50){scenario=2;configure(mc);check((Boolean)call(create,"findBalancedSeed",new Class<?>[]{}),"Blank-seed balanced path was not enabled");primary(create);check(mc.currentScreen instanceof ConsoleBalancedSeed,"Blank seed did not launch native search screen");sawBalanced=true;next(18);}break;
      case 18:if(mc.currentScreen instanceof ConsoleBalancedSeed&&wait==10)capture(mc,"balanced-seed-search");if(mc.player!=null&&mc.world!=null){next(6);}break;
      case 19:if(wait>50){mc.launchIntegratedServer(saves[2],saves[2],null);next(20);}break;
      case 20:if(mc.player!=null&&mc.world!=null&&wait>100){task=mc.getIntegratedServer().addScheduledTask(()->serverChecks(mc,true));next(21);}break;
      case 21:if(task.isDone()&&wait>40){task.get();leave(mc);next(22);}break;
      case 22:if(wait>50){mc.refreshResources();check(!(Boolean)fieldStatic(ConsoleLoading.class,"reloading"),"Resource reload presentation did not finish");checks.put("resource_reload_completed",true);next(23);}break;
      case 23:if(wait>40){sink=new ServerSocket(0,1,InetAddress.getLoopbackAddress());Thread thread=new Thread(()->{try{accepted=sink.accept();}catch(Exception ignored){}},"Private QA login sink");thread.setDaemon(true);thread.start();parent=new ConsoleMainMenu();connecting=new GuiConnecting(parent,mc,"127.0.0.1",sink.getLocalPort());mc.displayGuiScreen(connecting);next(24);}break;
      case 24:if(wait>40&&accepted!=null){check(mc.currentScreen==connecting,"Pending join unexpectedly completed");capture(mc,"native-joining");check(ConsoleLoading.cancelConnection(),"Native connection cancel unavailable");check((Boolean)ReflectionHelper.getPrivateValue(GuiConnecting.class,connecting,"cancel","field_146373_h"),"Native cancellation flag was not set");check(mc.currentScreen==parent,"Cancel did not return to original parent");accepted.close();sink.close();checks.put("native_join_cancel",true);next(25);}break;
      case 25:if(wait>20){profile=0;showWorking(mc);next(26);}break;
      case 26:if(wait>12&&frames-opened>4){capture(mc,"loading-"+profiles[profile][0]+"x"+profiles[profile][1]);if(++profile<profiles.length){showWorking(mc);next(26);}else{mc.resize(Display.getWidth(),Display.getHeight());working.setDoneWorking();next(27);}}break;
      case 28:if(wait>12&&frames-opened>4){capture(mc,"menu-help-options");mc.displayGuiScreen(new ConsoleSettingsScreen(mc.currentScreen));next(29);}break;
      case 29:if(wait>12&&frames-opened>4){capture(mc,"menu-settings");mc.displayGuiScreen(new ConsoleSettingsScreen(mc.currentScreen,3));next(30);}break;
      case 30:if(wait>12&&frames-opened>4){capture(mc,"menu-graphics-settings");configure(mc);next(2);}break;
      case 27:if(wait>40){check(mc.currentScreen!=working,"Native progress completion screen stuck");checks.put("native_working_completion",true);checks.put("balanced_seed_screen",sawBalanced);check(progressKinds.contains("ENTERING")&&progressKinds.contains("LEAVING")&&progressKinds.contains("RELOADING"),"Missing native loading transitions: "+progressKinds);checks.put("native_progress_kinds",progressKinds);Map<String,Object> report=new LinkedHashMap<>();report.put("status","passed");report.put("mod_version",LegacyConsole.VERSION);report.put("forge",net.minecraftforge.common.ForgeVersion.getVersion());report.put("optifine","1.11.2 HD U G5");report.put("worlds",worlds);report.put("checks",checks);report.put("captures",captures);report.put("resolution_note","Framebuffer render tests on Linux software GL; not physical Retina or 4K hardware tests.");Files.write(out.resolve("report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report).getBytes("UTF-8"));done=true;mc.displayGuiScreen(new ConsoleMainMenu());System.out.println("REGRESSION1121 PASS");}break;
    }
  }catch(Throwable error){fail(error);}}
  private static Object fieldStatic(Class<?> type,String name)throws Exception{Field f=type.getDeclaredField(name);f.setAccessible(true);return f.get(null);}
  private void showWorking(Minecraft mc){int[] p=profiles[profile];mc.resize(p[0],p[1]);working=new GuiScreenWorking();working.resetProgressAndMessage("Loading level");working.displayLoadingString("Loading spawn area");working.setLoadingProgress(62);mc.displayGuiScreen(working);}
  private void fail(Throwable error){done=true;error.printStackTrace();try{Files.createDirectories(out);Files.write(out.resolve("failure.txt"),("stage="+stage+" scenario="+scenario+" "+error).getBytes("UTF-8"));}catch(Exception ignored){}}
}
