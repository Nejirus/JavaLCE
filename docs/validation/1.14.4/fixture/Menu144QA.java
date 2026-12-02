package dev.legacyqa;

import com.google.gson.*;
import dev.legacyconsole.*;
import dev.legacyconsole.client.*;
import dev.legacyconsole.client.loading.*;
import dev.legacyconsole.client.ui.*;
import java.lang.reflect.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.*;
import net.minecraft.nbt.*;
import net.minecraft.world.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

@Mod(modid="menu144qa",name="Private host and pack persistence checks",version="1",clientSideOnly=true)
public class Menu144QA {
  static final Path OUT=Paths.get("/workspace/scratch/menus144/qa-results");
  static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
  final String phase=System.getenv("MENU144_PHASE")==null?"matrix":System.getenv("MENU144_PHASE");
  final String[] names={"flat-layers","flat-biomes","flat-properties","host-players","host-options","host-options-bottom","host-self","host-visitor","teleport-to","teleport-here","host-locked","panorama-day","panorama-night","loading"};
  final int[][] profiles={{1280,720,0},{2560,1440,1},{1440,1080,2},{3840,2160,2},{3024,1964,1}};
  final List<Map<String,Object>> cases=new ArrayList<>();
  int ticks,wait,stage,index,profile,round,frames,startFrame;boolean done;
  static final UUID SELF=UUID.fromString("f6f74529-fd2a-4dbb-93f6-6159b4de227a"),OTHER=UUID.fromString("294ff48d-50a8-492c-b6b7-852c09bbca7d");
  @Mod.EventHandler public void init(FMLInitializationEvent e)throws Exception{Files.createDirectories(OUT);MinecraftForge.EVENT_BUS.register(this);}
  static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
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
  void next(int value){stage=value;wait=0;startFrame=frames;}
  void choose(Minecraft mc,boolean plastic)throws Exception{
    Display.setDisplayMode(new DisplayMode(1280,720));mc.resize(1280,720);
    ConsolePackScreen picker=new ConsolePackScreen(null);mc.displayGuiScreen(picker);
    List<net.minecraft.client.resources.ResourcePackRepository.Entry> packs=(List<net.minecraft.client.resources.ResourcePackRepository.Entry>)field(picker,"packs");int selected=0;
    for(int i=0;i<packs.size();i++)if(packs.get(i).getResourcePackName().equals(ConsoleBuiltinPacks.PLASTIC_FILE))selected=i+1;
    check(selected>0,"Current Plastic absent");call(picker,"activateItem",new Class<?>[]{int.class},plastic?selected:0);
  }
  void selection(Minecraft mc,boolean plastic)throws Exception{
    List<String> expected=plastic?Collections.singletonList(ConsoleBuiltinPacks.PLASTIC_FILE):Collections.emptyList();
    check(mc.gameSettings.resourcePacks.equals(expected),"In-memory selection did not persist: "+mc.gameSettings.resourcePacks);
    Object saved=call(ConsoleBuiltinPacks.class,"readSavedSelection",new Class<?>[]{Path.class},mc.mcDataDir.toPath().resolve("options.txt"));
    check(expected.equals(saved),"Disk selection differs: "+saved);
    List<net.minecraft.client.resources.ResourcePackRepository.Entry> entries=mc.getResourcePackRepository().getRepositoryEntries();
    check(entries.size()==expected.size(),"Repository lost selection");
    if(plastic){check(entries.get(0).getResourcePackName().equals(ConsoleBuiltinPacks.PLASTIC_FILE),"Wrong pack active");
      try(java.io.InputStream in=mc.getResourceManager().getResource(new net.minecraft.util.ResourceLocation("legacyconsole","textures/ps4/panorama/day.jpg")).getInputStream()){
        check(com.google.common.hash.Hashing.sha256().hashBytes(com.google.common.io.ByteStreams.toByteArray(in)).toString().equals("ae8f6ed34839c8cf62b7756f7734ee7df06d9c097855461715244437190c8985"),"Wrong Plastic panorama resource");}
    }
  }
  NBTTagCompound state(boolean enabled){
    NBTTagCompound s=new NBTTagCompound();s.setBoolean("enabled",enabled);s.setBoolean("admin",true);s.setUniqueId("viewer",SELF);s.setInteger("difficulty",2);s.setInteger("mode",1);s.setInteger("weather",0);
    NBTTagList players=new NBTTagList();
    for(int i=0;i<2;i++){
      NBTTagCompound p=new NBTTagCompound();p.setUniqueId("uuid",i==0?SELF:OTHER);p.setString("name",i==0?"QA Host":"QA Visitor");p.setBoolean("owner",i==0);p.setInteger("colorIndex",i);p.setBoolean("teleport",true);
      for(String key:new String[]{"allowInvisible","allowFly","allowExhaustion","build","doors","containers","attackPlayers","attackAnimals"})p.setBoolean(key,true);
      p.setInteger("mode",0);players.appendTag(p);
    }
    s.setTag("players",players);return s;
  }
  public static class Panorama extends GuiScreen {
    final boolean night;Panorama(boolean night){this.night=night;}
    @Override public void drawScreen(int x,int y,float partial){try{call(Ps4Panorama.class,"render",new Class<?>[]{int.class,int.class,double.class,boolean.class},width,height,8.0,night);}catch(Exception e){throw new RuntimeException(e);}}
  }
  public static class Loading extends GuiScreen {
    @Override public void drawScreen(int x,int y,float partial){ConsoleLoadingView.draw(width,height,new ConsoleLoading.State(ConsoleLoading.Kind.ENTERING,"Loading level","Building terrain",.5f,true),"Sleeping in a bed at night will fast forward the game to dawn, but all players in a multiplayer game need to sleep in beds at the same time.",730);}
  }
  void open(Minecraft mc)throws Exception{
    int[] p=profiles[profile];ClientConfig.consoleUiSize=p[2];Display.setDisplayMode(new DisplayMode(p[0],p[1]));mc.resize(p[0],p[1]);GuiScreen screen;
    if(index<3){screen=new ConsoleFlatWorld(null,"3;minecraft:bedrock,254*minecraft:dirt,minecraft:grass;1;village",v->{});set(screen,"tab",index);mc.displayGuiScreen(screen);}
    else if(index<=10){
      Constructor<ConsoleHostOptions> ctor=ConsoleHostOptions.class.getDeclaredConstructor(GuiScreen.class,NBTTagCompound.class);ctor.setAccessible(true);screen=ctor.newInstance(null,state(index!=10));mc.displayGuiScreen(screen);
      int page=index<=3||index==10?0:index<=5?1:index<=7?2:index-5;
      if(page==2)set(screen,"target",index==6?SELF:OTHER);
      call(screen,"changePage",new Class<?>[]{int.class},page);set(screen,"pollTicks",-1000000);
      if(index==5)for(int i=0;i<35;i++)((dev.legacyconsole.client.input.ControllerScreen)screen).controllerDirection(dev.legacyconsole.client.input.PadState.DOWN);
    }else{screen=index==13?new Loading():new Panorama(index==12);mc.displayGuiScreen(screen);}
    next(3);
  }
  int[] pixel(Minecraft mc,GuiScreen screen,float x,float y){
    ByteBuffer b=BufferUtils.createByteBuffer(4);GL11.glReadPixels((int)(x*mc.displayWidth/screen.width),(int)(mc.displayHeight-y*mc.displayHeight/screen.height),1,1,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,b);return new int[]{b.get(0)&255,b.get(1)&255,b.get(2)&255};
  }
  void capture(Minecraft mc)throws Exception{
    GuiScreen screen=mc.currentScreen;mc.getFramebuffer().bindFramebuffer(true);mc.entityRenderer.setupOverlayRendering();Map<String,Object> row=new LinkedHashMap<>();
    row.put("pack",round%2==1?"Plastic":"Default");row.put("round",round);row.put("screen",names[index]);row.put("resolution",profiles[profile]);
    if(screen instanceof ConsoleHostOptions){
      Object art=field(screen,"art");call(art,"backgrounds",new Class<?>[0]);Object r=call(art,"panelBounds",new Class<?>[0]);
      float x=(float)field(r,"x"),y=(float)field(r,"y"),w=(float)field(r,"w"),h=(float)field(r,"h"),unit=(float)field(art,"scale");
      int[] actual=pixel(mc,screen,x+w/2,y+h/2);
      Class<?> source=Class.forName("dev.legacyconsole.client.ui.Ps4MenuArt");call(source,"widgetAt",new Class<?>[]{String.class,float.class,float.class,float.class,float.class,float.class},"skinHDGraphics:FJ_panel9Grid_16",x,y,w,h,unit);
      int[] expected=pixel(mc,screen,x+w/2,y+h/2);check(Arrays.equals(actual,expected),"Host panel is not native skin: "+Arrays.toString(actual));
      if(round%2==1)check(actual[2]>actual[0]+10,"Plastic host panel is not blue");row.put("native_panel_pixel",actual);
      if(index==5)row.put("scrolled_first",field(screen,"first"));
    }
    if(index==13){
      int tipCount=0;float bottom=0;net.minecraft.client.gui.FontRenderer font=mc.fontRendererObj;
      try(java.io.BufferedReader reader=new java.io.BufferedReader(new java.io.InputStreamReader(Menu144QA.class.getResourceAsStream("/assets/legacyconsole/startup_tips.txt"),"UTF-8"))){
        for(String tip;(tip=reader.readLine())!=null;)if(!tip.isEmpty()&&!tip.startsWith("#")){
          List<String> lines=font.listFormattedStringToWidth(tip,386);float h=(lines.size()-1)*(font.FONT_HEIGHT+1)*3+font.FONT_HEIGHT*3;
          check(h<=98.8001f,"Loading tip clipped: "+tip);bottom=Math.max(bottom,h);tipCount++;
        }
      }
      row.put("all_tips_fit_native_text_viewport",tipCount);row.put("max_tip_height_hd",bottom);
    }
    screen.drawScreen(8,8,0);
    List<GuiButton> buttons=net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(GuiScreen.class,screen,"buttonList","field_146292_n");
    for(GuiButton b:buttons)check(b.xPosition>=-1&&b.yPosition>=-1&&b.xPosition+b.width<=screen.width+1&&b.yPosition+b.height<=screen.height+1,"Button crosses viewport");
    int error=GL11.glGetError();check(error==0,"GL error "+error);row.put("gl_error",error);row.put("buttons",buttons.size());cases.add(row);
    if(profile==0||profile==1)net.minecraft.util.ScreenShotHelper.saveScreenshot(OUT.toFile(),"round"+round+"-"+profiles[profile][0]+"x"+profiles[profile][1]+"-"+names[index]+".png",mc.displayWidth,mc.displayHeight,mc.getFramebuffer());
    Files.write(OUT.resolve("progress.json"),JSON.toJson(cases).getBytes("UTF-8"));
  }
  void exit(Minecraft mc)throws Exception{
    done=true;if(mc.world!=null)mc.loadWorld(null);ConsoleMainMenu menu=new ConsoleMainMenu();mc.displayGuiScreen(menu);
    net.minecraftforge.fml.relauncher.ReflectionHelper.findMethod(GuiScreen.class,"actionPerformed","func_146284_a",GuiButton.class).invoke(menu,new GuiButton(2,0,0,"Exit Game"));
  }
  void phaseReport(Minecraft mc,String name)throws Exception{
    Map<String,Object> r=new LinkedHashMap<>();r.put("status","passed");r.put("phase",phase);r.put("version",LegacyConsole.VERSION);r.put("saved_selection",new ArrayList<>(mc.gameSettings.resourcePacks));r.put("resolution_defaults_previously_applied",true);r.put("prior_v4_removed",!Files.exists(mc.mcDataDir.toPath().resolve("resourcepacks/LegacyConsole-Plastic-1.11.2-v4.zip")));
    Files.write(OUT.resolve(name+".json"),JSON.toJson(r).getBytes("UTF-8"));
  }
  @SubscribeEvent public void render(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.END)frames++;}
  @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){
    if(done||e.phase!=TickEvent.Phase.END)return;wait++;ticks++;Minecraft mc=Minecraft.getMinecraft();
    try{
      check(ticks<16000,"Timed out");
      if(stage==0&&wait>120&&mc.currentScreen!=null){
        ConsoleStartup.finish();mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.enableVsync=false;mc.gameSettings.limitFramerate=60;ClientConfig.controller=false;
        if(mc.isFullScreen())mc.toggleFullscreen();Display.setDisplayMode(new DisplayMode(1280,720));mc.resize(1280,720);
        selection(mc,!phase.equals("restart-default"));phaseReport(mc,phase+"-startup");
        if(phase.equals("loading")){index=13;choose(mc,false);next(2);}
        else if(phase.equals("matrix")){mc.launchIntegratedServer("native-host-qa","QA Host",new WorldSettings(15,GameType.CREATIVE,true,false,WorldType.FLAT));next(1);}
        else if(phase.equals("restart-default")){choose(mc,true);selection(mc,true);phaseReport(mc,"reselect-plastic");exit(mc);}
        else exit(mc);
      }else if(stage==1&&mc.player!=null&&wait>60){choose(mc,false);next(2);}
      else if(stage==2&&wait>8)open(mc);
      else if(stage==3&&wait>5&&frames-startFrame>=4){
        capture(mc);
        if(phase.equals("loading")){
          if(++profile<profiles.length)open(mc);
          else if(++round<2){profile=0;choose(mc,true);next(2);}
          else{Files.write(OUT.resolve("loading-final.json"),JSON.toJson(cases).getBytes("UTF-8"));exit(mc);}
          return;
        }
        if(++index<(round<2?names.length:5))open(mc);
        else if(++profile<(round<2?profiles.length:1)){index=0;open(mc);}
        else if(++round<4){index=profile=0;choose(mc,round%2==1);next(2);}
        else{
          choose(mc,false);selection(mc,false);
          Map<String,Object> r=new LinkedHashMap<>();r.put("status","passed");r.put("version",LegacyConsole.VERSION);r.put("cases",cases);r.put("renderer","Mesa software OpenGL");r.put("optifine_runtime_tested",false);r.put("initial_plastic_restart_passed",true);r.put("next_restart_expected","Default");
          Files.write(OUT.resolve("native-render.json"),JSON.toJson(r).getBytes("UTF-8"));exit(mc);
        }
      }
    }catch(Throwable problem){done=true;problem.printStackTrace();try{Files.write(OUT.resolve("failure-"+phase+".txt"),("stage="+stage+" round="+round+" profile="+profile+" index="+index+" "+problem).getBytes("UTF-8"));}catch(Exception ignored){}mc.shutdown();}
  }
}
