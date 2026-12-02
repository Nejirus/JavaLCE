package dev.legacyqa;

import com.google.gson.*;
import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.*;
import dev.legacyconsole.client.input.*;
import dev.legacyconsole.client.ui.*;
import java.lang.reflect.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

/** Private render fixture. Shader delegates below model G5's stable GUI fields only. */
@Mod(modid="panelsqa",name="Private panel validation",version="1",clientSideOnly=true)
public class PanelsQA {
  static final Path OUT=Paths.get("/workspace/scratch/menus143/qa-results");
  static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
  final int[][] profiles={{1280,720,0},{2560,1440,1},{1440,1080,2},{3840,2160,2},{3024,1964,1}};
  final String[] names={"settings-root","audio","graphics-without-optifine","graphics-wrapper","shader-list-fixture","shader-options-fixture",
      "flat-layers","flat-biomes","flat-properties","play-load-top","play-load-middle","play-load-bottom","play-create","play-join-top","play-join-middle","play-join-bottom","play-empty",
      "loading-enter-0","loading-enter-50","loading-enter-100","loading-leave","loading-reload","loading-connecting","panorama-day","panorama-night"};
  final List<Map<String,Object>> results=new ArrayList<>();
  int stage,wait,frames,startFrame,round,profile,index,ticks;boolean done;
  public static final class PackList {
    public List<String> shaderslist=Arrays.asList("OFF","(internal)","LCE-Look-1.11.2-1.1.3.zip");
    public int getSelectedIndex(){return 2;}
  }
  public static final class GuiShaders extends GuiScreen {
    public String screenTitle="Shaders";
    public PackList shaderList=new PackList();
    @Override public void initGui(){buttonList.clear();buttonList.add(new GuiButton(200,0,0,"Done"));}
  }
  public static final class GuiShaderOptions extends GuiScreen {
    public String screenTitle="Shader Options";
    @Override public void initGui(){buttonList.clear();buttonList.add(new GuiButton(0,0,0,"Gamma: 50%"));buttonList.add(new GuiButton(200,0,0,"Done"));}
  }
  @Mod.EventHandler public void init(FMLInitializationEvent e)throws Exception{Files.createDirectories(OUT);MinecraftForge.EVENT_BUS.register(this);}
  static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
  static Object field(Object o,String name)throws Exception{
    for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException ignored){}
    throw new NoSuchFieldException(name);
  }
  static void set(Object o,String name,Object v)throws Exception{
    for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);f.set(o,v);return;}catch(NoSuchFieldException ignored){}
    throw new NoSuchFieldException(name);
  }
  static Object call(Object o,String name,Class<?>[] types,Object... args)throws Exception{
    for(Class<?> c=o instanceof Class?(Class<?>)o:o.getClass();c!=null;c=c.getSuperclass())try{Method m=c.getDeclaredMethod(name,types);m.setAccessible(true);return m.invoke(o instanceof Class?null:o,args);}catch(NoSuchMethodException ignored){}
    throw new NoSuchMethodException(name);
  }
  void choosePack(Minecraft mc,boolean plastic)throws Exception{
    Display.setDisplayMode(new DisplayMode(1280,720));mc.resize(1280,720);
    ConsolePackScreen picker=new ConsolePackScreen(new ConsoleHelpOptions(new ConsoleMainMenu()));mc.displayGuiScreen(picker);
    List<net.minecraft.client.resources.ResourcePackRepository.Entry> packs=(List<net.minecraft.client.resources.ResourcePackRepository.Entry>)field(picker,"packs");int selected=0;
    for(int i=0;i<packs.size();i++)if(packs.get(i).getResourcePackName().equals(ConsoleBuiltinPacks.PLASTIC_FILE))selected=i+1;
    check(selected>0,"Plastic v3 missing");call(picker,"activateItem",new Class<?>[]{int.class},plastic?selected:0);
  }
  public static final class LoadingMenu extends GuiScreen {
    final dev.legacyconsole.client.loading.ConsoleLoading.Kind kind;final float progress;
    LoadingMenu(dev.legacyconsole.client.loading.ConsoleLoading.Kind kind,float progress){this.kind=kind;this.progress=progress;}
    @Override public void drawScreen(int x,int y,float delta){ConsoleLoadingView.draw(width,height,new dev.legacyconsole.client.loading.ConsoleLoading.State(kind,
        kind==dev.legacyconsole.client.loading.ConsoleLoading.Kind.LEAVING?"Preparing to Save Level":"Loading level","Building terrain",progress,true),"Use a bed to set your respawn point. Keep some torches nearby to light your home.",730);}
  }
  public static final class PanoramaMenu extends GuiScreen {
    final boolean night;PanoramaMenu(boolean night){this.night=night;}
    @Override public void drawScreen(int x,int y,float delta){try{call(Ps4Panorama.class,"render",new Class<?>[]{int.class,int.class,double.class,boolean.class},width,height,8.0,night);}catch(Exception e){throw new RuntimeException(e);}}
  }
  GuiScreen extra(Minecraft mc,GuiScreen parent)throws Exception {
    if(index<=8){ConsoleFlatWorld flat=new ConsoleFlatWorld(parent,"3;minecraft:bedrock,254*minecraft:dirt,minecraft:grass;1;village",v->{});set(flat,"tab",index-6);return flat;}
    if(index<=16){
      int tab=index<=11?0:index==12?1:2;ConsolePlayScreen play=new ConsolePlayScreen(parent,tab);mc.displayGuiScreen(play);
      List<net.minecraft.world.storage.WorldSummary> worlds=(List<net.minecraft.world.storage.WorldSummary>)field(play,"worlds");worlds.clear();
      net.minecraft.client.multiplayer.ServerList servers=(net.minecraft.client.multiplayer.ServerList)field(play,"servers");
      while(servers.countServers()>0)servers.removeServerData(0);
      if(index!=16)for(int i=0;i<15;i++){
        net.minecraft.world.storage.WorldInfo info=new net.minecraft.world.storage.WorldInfo(new net.minecraft.world.WorldSettings(1,net.minecraft.world.GameType.SURVIVAL,false,false,net.minecraft.world.WorldType.DEFAULT),"QA World "+i);
        worlds.add(new net.minecraft.world.storage.WorldSummary(info,"qa-"+i,"QA World "+i,0,false));
        net.minecraft.client.multiplayer.ServerData server=new net.minecraft.client.multiplayer.ServerData("QA Server "+i,"127.0.0.1:1",false);server.pinged=true;servers.addServerData(server);
      }
      Object nav=field(play,"navigation");call(nav,"update",new Class<?>[]{int.class,int.class,int.class},worlds.size(),1,servers.countServers());
      int selected=(index==10||index==14)?7:(index==11||index==15)?14:0;
      call(nav,"select",new Class<?>[]{int.class},selected);call(play,"rebuild",new Class<?>[0]);return play;
    }
    if(index>=23)return new PanoramaMenu(index==24);
    dev.legacyconsole.client.loading.ConsoleLoading.Kind[] kinds={dev.legacyconsole.client.loading.ConsoleLoading.Kind.ENTERING,dev.legacyconsole.client.loading.ConsoleLoading.Kind.LEAVING,dev.legacyconsole.client.loading.ConsoleLoading.Kind.RELOADING,dev.legacyconsole.client.loading.ConsoleLoading.Kind.CONNECTING};
    return new LoadingMenu(kinds[index<=19?0:index-19],index==17?0:index==19?1:.5f);
  }
  void next(int value){stage=value;wait=0;startFrame=frames;}
  void open(Minecraft mc)throws Exception{
    int[] p=profiles[profile];ClientConfig.consoleUiSize=p[2];
    Display.setDisplayMode(new DisplayMode(p[0],p[1]));mc.resize(p[0],p[1]);
    GuiScreen parent=new ConsoleHelpOptions(new ConsoleMainMenu()),screen;
    if(index<3)screen=new ConsoleSettingsScreen(parent,new int[]{-1,1,3}[index]);
    else if(index>=6)screen=extra(mc,parent);
    else screen=OptifineMenus.wrap(index==3?new GuiVideoSettings(parent,mc.gameSettings):index==4?new GuiShaders():new GuiShaderOptions(),parent);
    if(mc.currentScreen!=screen)mc.displayGuiScreen(screen);next(2);
  }
  int[] pixel(Minecraft mc,GuiScreen screen,float x,float y){
    ByteBuffer b=BufferUtils.createByteBuffer(4);
    GL11.glReadPixels((int)(x*mc.displayWidth/screen.width),(int)(mc.displayHeight-y*mc.displayHeight/screen.height),1,1,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,b);
    return new int[]{b.get(0)&255,b.get(1)&255,b.get(2)&255};
  }
  void captureExtra(Minecraft mc)throws Exception {
    GuiScreen screen=mc.currentScreen;mc.getFramebuffer().bindFramebuffer(true);mc.entityRenderer.setupOverlayRendering();screen.drawScreen(8,8,0);
    Map<String,Object> row=new LinkedHashMap<>();row.put("round",round);row.put("pack",round%2==1?"Plastic":"Default");row.put("resolution",profiles[profile]);row.put("screen",names[index]);
    if(screen instanceof ConsolePlayScreen){
      Object nav=field(screen,"navigation");boolean up=(Boolean)call(nav,"canScrollUp",new Class<?>[0]),down=(Boolean)call(nav,"canScrollDown",new Class<?>[0]);
      check(up==(index==10||index==11||index==14||index==15),"Unexpected up arrow");check(down==(index==9||index==10||index==13||index==14),"Unexpected down arrow");
      float[] list=(float[])field(screen,"list");Object art=field(screen,"art");float scale=(float)field(art,"scale");
      for(boolean isUp:new boolean[]{false,true}){float[] r=(float[])call(nav.getClass(),"arrowBounds",new Class<?>[]{float[].class,float.class,boolean.class},list,scale,isUp);
        check(r[0]>=list[0]&&r[1]>=list[1]&&r[0]+r[2]<=list[0]+list[2]+.01f&&r[1]+r[3]<=list[1]+list[3]+.01f,"Arrow crosses frame");}
      row.put("up_visible",up);row.put("down_visible",down);
    }
    int error=GL11.glGetError();check(error==0,"Extra menu GL error "+error);row.put("gl_error",error);results.add(row);
    if(profile==0||profile==1)net.minecraft.util.ScreenShotHelper.saveScreenshot(OUT.toFile(),"round"+round+"-"+profiles[profile][0]+"x"+profiles[profile][1]+"-"+names[index]+".png",mc.displayWidth,mc.displayHeight,mc.getFramebuffer());
    Files.write(OUT.resolve("progress.json"),JSON.toJson(results).getBytes("UTF-8"));
  }
  void capture(Minecraft mc)throws Exception{
    GuiScreen screen=mc.currentScreen;check(screen!=null,"No menu");
    mc.getFramebuffer().bindFramebuffer(true);mc.entityRenderer.setupOverlayRendering();
    call(screen,"shell",new Class<?>[0]);
    int x=(int)field(screen,"panelX"),y=(int)field(screen,"panelY"),w=(int)field(screen,"panelW"),h=(int)field(screen,"panelH");
    int[] actual=pixel(mc,screen,x+w/2f,y+h/2f);
    Class<?> art=Class.forName("dev.legacyconsole.client.ui.Ps4MenuArt");
    call(art,"widgetAt",new Class<?>[]{String.class,float.class,float.class,float.class,float.class},"skinHDGraphics:FJ_Panel9Grid",(float)x,(float)y,(float)w,(float)h);
    int[] expected=pixel(mc,screen,x+w/2f,y+h/2f);
    check(index==0?!Arrays.equals(actual,expected):Arrays.equals(actual,expected),"Wrong panel sample "+names[index]+" actual="+Arrays.toString(actual)+" expected="+Arrays.toString(expected));
    if(round%2==1&&index>0)check(actual[2]>actual[0]+10,"Plastic panel is not blue: "+Arrays.toString(actual));
    List<GuiButton> buttons=net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(GuiScreen.class,screen,"buttonList","field_146292_n");
    for(GuiButton b:buttons)check(b.xPosition>=0&&b.xPosition+b.width<=screen.width&&b.yPosition>=0&&b.yPosition+b.height<=screen.height,"Button out of bounds");
    if(index>=3){((ControllerScreen)screen).controllerDirection(PadState.DOWN);check(mc.currentScreen==screen,"Navigation closed wrapper");}
    screen.drawScreen(8,8,0);
    int error=GL11.glGetError();check(error==0,"GL error "+error);
    String file="round"+round+"-"+profiles[profile][0]+"x"+profiles[profile][1]+"-"+names[index]+".png";
    if(profile==0||profile==1)net.minecraft.util.ScreenShotHelper.saveScreenshot(OUT.toFile(),file,mc.displayWidth,mc.displayHeight,mc.getFramebuffer());
    Map<String,Object> row=new LinkedHashMap<>();row.put("round",round);row.put("pack",round%2==1?"Plastic":"Default");row.put("resolution",profiles[profile]);row.put("screen",names[index]);row.put("panel_pixel",actual);row.put("native_panel_pixel",expected);row.put("panel_matches_native",index>0);row.put("buttons",buttons.size());row.put("gl_error",error);results.add(row);
    Files.write(OUT.resolve("progress.json"),JSON.toJson(results).getBytes("UTF-8"));
  }
  @SubscribeEvent public void render(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.END)frames++;}
  @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){
    if(done||e.phase!=TickEvent.Phase.END)return;wait++;ticks++;Minecraft mc=Minecraft.getMinecraft();
    try{
      check(ticks<14000,"Timed out");
      if(stage==0&&wait>160&&mc.currentScreen!=null){
        dev.legacyconsole.client.loading.ConsoleStartup.finish();mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.limitFramerate=60;mc.gameSettings.enableVsync=false;ClientConfig.controller=false;
        if(mc.isFullScreen())mc.toggleFullscreen();choosePack(mc,false);next(1);
      }else if(stage==1&&wait>8)open(mc);
      else if(stage==2&&wait>5&&frames-startFrame>=4){
        if(index>=6)captureExtra(mc);else capture(mc);
        if(++index<(round<2?names.length:6))open(mc);
        else if(++profile<(round<2?profiles.length:1)){index=0;open(mc);}
        else if(++round<4){profile=0;index=0;choosePack(mc,round%2==1);next(1);}
        else{
          Map<String,Object> report=new LinkedHashMap<>();report.put("status","passed");report.put("version",LegacyConsole.VERSION);report.put("cases",results);report.put("renderer","Mesa software OpenGL");report.put("optifine_runtime_present",OptifineMenus.available());report.put("shader_delegates","Private field-compatible presentation fixtures; OptiFine G5 runtime not installed");
          Files.write(OUT.resolve("report.json"),JSON.toJson(report).getBytes("UTF-8"));done=true;mc.shutdown();
        }
      }
    }catch(Throwable error){done=true;error.printStackTrace();try{Files.write(OUT.resolve("failure.txt"),("round="+round+" profile="+profile+" screen="+names[index]+" "+error).getBytes("UTF-8"));}catch(Exception ignored){}mc.shutdown();}
  }
}
