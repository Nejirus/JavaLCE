package dev.legacyconsole.client.ui;
import java.nio.file.*;import java.util.*;import com.google.gson.*;import net.minecraft.client.*;import net.minecraftforge.fml.common.Mod;import net.minecraftforge.event.*;import net.minecraftforge.eventbus.api.SubscribeEvent;import dev.legacyconsole.client.*;import dev.legacyconsole.client.input.*;import dev.legacyconsole.client.loading.*;
@Mod.EventBusSubscriber(modid="legacyconsole")public final class Creative128Qa{
 static final Creative128Qa Q=new Creative128Qa();static final Path OUT=Path.of("/workspace/scratch/fixes128/ui");static final String[] PACKS={"Default","Plastic","LittleBigPlanet","Halloween2015","Candy","Festive"};int stage,ticks,frames,pack,scale=1,tab;boolean done;java.util.concurrent.CompletableFuture<Void> reload;List<String> captures=new ArrayList<>();
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 void capture(Minecraft mc,String name)throws Exception{try(var im=Screenshot.takeScreenshot(mc.getMainRenderTarget())){if(name.contains("-tab")){try(var crop=new com.mojang.blaze3d.platform.NativeImage(im.getWidth(),180,false)){for(int y=0;y<180;y++)for(int x=0;x<im.getWidth();x++)crop.setPixelRGBA(x,y,im.getPixelRGBA(x,y+150));crop.writeToFile(OUT.resolve(name));}}else im.writeToFile(OUT.resolve(name));}captures.add(name);}
 void open(Minecraft mc){mc.options.guiScale=scale;mc.resizeDisplay();mc.setScreen(new ConsoleCreativeScreen(mc.player));ticks=frames=tab=0;stage=2;}
 void choose(Minecraft mc){mc.setScreen(null);var repo=mc.getResourcePackRepository();repo.reload();var ids=new ArrayList<String>();for(var p:repo.getSelectedPacks())if(p.isRequired())ids.add(p.getId());if(pack>0)ids.add("file/"+ConsoleBuiltinPacks.filename(PACKS[pack]));repo.setSelected(ids);reload=mc.reloadResourcePacks();ticks=frames=0;stage=3;}
 @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.END)Q.frames++;}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase==TickEvent.Phase.END)Q.run();}
 void run(){if(done)return;var mc=Minecraft.getInstance();if(ConsoleStartup.active())return;ticks++;try{
 if(stage==0&&mc.getOverlay()==null&&mc.screen instanceof ConsoleMainMenu&&ticks>20){
  if(mc.getWindow().isFullscreen())mc.getWindow().toggleFullScreen();mc.getWindow().setWindowed(1920,1080);mc.options.guiScale=2;mc.options.renderDistance=2;mc.resizeDisplay();
  var create=new ConsoleCreateWorld(mc.screen);mc.setScreen(create);check(create.option(5).displayString.equals("World Type: Legacy"),"New world not Legacy: "+create.option(5).displayString);create.nativeAction(5);check(create.option(5).displayString.equals("World Type: Infinite"),"Infinite label missing");mc.resizeDisplay();check(create.option(5).displayString.equals("World Type: Infinite"),"Chosen world type reset by resize");capture(mc,"world-type-infinite.png");mc.loadLevel("packs23");stage=1;ticks=0;
 }else if(stage==1&&mc.player!=null&&mc.level!=null&&mc.getOverlay()==null&&ticks>30){choose(mc);}
 else if(stage==3&&reload.isDone()&&mc.getOverlay()==null&&ticks>5){reload.join();open(mc);}
 else if(stage==2&&mc.screen instanceof ConsoleCreativeScreen s&&ticks>3&&frames>2){
  var f=ConsoleCreativeScreen.class.getDeclaredField("art");f.setAccessible(true);var art=(Ps4MenuArt)f.get(s);var g=Ps4CreativeTabs.selected(art.scene,tab);var first=Ps4CreativeTabs.selected(art.scene,0);check(Math.abs(g[1]-first[1])<.001,"Selected tab shifted vertically");check(g[3]==first[3],"Selected icon shifted vertically");if(tab==7)check(g[0]==first[0]+839,"Last tab must follow native Misc X=839");capture(mc,PACKS[pack]+"-scale"+scale+"-tab"+tab+".png");
  if(++tab<8){s.controllerButton(PadState.R1);ticks=frames=0;}else if(scale==1){scale=3;open(mc);}else if(++pack<PACKS.length){scale=1;choose(mc);}else{Files.writeString(OUT.resolve("report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(Map.of("status","passed","packs",6,"gui_scales",List.of(1,3),"selected_tabs_rendered",96,"new_world_default","Legacy","java_default_label","Infinite","explicit_selection_survives_resize",true,"captures",captures)));done=true;mc.stop();}
 }
 }catch(Throwable t){done=true;t.printStackTrace();try{Files.writeString(OUT.resolve("failure.txt"),t.toString());}catch(Exception ignored){}mc.stop();}}
}
