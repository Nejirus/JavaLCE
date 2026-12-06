package dev.legacyconsole.client.ui;
import com.google.gson.*;import java.nio.file.*;import java.util.*;
import net.minecraft.client.*;import net.minecraft.client.gui.screens.TitleScreen;import net.minecraftforge.fml.common.Mod;import net.minecraftforge.api.distmarker.Dist;import net.minecraftforge.event.TickEvent;import net.minecraftforge.eventbus.api.SubscribeEvent;
import dev.legacyconsole.client.*;import dev.legacyconsole.client.input.*;import dev.legacyconsole.port.GuiButton;
@Mod.EventBusSubscriber(modid="legacyconsole",value=Dist.CLIENT)public final class NetherClientQa {
 static final NetherClientQa INSTANCE=new NetherClientQa();static final Path OUT=Path.of("/workspace/scratch/nether124/captures");
 static final String[] TITLES={"Plastic","LittleBigPlanet","Halloween2015","Candy","Festive"};int stage,ticks,frames,pack;boolean done;ConsoleLoadWorld load;ConsoleWorldSettings options;Boolean choice;java.util.concurrent.CompletableFuture<Void> reload;List<String> captures=new ArrayList<>();
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 void capture(Minecraft mc,String label)throws Exception{try(var img=Screenshot.takeScreenshot(mc.getMainRenderTarget())){String name=TITLES[pack]+"-"+label+".png";img.writeToFile(OUT.resolve(name));captures.add(name);}}
 void choose(Minecraft mc){var repo=mc.getResourcePackRepository();repo.reload();List<String> ids=new ArrayList<>();for(var p:repo.getSelectedPacks())if(p.isRequired())ids.add(p.getId());ids.add("file/"+ConsoleBuiltinPacks.filename(TITLES[pack]));repo.setSelected(ids);mc.options.resourcePacks.clear();mc.options.resourcePacks.addAll(ids.stream().filter(s->s.startsWith("file/")).toList());mc.options.save();reload=mc.reloadResourcePacks();stage=1;ticks=frames=0;}
 void options(Minecraft mc)throws Exception{var summary=mc.getLevelSource().getLevelList().stream().filter(s->s.getLevelId().equals("reset-ui-qa")).findFirst().orElseThrow();load=new ConsoleLoadWorld(new ConsolePlayScreen(new TitleScreen(),0),summary);mc.setScreen(load);check(!load.resetNether(),"Reset checkbox was not off by default");options=new ConsoleWorldSettings(load);mc.setScreen(options);ControllerMenus.focus(options,15);stage=2;ticks=frames=0;}
 @SubscribeEvent public static void render(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.END)INSTANCE.frames++;}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase==TickEvent.Phase.END)INSTANCE.run();}
 void run(){if(done)return;Minecraft mc=Minecraft.getInstance();ticks++;try{
  if(stage==0&&mc.screen!=null&&mc.getOverlay()==null&&!dev.legacyconsole.client.loading.ConsoleStartup.active()&&ticks>30){
   if(mc.getWindow().isFullscreen())mc.getWindow().toggleFullScreen();mc.getWindow().setWindowed(1280,720);mc.options.guiScale=2;mc.resizeDisplay();
   Path world=mc.getLevelSource().getBaseDir().resolve("reset-ui-qa");Files.createDirectories(world);Files.copy(Path.of("/workspace/scratch/nether124/server/nether-qa/level.dat"),world.resolve("level.dat"),StandardCopyOption.REPLACE_EXISTING);choose(mc);
  }else if(stage==1&&reload.isDone()&&mc.getOverlay()==null&&ticks>15){reload.join();options(mc);}
  else if(stage==2&&ticks>10&&frames>5){
   var button=options.buttonList.stream().filter(b->b.id==15).findFirst().orElseThrow();check(button.enabled,"Reset should remain available for locked survival saves");check(button instanceof ConsoleButton&&((ConsoleButton)button).allowCheckbox,"Reset is not a checkbox");capture(mc,"reset-off");options.actionPerformed(button);check(load.resetNether(),"Reset checkbox did not toggle");stage=3;ticks=frames=0;
  }else if(stage==3&&ticks>10&&frames>5){capture(mc,"reset-on");choice=null;mc.setScreen(new ConsoleResetNetherScreen(options,b->choice=b));stage=4;ticks=frames=0;}
  else if(stage==4&&ticks>10&&frames>5){
   var confirm=(ConsoleResetNetherScreen)mc.screen;check(confirm.buttonList.get(0).displayString.equals("Don't Reset Nether"),"Default warning choice changed");capture(mc,"reset-confirm");confirm.actionPerformed(confirm.buttonList.get(0));check(Boolean.FALSE.equals(choice),"Don't Reset choice was lost");choice=null;confirm=new ConsoleResetNetherScreen(options,b->choice=b);mc.setScreen(confirm);confirm.actionPerformed(confirm.buttonList.get(1));check(Boolean.TRUE.equals(choice),"Reset confirmation was lost");choice=null;mc.setScreen(confirm);confirm.back();check(choice==null&&mc.screen==options,"Back must cancel launch");
   if(++pack<TITLES.length)choose(mc);else{done=true;Files.writeString(OUT.resolve("report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(Map.of("status","passed","packs",5,"checkbox_off_by_default",true,"locked_survival_available",true,"both_choices_and_back",true,"captures",captures)));mc.stop();}
  }
 }catch(Throwable t){done=true;t.printStackTrace();try{Files.writeString(OUT.resolve("failure.txt"),t.toString());}catch(Exception ignored){}mc.stop();}}
}
