package dev.legacyqa;

import com.google.gson.*;
import dev.legacyconsole.*;
import dev.legacyconsole.client.*;
import dev.legacyconsole.client.input.*;
import dev.legacyconsole.client.ui.*;
import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.multiplayer.*;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.world.*;
import net.minecraft.world.gen.FlatGeneratorInfo;
import net.minecraft.world.storage.WorldSummary;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import org.lwjgl.opengl.*;

@Mod(modid="menusqa",name="Private native menu validation",version="1",clientSideOnly=true)
public class MenusQA {
  static final Path OUT=Paths.get("/workspace/scratch/menus142/qa-cleanup-results");
  static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
  final List<Map<String,Object>> results=new ArrayList<>();
  final String[] names={"settings","settings-options","settings-audio","settings-controls","settings-ui",
      "play-load","play-create","play-join","create-world","load-world","more-world","more-game",
      "creative-first","creative-last","flat-layers","flat-biomes","flat-properties","flat-layer-options","flat-edit","flat-presets","create-preview-plastic","load-preview-plastic","load-more-options","texture-packs","help-options"};
  final int[][] profiles={{1280,720,0}};
  int stage,ticks,wait,pack,profile,index,frames,startFrame;boolean done;
  int mx=8,my=8;
  int titleRound,titleIndex;boolean observedMissingBackground;
  final List<Map<String,Object>> titleResults=new ArrayList<>();

  @Mod.EventHandler public void init(FMLInitializationEvent event) throws Exception {
    Files.createDirectories(OUT);MinecraftForge.EVENT_BUS.register(this);
  }
  static void check(boolean condition,String reason){if(!condition)throw new AssertionError(reason);}
  static Object field(Object o,String name)throws Exception {
    for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{
      Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }catch(NoSuchFieldException ignored){}
    throw new NoSuchFieldException(name);
  }
  static void set(Object o,String name,Object value)throws Exception {
    for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{
      Field f=c.getDeclaredField(name);f.setAccessible(true);f.set(o,value);return;
    }catch(NoSuchFieldException ignored){}
    throw new NoSuchFieldException(name);
  }
  static Object call(Object o,String name,Class<?>[] types,Object... args)throws Exception {
    for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{
      Method m=c.getDeclaredMethod(name,types);m.setAccessible(true);return m.invoke(o,args);
    }catch(NoSuchMethodException ignored){}
    throw new NoSuchMethodException(name);
  }
  void next(int value){stage=value;wait=0;startFrame=frames;}
  void fail(Throwable e){
    done=true;e.printStackTrace();
    try{Files.write(OUT.resolve("failure.txt"),("pack="+pack+" profile="+profile+" menu="+names[index]+" stage="+stage+" "+e).getBytes("UTF-8"));}catch(Exception ignored){}
  }
  void choosePack(Minecraft mc,boolean plastic)throws Exception {
    mc.displayGuiScreen(null);
    Display.setDisplayMode(new DisplayMode(1280,720));mc.resize(1280,720);
    Class<?> type=Class.forName("dev.legacyconsole.client.ui.ConsolePacks$Selection");
    Constructor<?> ctor=type.getDeclaredConstructor();ctor.setAccessible(true);Object selection=ctor.newInstance();
    List<net.minecraft.client.resources.ResourcePackRepository.Entry> entries=(List<net.minecraft.client.resources.ResourcePackRepository.Entry>)field(selection,"entries");
    int choice=0;
    for(int i=0;i<entries.size();i++)if(entries.get(i).getResourcePackName().equals(ConsoleBuiltinPacks.PLASTIC_FILE))choice=i+1;
    check(choice>0,"Plastic v3 not installed");
    set(selection,"preview",plastic?choice:0);
    call(selection,"activate",new Class<?>[]{GuiScreen.class},new Object[]{null});
  }
  GuiScreen screen(Minecraft mc,int which)throws Exception {
    if(which==22) {
      ConsoleLoadWorld load=new ConsoleLoadWorld(new ConsolePlayScreen(null,0),mc.getSaveLoader().getSaveList().get(0));
      mc.displayGuiScreen(load);return new ConsoleWorldSettings(load);
    }
    if(which==23)return new ConsolePackScreen(null);
    if(which==24)return new ConsoleHelpOptions(new ConsoleMainMenu());
    if(which>=20) {
      GuiScreen preview=which==20?new ConsoleCreateWorld(null):new ConsoleLoadWorld(new ConsolePlayScreen(null,0),mc.getSaveLoader().getSaveList().get(0));
      mc.displayGuiScreen(preview);
      Object selection=field(preview,"packs");
      List<net.minecraft.client.resources.ResourcePackRepository.Entry> packs=(List<net.minecraft.client.resources.ResourcePackRepository.Entry>)field(selection,"entries");
      for(int i=0;i<packs.size();i++)if(packs.get(i).getResourcePackName().equals(ConsoleBuiltinPacks.PLASTIC_FILE))set(selection,"preview",i+1);
      check(((String)call(selection,"description",new Class<?>[0])).startsWith("A brightly colored"),"Native catalog description missing");
      return preview;
    }
    if(which<5)return new ConsoleSettingsScreen(null,new int[]{-1,0,1,2,4}[which]);
    if(which<8){
      ServerList list=new ServerList(mc);
      if(list.countServers()==0){list.addServerData(new ServerData("QA Added Server","127.0.0.1:1",false));list.saveServerList();}
      return new ConsolePlayScreen(null,which-5);
    }
    if(which==8)return new ConsoleCreateWorld(null);
    if(which==9)return new ConsoleLoadWorld(new ConsolePlayScreen(null,0),mc.getSaveLoader().getSaveList().get(0));
    if(which==10||which==11){
      ConsoleCreateWorld create=new ConsoleCreateWorld(null);mc.displayGuiScreen(create);
      ConsoleWorldSettings more=new ConsoleWorldSettings(create);set(more,"section",which-10);return more;
    }
    if(which==12||which==13){
      ConsoleCreativeScreen creative=new ConsoleCreativeScreen(mc.player);mc.displayGuiScreen(creative);
      if(which==13)call(creative,"choose",new Class<?>[]{int.class},7);
      return creative;
    }
    ConsoleFlatWorld flat=new ConsoleFlatWorld(null,FlatGeneratorInfo.getDefaultFlatGenerator().toString(),s->{});
    if(which<17){set(flat,"tab",which-14);return flat;}
    mc.displayGuiScreen(flat);
    if(which==17){
      call(flat,"activate",new Class<?>[0]);return mc.currentScreen;
    }
    if(which==18){
      Class<?> type=Class.forName("dev.legacyconsole.client.ui.ConsoleFlatLayerSelector");
      Constructor<?> ctor=type.getDeclaredConstructors()[0];ctor.setAccessible(true);
      Class<?> apply=Class.forName("dev.legacyconsole.client.ui.ConsoleFlatLayerSelector$Apply");
      Object callback=Proxy.newProxyInstance(getClass().getClassLoader(),new Class<?>[]{apply},(p,m,a)->null);
      return (GuiScreen)ctor.newInstance(flat,new net.minecraft.world.gen.FlatLayerInfo(3,3,Blocks.DIRT,0),250,true,callback);
    }
    return new ConsolePresetScreen(flat,true,s->{});
  }
  void open(Minecraft mc,GuiScreen screen) {
    mc.displayGuiScreen(screen);
    if(screen instanceof ConsolePlayScreen) {
      // Force only the render matrix after verifying the production in-game route is blocked.
      mc.currentScreen=screen;
      ScaledResolution resolution=new ScaledResolution(mc);
      screen.setWorldAndResolution(mc,resolution.getScaledWidth(),resolution.getScaledHeight());
    }
  }
  void capture(Minecraft mc)throws Exception {
    GuiScreen screen=mc.currentScreen;
    check(screen!=null,"Menu closed unexpectedly");
    List<GuiButton> buttons=net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(GuiScreen.class,screen,"buttonList","field_146292_n");
    for(GuiButton b:buttons)if(b.visible){
      check(b.xPosition>=-2 && b.yPosition>=-2 && b.xPosition+b.width<=screen.width+2 && b.yPosition+b.height<=screen.height+2,
          "Offscreen button "+b.id+" "+b.xPosition+","+b.yPosition+" "+b.width+"x"+b.height+" canvas "+screen.width+"x"+screen.height);
    }
    if(screen instanceof ConsolePlayScreen) {
      Object nav=field(screen,"navigation");
      check(((int[])field(nav,"count"))[1]==1,"Create lists installed packs instead of bundled-world choices");
    }
    if(index==22)check((int)field(screen,"section")==0,"Load options tab is on the right");
    if(screen instanceof ConsoleCreativeScreen){
      GuiContainer c=(GuiContainer)screen;
      check(c.inventorySlots.inventorySlots.size()==59,"Creative slot count");
      for(net.minecraft.inventory.Slot slot:c.inventorySlots.inventorySlots){
        int[] r=((ControllerScreen)c).controllerSlotBounds(slot);
        check(c.getGuiLeft()+r[0]>=0 && c.getGuiLeft()+r[0]+r[2]<=screen.width,"Creative holder outside canvas");
        check(c.getGuiTop()+r[1]>=0 && c.getGuiTop()+r[1]+r[3]<=screen.height,"Creative holder outside canvas");
      }
    }
    int error=GL11.glGetError();check(error==0,"GL error "+error);
    String file=(pack==0?"default":"plastic")+"-"+profiles[profile][0]+"x"+profiles[profile][1]+"-ui"+profiles[profile][2]+"-"+names[index]+".png";
    if(profile==1 || index==12 && profile==3)
      net.minecraft.util.ScreenShotHelper.saveScreenshot(OUT.toFile(),file,mc.displayWidth,mc.displayHeight,mc.getFramebuffer());
    Map<String,Object> entry=new LinkedHashMap<>();entry.put("pack",pack==0?"Default":"Plastic");entry.put("screen",names[index]);entry.put("resolution",profiles[profile]);entry.put("canvas",new int[]{screen.width,screen.height});entry.put("buttons",buttons.size());entry.put("gl_error",error);results.add(entry);Files.write(OUT.resolve("progress.json"),JSON.toJson(results).getBytes("UTF-8"));
  }

  @SubscribeEvent public void render(TickEvent.RenderTickEvent event){if(event.phase==TickEvent.Phase.END)frames++;}
  @SubscribeEvent(priority=EventPriority.HIGHEST) public void draw(GuiScreenEvent.DrawScreenEvent.Pre event) {
    if(done||stage<11)return;
    try {
      Minecraft mc=Minecraft.getMinecraft();int[] p=profiles[profile];
      if(mc.displayWidth!=p[0]||mc.displayHeight!=p[1]){mc.resize(p[0],p[1]);mc.getFramebuffer().bindFramebuffer(true);mc.entityRenderer.setupOverlayRendering();}
      event.setCanceled(true);event.getGui().drawScreen(mx,my,event.getRenderPartialTicks());
    }catch(Throwable e){fail(e);}
  }
  @SubscribeEvent public void tick(TickEvent.ClientTickEvent event) {
    if(done||event.phase!=TickEvent.Phase.END)return;
    wait++;ticks++;Minecraft mc=Minecraft.getMinecraft();
    try {
      check(ticks<18000,"QA timed out");
      if(stage==0 && wait>150 && mc.currentScreen!=null) {
        dev.legacyconsole.client.loading.ConsoleStartup.finish();
        mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.limitFramerate=60;mc.gameSettings.enableVsync=false;
        if(mc.isFullScreen())mc.toggleFullscreen();
        Display.setDisplayMode(new DisplayMode(1280,720));mc.resize(1280,720);
        check(mc.world==null,"Title checks require the title-screen panorama");
        check(mc.gameSettings.resourcePacks.contains(ConsoleBuiltinPacks.PLASTIC_FILE),"v2 selection did not migrate to v3");
        for(String old:new String[]{"v1","v2"})check(!new java.io.File(mc.mcDataDir,"resourcepacks/LegacyConsole-Plastic-1.11.2-"+old+".zip").exists(),"Original old bundle was not removed: "+old);
        choosePack(mc,false);next(2);
      } else if(stage==2 && wait>8) {
        GuiScreen help=new ConsoleHelpOptions(new ConsoleMainMenu());
        mc.displayGuiScreen(titleIndex==0?help:titleIndex==1?new ConsolePackScreen(help):new ConsoleSettingsScreen(help,titleIndex==2?-1:1));
        next(3);
      } else if(stage==3 && frames-startFrame>=6 && wait>8) {
        check(mc.world==null,"Title test unexpectedly entered a world");
        net.minecraft.client.renderer.texture.TextureManager tm=mc.getTextureManager();
        for(String path:new String[]{"textures/ps4/panorama/day.jpg","textures/ps4/panorama/night.jpg"}) {
          Object texture=tm.getTexture(new ResourceLocation("legacyconsole",path));
          check(texture!=net.minecraft.client.renderer.texture.TextureUtil.MISSING_TEXTURE,"Missing panorama "+path);
        }
        ResourceLocation background=new ResourceLocation("legacyconsole","textures/ps4/menus/skinhdgraphics/menubackground720_0.png");
        if(titleRound%2==1)check(tm.getTexture(background)!=null && tm.getTexture(background)!=net.minecraft.client.renderer.texture.TextureUtil.MISSING_TEXTURE,"Plastic background is cached as missing");
        int error=GL11.glGetError();check(error==0,"Title GL error "+error);
        String label=new String[]{"help","packs","settings","audio"}[titleIndex];
        net.minecraft.util.ScreenShotHelper.saveScreenshot(OUT.toFile(),"title-round"+titleRound+"-"+label+".png",mc.displayWidth,mc.displayHeight,mc.getFramebuffer());
        Map<String,Object> result=new LinkedHashMap<>();result.put("round",titleRound);result.put("menu",label);result.put("gl_error",error);titleResults.add(result);
        if(++titleIndex<4)next(2);
        else if(++titleRound<4) {
          titleIndex=0;
          if(titleRound==3)observedMissingBackground=tm.getTexture(background)==net.minecraft.client.renderer.texture.TextureUtil.MISSING_TEXTURE;
          Display.setDisplayMode(new DisplayMode(1280,720));mc.resize(1280,720);
          ConsolePackScreen picker=new ConsolePackScreen(new ConsoleHelpOptions(new ConsoleMainMenu()));mc.displayGuiScreen(picker);
          List<net.minecraft.client.resources.ResourcePackRepository.Entry> packs=(List<net.minecraft.client.resources.ResourcePackRepository.Entry>)field(picker,"packs");
          int selected=0;
          for(int i=0;i<packs.size();i++) {
            String name=packs.get(i).getResourcePackName();
            check(!name.endsWith("-v1.zip") && !name.endsWith("-v2.zip"),"Superseded bundle still visible");
            if(name.equals(ConsoleBuiltinPacks.PLASTIC_FILE))selected=i+1;
          }
          check(selected>0,"Current Plastic missing from picker");
          call(picker,"activateItem",new Class<?>[]{int.class},titleRound%2==1?selected:0);
          next(2);
        } else {
          check(observedMissingBackground,"Did not exercise missing-texture recovery after Default");
          mc.launchIntegratedServer("native-menu-qa","QA Menus",new WorldSettings(15,GameType.CREATIVE,false,false,WorldType.FLAT));next(1);
        }
      } else if(stage==1 && mc.player!=null && wait>80) {
        check(mc.gameSettings.resourcePacks.contains(ConsoleBuiltinPacks.PLASTIC_FILE),"Plastic must remain selected after title cycles");
        mc.displayGuiScreen(new ConsolePlayScreen(null,0));
        check(mc.currentScreen instanceof ConsolePauseMenu,"Play Game exposed while a world is running");
        choosePack(mc,false);next(10);
      } else if(stage==10 && wait>15){
        ClientConfig.consoleUiSize=profiles[profile][2];mc.gameSettings.guiScale=0;ClientConfig.controller=false;
        Display.setDisplayMode(new DisplayMode(profiles[profile][0],profiles[profile][1]));
        mc.resize(profiles[profile][0],profiles[profile][1]);open(mc,screen(mc,index));next(11);
      } else if(stage==11 && frames-startFrame>=5 && wait>5) {
        capture(mc);
        index++;
        if(index<names.length){open(mc,screen(mc,index));next(11);}
        else if(++profile<profiles.length){index=0;next(10);}
        else if(++pack<2){profile=0;index=0;choosePack(mc,true);next(10);}
        else{
          choosePack(mc,false);
          Map<String,Object> report=new LinkedHashMap<>();report.put("status","passed");report.put("version",LegacyConsole.VERSION);report.put("cases",results);report.put("default_reset",true);report.put("v2_selection_migrated_to_v3",true);report.put("title_cases",titleResults);report.put("observed_missing_background_then_recovered",observedMissingBackground);
          Files.write(OUT.resolve("report.json"),JSON.toJson(report).getBytes("UTF-8"));
          mc.shutdown();done=true;
        }
      }
    } catch(Throwable e){fail(e);}
  }
}
