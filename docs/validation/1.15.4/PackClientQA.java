package dev.legacyconsole.client.ui;
import com.google.gson.*;import dev.legacyconsole.*;import dev.legacyconsole.client.*;import dev.legacyconsole.client.loading.*;import dev.legacyconsole.crafting.ConsoleContainer;import java.util.*;import java.nio.file.*;import java.lang.reflect.*;import net.minecraft.client.*;import net.minecraft.client.gui.*;import net.minecraft.client.gui.inventory.*;import net.minecraft.client.multiplayer.ServerData;import net.minecraft.client.resources.*;import net.minecraft.world.*;import net.minecraft.init.*;import net.minecraft.item.ItemStack;import net.minecraft.util.math.BlockPos;import net.minecraft.inventory.InventoryBasic;import net.minecraft.tileentity.TileEntityFurnace;import net.minecraftforge.common.MinecraftForge;import net.minecraftforge.fml.common.*;import net.minecraftforge.fml.common.event.*;import net.minecraftforge.fml.common.eventhandler.*;import net.minecraftforge.fml.common.gameevent.TickEvent;import org.lwjgl.opengl.*;
@Mod(modid="packclientqa",name="Private native pack test",version="1",acceptableRemoteVersions="*")
public class PackClientQA {
 static final Path OUT=Paths.get("/workspace/scratch/packfix154/client-results");static final String[] PACKS={ConsoleBuiltinPacks.LITTLEBIGPLANET_FILE,ConsoleBuiltinPacks.FESTIVE_FILE,ConsoleBuiltinPacks.HALLOWEEN_FILE,null};static final String[] NAMES={"littlebigplanet","festive","halloween2015","default"};int ticks,stage,wait,pack,view,track;java.util.List<String> audio=new java.util.ArrayList<>();net.minecraft.client.audio.ISound stream;boolean done;List<String> captures=new ArrayList<>();List<String> selected=new ArrayList<>();ServerData server;
 @Mod.EventHandler public void init(FMLInitializationEvent e)throws Exception{Files.createDirectories(OUT);MinecraftForge.EVENT_BUS.register(this);}
 static java.util.List<String> saved(Minecraft mc)throws Exception{String json=Files.readAllLines(mc.mcDataDir.toPath().resolve("options.txt")).stream().filter(s->s.startsWith("resourcePacks:")).findFirst().get().substring(14);return java.util.Arrays.asList(new Gson().fromJson(json,String[].class));}
 static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 void choose(Minecraft mc)throws Exception{Display.setDisplayMode(new DisplayMode(1280,720));mc.resize(1280,720);ConsolePacks.Selection s=new ConsolePacks.Selection();check(s.size()==6,"Expected Default plus five bundled packs: "+s.size());int choice=0;if(PACKS[pack]!=null){for(int i=0;i<s.entries.size();i++)if(s.entries.get(i).getResourcePackName().equals(PACKS[pack]))choice=i+1;check(choice>0,"Missing "+PACKS[pack]);}s.preview=choice;if(choice>0){check(!s.name().isEmpty(),"Empty localized name");check(!s.description().isEmpty(),"Empty native description");selected.add(s.name());}s.activate(null);check(mc.gameSettings.resourcePacks.equals(saved(mc)),"Selection not persisted");
 if(PACKS[pack]==ConsoleBuiltinPacks.LITTLEBIGPLANET_FILE)check(ConsolePackPalette.loadingTipText()==0xff333333,"Native LittleBigPlanet tip label");
 if(PACKS[pack]==ConsoleBuiltinPacks.FESTIVE_FILE)check(ConsolePackPalette.confirmationText()==0xffb9c6e8,"Native Festive dialog label");
 if(PACKS[pack]==null)check(ConsolePackPalette.confirmationText()==ConsoleTheme.DARK&&ConsolePackPalette.loadingTipText()==0xffffffff,"Default colors must restore");}
 void openMenu(Minecraft mc)throws Exception {
 Display.setDisplayMode(new DisplayMode(2560,1440));mc.resize(2560,1440);ClientConfig.consoleUiSize=1;
 if(view==2){mc.displayGuiScreen(new LoadingPreview());return;}
 ConsoleCreateWorld create=new ConsoleCreateWorld(null);mc.displayGuiScreen(create);
 ConsoleWorldSettings options=new ConsoleWorldSettings(create);mc.displayGuiScreen(options);
 if(view==1)options.controllerButton(dev.legacyconsole.client.input.PadState.R1);
 dev.legacyconsole.client.input.ControllerMenus.focus(options,view==1?11:4);
 }
 static class LoadingPreview extends GuiScreen {
 @Override public void drawScreen(int x,int y,float p){ConsoleLoadingView.draw(width,height,
 new ConsoleLoading.State(ConsoleLoading.Kind.ENTERING,"Loading game","Preparing chunks",.65f,true),
 "Place torches to light up dark areas and stop monsters from spawning.",0);}}
 void capture(Minecraft mc,String suffix)throws Exception{check(GL11.glGetError()==0,"GL error at "+NAMES[pack]+suffix);String file=NAMES[pack]+suffix+".png";net.minecraft.util.ScreenShotHelper.saveScreenshot(OUT.toFile(),file,mc.displayWidth,mc.displayHeight,mc.getFramebuffer());captures.add(file);}
 void openWorld(Minecraft mc)throws Exception {
 Display.setDisplayMode(new DisplayMode(2560,1440));mc.resize(2560,1440);ClientConfig.consoleUiSize=1;
 if(view==0){ConsolePauseMenu pause=new ConsolePauseMenu();mc.displayGuiScreen(pause);
 net.minecraftforge.fml.relauncher.ReflectionHelper.findMethod(GuiScreen.class,"actionPerformed","func_146284_a",GuiButton.class).invoke(pause,new GuiButton(1,0,0,"Exit Game"));
 check(mc.currentScreen instanceof ConsoleConfirmScreen,"Exit Game must open native confirmation");}
 else mc.displayGuiScreen(new ConsoleInventory(mc.player));
 }
 @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){if(done||e.phase!=TickEvent.Phase.END)return;ticks++;wait++;Minecraft mc=Minecraft.getMinecraft();try{
  check(ticks<7000,"Client QA timeout");
  if(stage==0&&ticks>150&&mc.currentScreen!=null){ConsoleStartup.finish();ClientConfig.controller=false;mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.limitFramerate=60;mc.gameSettings.enableVsync=false;if(mc.isFullScreen())mc.toggleFullscreen();choose(mc);stage=1;wait=0;}
  else if(stage==1&&wait>20){openMenu(mc);stage=2;wait=0;}
  else if(stage==2&&wait>20){if(view==4){server.serverMOTD="Original pack-aware details";server.populationInfo="8/8";server.playerList="One\nTwo\nThree\nFour\nFive\nSix\nSeven\nEight";}stage=3;wait=0;}
  else if(stage==3&&wait>8){capture(mc,"-menu-"+view);if(++view<3){openMenu(mc);stage=2;wait=0;}else if(++pack<PACKS.length){view=0;choose(mc);stage=1;wait=0;}else{stage=4;wait=0;ClientConfig.menuMusic=false;WorldSettings settings=new WorldSettings(152,GameType.CREATIVE,false,false,WorldType.FLAT).setGeneratorOptions("3;minecraft:bedrock,2*minecraft:dirt,minecraft:grass;1;");mc.launchIntegratedServer("pack152","Native pack QA",settings);}}
  else if(stage==4&&mc.world!=null&&mc.player!=null&&wait>40){mc.gameSettings.thirdPersonView=0;mc.gameSettings.hideGUI=false;mc.player.rotationYaw=180;mc.player.rotationPitch=25;net.minecraft.server.integrated.IntegratedServer integrated=mc.getIntegratedServer();integrated.addScheduledTask(()->{WorldServer w=integrated.worldServerForDimension(0);w.setWorldTime(6000);w.getGameRules().setOrCreateGameRule("doDaylightCycle","false");net.minecraft.entity.player.EntityPlayerMP p=integrated.getPlayerList().getPlayers().get(0);p.setPositionAndUpdate(.5,5.1,7.5);p.capabilities.allowFlying=true;p.capabilities.isFlying=true;p.sendPlayerAbilities();net.minecraft.block.Block[] blocks={Blocks.STONE,Blocks.LOG,Blocks.PLANKS,Blocks.GLASS,Blocks.WOOL,Blocks.GOLD_BLOCK,Blocks.DIAMOND_BLOCK,Blocks.PUMPKIN,Blocks.GLOWSTONE,Blocks.CHEST,Blocks.CRAFTING_TABLE,Blocks.FURNACE};for(int i=0;i<blocks.length;i++)w.setBlockState(new BlockPos(i%6-2,4,i/6),blocks[i].getDefaultState());w.setBlockState(new BlockPos(0,4,2),Blocks.CRAFTING_TABLE.getDefaultState());});for(int i=0;i<9;i++)mc.player.inventory.setInventorySlotContents(i,new ItemStack(new net.minecraft.block.Block[]{Blocks.STONE,Blocks.LOG,Blocks.PLANKS,Blocks.GLASS,Blocks.WOOL,Blocks.GOLD_BLOCK,Blocks.DIAMOND_BLOCK,Blocks.PUMPKIN,Blocks.GLOWSTONE}[i]));pack=0;view=0;choose(mc);stage=5;wait=0;}
  else if(stage==5&&wait>25){openWorld(mc);stage=6;wait=0;}
  else if(stage==6&&wait>20){capture(mc,"-world-"+view);if(++view<2){openWorld(mc);wait=0;}else if(++pack<PACKS.length){view=0;choose(mc);stage=5;wait=0;}else{done=true;JsonObject report=new JsonObject();report.addProperty("status","passed");report.addProperty("version",LegacyConsole.VERSION);report.add("captures",new Gson().toJsonTree(captures));report.add("native_catalog_names",new Gson().toJsonTree(selected));report.addProperty("pack_count",3);report.addProperty("optifine_tested",false);Files.write(OUT.resolve("report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report).getBytes("UTF-8"));System.out.println("PACK_CLIENT_QA_PASSED");mc.shutdown();}}
 }catch(Throwable failure){done=true;failure.printStackTrace();try{Files.write(OUT.resolve("failure.txt"),failure.toString().getBytes("UTF-8"));}catch(Exception ignored){}mc.shutdown();}}
}
