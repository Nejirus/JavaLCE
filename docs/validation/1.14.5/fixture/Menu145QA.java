package dev.legacyqa;

import com.google.gson.*;
import dev.legacyconsole.*;
import dev.legacyconsole.client.*;
import dev.legacyconsole.client.loading.ConsoleStartup;
import dev.legacyconsole.client.ui.*;
import java.lang.reflect.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.*;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.world.*;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;
import paulscode.sound.*;

@Mod(modid="menu145qa",name="Private startup audio and offhand checks",version="1",clientSideOnly=true,dependencies="required-after:legacyconsole")
public class Menu145QA {
  static final Path OUT=Paths.get("/workspace/scratch/menus145/qa-results");
  static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
  final boolean restart="restart".equals(System.getenv("MENU145_PHASE"));
  final int[][] profiles={{1280,720},{1920,1080},{2560,1440},{3840,2160},{1440,1080},{3024,1964}};
  final List<Map<String,Object>> audio=new ArrayList<>(),cases=new ArrayList<>();
  ISound bootMusic;SoundSystem bootSystem;Source bootSource;String bootChannel;float bootMs;
  int stage,wait,ticks,index,round,musicEvents,frames,startFrame;boolean done;
  @Mod.EventHandler public void init(FMLInitializationEvent event)throws Exception{
    Files.createDirectories(OUT);MinecraftForge.EVENT_BUS.register(this);
    ((net.minecraft.client.resources.IReloadableResourceManager)Minecraft.getMinecraft().getResourceManager()).registerReloadListener(resources->{try{snapshot("resource-reload");}catch(Exception e){throw new RuntimeException(e);}});
  }
  static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
  static Object field(Object object,String name)throws Exception{
    for(Class<?> cls=object instanceof Class?(Class<?>)object:object.getClass();cls!=null;cls=cls.getSuperclass())try{Field f=cls.getDeclaredField(name);f.setAccessible(true);return f.get(object instanceof Class?null:object);}catch(NoSuchFieldException ignored){}
    throw new NoSuchFieldException(name);
  }
  Map<String,Object> snapshot(String label)throws Exception{
    Minecraft mc=Minecraft.getMinecraft();SoundManager manager=ReflectionHelper.getPrivateValue(SoundHandler.class,mc.getSoundHandler(),"sndManager","field_147694_f");
    SoundSystem system=ReflectionHelper.getPrivateValue(SoundManager.class,manager,"sndSystem","field_148620_e");
    Map<String,ISound> playing=ReflectionHelper.getPrivateValue(SoundManager.class,manager,"playingSounds","field_148629_h");
    Object owner=field(ConsoleAudio.class,"current");ISound music=owner==null?null:(ISound)field(owner,"music");
    Map<String,Object> row=new LinkedHashMap<>();row.put("label",label);row.put("intro_active",ConsoleStartup.active());row.put("saved_packs",new ArrayList<>(mc.gameSettings.resourcePacks));row.put("owned_music",music==null?null:music.getSoundLocation().toString());
    for(Map.Entry<String,ISound> entry:playing.entrySet())if(entry.getValue()==music&&music!=null&&system!=null){
      Library library=(Library)field(system,"soundLibrary");Source source=library.getSources().get(entry.getKey());
      float ms=system.millisecondsPlayed(entry.getKey());boolean audible=system.playing(entry.getKey());
      if(bootMusic==null&&source!=null&&audible){bootMusic=music;bootSystem=system;bootSource=source;bootChannel=entry.getKey();bootMs=ms;}
      row.put("engine_identity",System.identityHashCode(system));row.put("source_identity",System.identityHashCode(source));row.put("channel",entry.getKey());row.put("position_ms",ms);row.put("playing",audible);
      row.put("same_music",music==bootMusic);row.put("same_engine",system==bootSystem);row.put("same_source",source==bootSource);row.put("same_channel",entry.getKey().equals(bootChannel));
      if(bootMusic!=null&&stage==0){check(music==bootMusic,"Music changed during startup");check(system==bootSystem,"Sound engine restarted during startup");check(source==bootSource,"Streaming source was replaced");check(entry.getKey().equals(bootChannel),"Music channel changed");}
    }
    audio.add(row);Files.write(OUT.resolve((restart?"restart-":"")+"audio-progress.json"),JSON.toJson(audio).getBytes("UTF-8"));return row;
  }
  @SubscribeEvent(priority=EventPriority.LOWEST)public void sound(PlaySoundEvent event){if(event.getSound()!=null&&event.getSound().getCategory()==SoundCategory.MUSIC)musicEvents++;}
  void select(Minecraft mc,boolean plastic)throws Exception{
    try{Display.setDisplayMode(new DisplayMode(1280,720));}catch(Exception e){throw new RuntimeException(e);}mc.resize(1280,720);
    ConsolePackScreen screen=new ConsolePackScreen(null);mc.displayGuiScreen(screen);
    List<net.minecraft.client.resources.ResourcePackRepository.Entry> packs=(List<net.minecraft.client.resources.ResourcePackRepository.Entry>)field(screen,"packs");int pick=0;
    for(int i=0;i<packs.size();i++)if(packs.get(i).getResourcePackName().equals(ConsoleBuiltinPacks.PLASTIC_FILE))pick=i+1;
    check(pick>0,"Missing bundled Plastic");Method m=ConsolePackScreen.class.getDeclaredMethod("activateItem",int.class);m.setAccessible(true);m.invoke(screen,plastic?pick:0);mc.displayGuiScreen(null);
  }
  void open(Minecraft mc){
    int profile=index/12,size=(index%12)/4,hand=(index%4)/2,held=index%2;int[] p=profiles[profile];
    DisplayMode mode=new DisplayMode(p[0],p[1]);try{Display.setDisplayMode(mode);}catch(Exception e){throw new RuntimeException(e);}mc.resize(p[0],p[1]);
    ClientConfig.hudSize=size;mc.player.setPrimaryHand(hand==0?EnumHandSide.RIGHT:EnumHandSide.LEFT);
    mc.player.inventory.offHandInventory.set(0,held==0?ItemStack.EMPTY:new ItemStack(Items.SHIELD));mc.displayGuiScreen(null);wait=0;startFrame=frames;stage=3;
  }
  int[] pixel(int x,int y){ByteBuffer b=BufferUtils.createByteBuffer(4);GL11.glReadPixels(x,y,1,1,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,b);return new int[]{b.get(0)&255,b.get(1)&255,b.get(2)&255};}
  void capture(Minecraft mc)throws Exception{
    ScaledResolution resolution=new ScaledResolution(mc);mc.getFramebuffer().bindFramebuffer(true);mc.entityRenderer.setupOverlayRendering();Gui.drawRect(0,0,resolution.getScaledWidth(),resolution.getScaledHeight(),0xff303030);
    LceHudRenderer.render(resolution,0);LceHudLayout p=LceHudRenderer.layout(resolution);int size=(index%12)/4,hand=(index%4)/2,held=index%2,profile=index/12;
    float sourceX=p.x+(hand==0?-43.5f:283.5f)*p.factor;float sourceY=p.hotbarY;float nativePixel=1.5f*p.factor;
    float x=sourceX+11.5f*nativePixel,y=sourceY+1.5f*nativePixel;
    int[] actual=pixel((int)(x*resolution.getScaleFactor()),mc.displayHeight-1-(int)(y*resolution.getScaleFactor()));
    try(java.io.InputStream stream=mc.getResourceManager().getResource(new ResourceLocation("legacyconsole","textures/lce/hud/hotbar_offhand_slot.png")).getInputStream()){
      BufferedImage sprite=ImageIO.read(stream);check(sprite.getWidth()==22&&sprite.getHeight()==22,"Wrong offhand bitmap size");
      int color=sprite.getRGB(11,1);int[] expected=held==0?new int[]{48,48,48}:new int[]{color>>16&255,color>>8&255,color&255};
      for(int i=0;i<3;i++)check(Math.abs(actual[i]-expected[i])<=2,"Offhand frame pixel differs: "+Arrays.toString(actual)+" expected "+Arrays.toString(expected));
    }
    int error=GL11.glGetError();check(error==0,"GL error "+error);check(sourceX>=0&&sourceX+33*p.factor<=resolution.getScaledWidth(),"Offhand outside screen");
    Map<String,Object> row=new LinkedHashMap<>();row.put("pack",round==0?"Default":"Plastic");row.put("resolution",profiles[profile]);row.put("hud_size",size);row.put("primary_hand",hand==0?"Right":"Left");row.put("offhand",held==0?"Empty":"Shield");row.put("frame_pixel",actual);row.put("gl_error",error);cases.add(row);
    if(profile==0&&held==1)net.minecraft.util.ScreenShotHelper.saveScreenshot(OUT.toFile(),"pack"+round+"-size"+size+"-hand"+hand+".png",mc.displayWidth,mc.displayHeight,mc.getFramebuffer());
    Files.write(OUT.resolve("hud-progress.json"),JSON.toJson(cases).getBytes("UTF-8"));
  }
  void exit(Minecraft mc)throws Exception{done=true;if(mc.world!=null)mc.loadWorld(null);ConsoleMainMenu menu=new ConsoleMainMenu();mc.displayGuiScreen(menu);ReflectionHelper.findMethod(GuiScreen.class,"actionPerformed","func_146284_a",GuiButton.class).invoke(menu,new GuiButton(2,0,0,"Exit Game"));}
  @SubscribeEvent public void render(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.END)frames++;}
  @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){
    if(done||e.phase!=TickEvent.Phase.END)return;ticks++;wait++;Minecraft mc=Minecraft.getMinecraft();
    try{
      check(ticks<12000,"Timeout");
      if(stage==0&&wait>80){
        Map<String,Object> finalAudio=snapshot("first-menu");check(bootMusic!=null,"No playing startup music captured");check(Boolean.TRUE.equals(finalAudio.get("playing")),"Music stopped at title");
        check(((Number)finalAudio.get("position_ms")).floatValue()>bootMs+500,"Startup stream cursor did not advance");check(musicEvents<=1,"Multiple music play requests at startup");
        check(mc.gameSettings.resourcePacks.equals(Collections.singletonList(ConsoleBuiltinPacks.PLASTIC_FILE)),"Plastic lost after startup");
        Map<String,Object> report=new LinkedHashMap<>();report.put("status","passed");report.put("version",LegacyConsole.VERSION);report.put("music_events_observed",musicEvents);report.put("observations",audio);report.put("plastic_v5_removed",!Files.exists(mc.mcDataDir.toPath().resolve("resourcepacks/LegacyConsole-Plastic-1.11.2-v5.zip")));
        Files.write(OUT.resolve(restart?"restart-audio.json":"startup-audio.json"),JSON.toJson(report).getBytes("UTF-8"));
        if(restart){exit(mc);return;}
        if(mc.isFullScreen())mc.toggleFullscreen();ClientConfig.controller=false;ClientConfig.coordinates=false;ClientConfig.animatedCharacter=false;ClientConfig.hudLift=0;mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.enableVsync=false;mc.gameSettings.limitFramerate=60;
        mc.launchIntegratedServer("offhand-qa","Offhand QA",new WorldSettings(15,GameType.CREATIVE,true,false,WorldType.FLAT));stage=1;wait=0;
      }else if(stage==1&&mc.player!=null&&wait>50){select(mc,false);mc.player.setHealth(20);mc.player.setAbsorptionAmount(0);stage=2;wait=0;}
      else if(stage==2&&wait>8)open(mc);
      else if(stage==3&&wait>4&&frames-startFrame>=3){capture(mc);if(++index<profiles.length*12)open(mc);else if(++round<2){index=0;select(mc,true);stage=2;wait=0;}else{Files.write(OUT.resolve("native-hud.json"),JSON.toJson(cases).getBytes("UTF-8"));exit(mc);}}
    }catch(Throwable error){done=true;error.printStackTrace();try{Files.write(OUT.resolve("failure.txt"),("stage="+stage+" index="+index+" round="+round+" "+error).getBytes("UTF-8"));}catch(Exception ignored){}mc.shutdown();}
  }
}
