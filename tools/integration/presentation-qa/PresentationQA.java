package dev.legacyqa;

import com.google.gson.*;
import com.mojang.authlib.GameProfile;
import dev.legacyconsole.*;
import dev.legacyconsole.client.*;
import dev.legacyconsole.client.loading.*;
import dev.legacyconsole.client.ui.*;
import dev.legacyconsole.world.LceSleepAnnouncements;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import net.minecraft.block.BlockBed;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.*;
import net.minecraft.init.*;
import net.minecraft.network.*;
import net.minecraft.network.play.server.*;
import net.minecraft.server.management.PlayerInteractionManager;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.*;
import net.minecraft.world.*;
import net.minecraftforge.client.event.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

@Mod(modid="legacyqa",name="Private loading and messages QA",version="1",clientSideOnly=true)
public final class PresentationQA {
 private static PresentationQA instance;
 private static String version(){try{return (String)LegacyConsole.class.getField("VERSION").get(null);}catch(Exception e){throw new RuntimeException(e);}}
 private final Path out=Paths.get("/workspace/qa1112/presentation1131-"+version());
 private final Map<String,Object> checks=new LinkedHashMap<>();
 private final List<Map<String,Object>> gammaCases=new ArrayList<>(),chatCases=new ArrayList<>();
 private final List<String> hostMessages=new ArrayList<>(),captures=new ArrayList<>();
 private final List<String> guestMessages=new CopyOnWriteArrayList<>(),spectatorMessages=new CopyOnWriteArrayList<>();
 private final Map<Integer,byte[]> samples=new HashMap<>();
 private final int[] gammas={0,50,100};
 private final int[][] profiles={{1280,720},{1920,1080},{2560,1440},{3840,2160},{1440,1080},{3024,1964}};
 private int stage,ticks,wait,frames,gammaIndex,profile,chatOption,mount,enteringFrames;
 private boolean done,look,captured,chatMatrix; private String pending;
 private byte[] lastSample;private Object delegated;
 private Future<?> task; private volatile Throwable serverError;
 private EntityPlayerMP guest,spectator;private AbstractHorse[] horses;private int horseId;
 private int hostNoticeCount,guestNoticeCount,spectatorNoticeCount;
 @Mod.EventHandler public void init(FMLInitializationEvent e){instance=this;MinecraftForge.EVENT_BUS.register(this);}
 private static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
 private void next(int n){stage=n;wait=0;System.out.println("PRESENT1131 STAGE "+n+" gamma="+gammaIndex+" profile="+profile+" option="+chatOption);}
 public static void panorama(int width,int height){try{Method m=Ps4Panorama.class.getDeclaredMethod("render",int.class,int.class,double.class,boolean.class);m.setAccessible(true);m.invoke(null,width,height,7.0,false);}catch(Exception e){throw new RuntimeException(e);}}
 private static Object staticField(Class<?> c,String name)throws Exception{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(null);}
 private static void staticSet(Class<?> c,String name,Object value)throws Exception{Field f=c.getDeclaredField(name);f.setAccessible(true);f.set(null,value);}
 private void shader(boolean enabled)throws Exception{look=enabled;Class<?> s=Class.forName("net.optifine.shaders.Shaders");s.getMethod("setShaderPack",String.class).invoke(null,enabled?"LCE-Look-1.11.2-1.1.3.zip":"OFF");s.getMethod("uninit").invoke(null);}
 private void gamma(int percent)throws Exception{Class<?> s=Class.forName("net.optifine.shaders.Shaders");Object option=s.getMethod("getShaderOption",String.class).invoke(null,"LCE_GAMMA");check(option!=null,"Missing LCE gamma option");option.getClass().getMethod("setValue",String.class).invoke(option,String.valueOf(percent));check(ConsoleDisplayGamma.percent()==percent,"Gamma option not active");}
 private void request(String label){pending=label;captured=false;}
 private byte[] sample(){ByteBuffer data=BufferUtils.createByteBuffer(64*64*3);GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,1);GL11.glReadBuffer(GL11.GL_BACK);GL11.glReadPixels(16,Display.getHeight()-96,64,64,GL11.GL_RGB,GL11.GL_UNSIGNED_BYTE,data);byte[] pixels=new byte[data.remaining()];data.get(pixels);return pixels;}
 private void captureBack(Minecraft mc,String label)throws Exception{
  int w=Display.getWidth(),h=Display.getHeight();ByteBuffer b=BufferUtils.createByteBuffer(w*h*3);GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,1);GL11.glReadPixels(0,0,w,h,GL11.GL_RGB,GL11.GL_UNSIGNED_BYTE,b);BufferedImage image=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){int p=((h-1-y)*w+x)*3;image.setRGB(x,y,((b.get(p)&255)<<16)|((b.get(p+1)&255)<<8)|(b.get(p+2)&255));}
  ImageIO.write(image,"png",out.resolve(label+".png").toFile());captures.add(label);
 }
 public static void beforeSwap(){PresentationQA q=instance;if(q==null||q.done)return;try{
  if(q.stage==4){byte[] pixels=q.sample();check(Arrays.equals(q.samples.get(50),pixels),"Gamma changed during actual entering-level presentation");q.enteringFrames++;}
  if(q.pending!=null){q.lastSample=q.sample();q.captureBack(Minecraft.getMinecraft(),q.pending);q.pending=null;q.captured=true;}
  if(q.chatMatrix)q.inspectChat(Minecraft.getMinecraft());
  check(GL11.glGetError()==0,"OpenGL error before native swap");
 }catch(Throwable e){q.fail(e);}}
 private void compare(String kind,int percent){byte[] expected=samples.get(percent);int mismatch=0;for(int i=0;i<expected.length;i++)if(expected[i]!=lastSample[i])mismatch++;check(mismatch==0,"Gamma mismatch in "+kind+" at "+percent+": "+mismatch+" channel bytes");Map<String,Object> r=new LinkedHashMap<>();r.put("path",kind);r.put("gamma",percent);r.put("mismatched_bytes",mismatch);gammaCases.add(r);}
 private void nativeFrame(String label){Minecraft mc=Minecraft.getMinecraft();mc.loadingScreen=new LoadingScreenRenderer(mc);request(label);mc.loadingScreen.displayLoadingString("Please wait");check(captured,"Native loader did not present");}
 private EntityPlayerMP owner(Minecraft mc){return mc.getIntegratedServer().getPlayerList().getPlayerByUUID(mc.player.getUniqueID());}
 private void setup(Minecraft mc){try{
  WorldServer w=owner(mc).getServerWorld();EntityPlayerMP p=owner(mc);check(mc.getIntegratedServer().shareToLAN(GameType.SURVIVAL,false)!=null,"QA world did not publish to LAN");w.setWorldTime(13000);w.getGameRules().setOrCreateGameRule("doDaylightCycle","false");w.getGameRules().setOrCreateGameRule("doMobSpawning","false");p.setGameType(GameType.SURVIVAL);p.setEntityInvulnerable(true);p.setPositionAndUpdate(.5,65,.5);
  for(int x=-4;x<10;x++)for(int z=-4;z<4;z++){w.setBlockState(new BlockPos(x,64,z),Blocks.STONE.getDefaultState());for(int y=65;y<69;y++)w.setBlockToAir(new BlockPos(x,y,z));}
  for(int x:new int[]{0,4}){w.setBlockState(new BlockPos(x,65,0),Blocks.BED.getDefaultState().withProperty(BlockBed.FACING,EnumFacing.NORTH).withProperty(BlockBed.PART,BlockBed.EnumPartType.FOOT));w.setBlockState(new BlockPos(x,65,-1),Blocks.BED.getDefaultState().withProperty(BlockBed.FACING,EnumFacing.NORTH).withProperty(BlockBed.PART,BlockBed.EnumPartType.HEAD));}
  guest=remote(mc,"QA_Guest",new UUID(0,41),guestMessages,false);spectator=remote(mc,"QA_Observer",new UUID(0,42),spectatorMessages,true);
  horses=new AbstractHorse[]{new EntityHorse(w),new EntityDonkey(w),new EntityMule(w)};for(int i=0;i<3;i++){AbstractHorse h=horses[i];h.setPosition(2+i*2,65,2);h.setNoAI(true);h.setHorseTamed(true);w.spawnEntity(h);}
 }catch(Throwable e){serverError=e;throw new RuntimeException(e);}}
 private EntityPlayerMP remote(Minecraft mc,String name,UUID id,List<String> messages,boolean observer){WorldServer w=owner(mc).getServerWorld();EntityPlayerMP p=new EntityPlayerMP(mc.getIntegratedServer(),w,new GameProfile(id,name),new PlayerInteractionManager(w));p.connection=new NetHandlerPlayServer(mc.getIntegratedServer(),new NetworkManager(EnumPacketDirection.SERVERBOUND),p){@Override public void sendPacket(Packet<?> packet){if(packet instanceof SPacketChat)messages.add(((SPacketChat)packet).getChatComponent().getUnformattedText());}@Override public void disconnect(String reason){}};p.setGameType(observer?GameType.SPECTATOR:GameType.SURVIVAL);p.setPosition(4.5,65,.5);w.playerEntities.add(p);return p;}
 @SubscribeEvent public void chat(ClientChatReceivedEvent e){String text=e.getMessage().getUnformattedText();if(text.contains("sleeping in a bed. To skip to dawn"))hostMessages.add(text);}
 @SubscribeEvent(priority=EventPriority.HIGHEST)public void background(RenderGameOverlayEvent.Pre e){if(chatMatrix&&e.getType()==RenderGameOverlayEvent.ElementType.CHAT)Gui.drawRect(0,0,e.getResolution().getScaledWidth(),e.getResolution().getScaledHeight(),0xff123456);}
 private void inspectChat(Minecraft mc)throws Exception{
  if(wait<4)return;int previousFramebuffer=GL11.glGetInteger(0x8ca6),previousRead=GL11.glGetInteger(GL11.GL_READ_BUFFER);mc.getFramebuffer().bindFramebuffer(false);GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);try{ConsoleChat chat=(ConsoleChat)mc.ingameGUI.getChatGUI();ScaledResolution r=new ScaledResolution(mc);int y=Math.max(0,mc.displayHeight-1-Math.round((chat.baseline()-5)*r.getScaleFactor()));
  for(int x:new int[]{0,mc.displayWidth-1}){ByteBuffer b=BufferUtils.createByteBuffer(3);GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,1);GL11.glReadPixels(x,y,1,1,GL11.GL_RGB,GL11.GL_UNSIGNED_BYTE,b);for(int c=0;c<3;c++){int bg=new int[]{0x12,0x34,0x56}[c];int expected=Math.round((51*127+bg*128)/255f);check(Math.abs((b.get(c)&255)-expected)<=1,"Chat strip missed viewport edge: "+x+" component "+c+" actual "+(b.get(c)&255)+" expected "+expected);}}
  Map<String,Object> row=new LinkedHashMap<>();row.put("framebuffer",new int[]{mc.displayWidth,mc.displayHeight});row.put("chat_scale",mc.gameSettings.chatScale);row.put("chat_width",mc.gameSettings.chatWidth);chatCases.add(row);
  if(profile==2&&chatOption==0)ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",out.resolve("multiplayer-sleep-1440p.png").toFile());
  chatMatrix=false;captured=true;
  }finally{net.minecraft.client.renderer.OpenGlHelper.glBindFramebuffer(net.minecraft.client.renderer.OpenGlHelper.GL_FRAMEBUFFER,previousFramebuffer);GL11.glReadBuffer(previousRead);}
 }
 private void chatView(Minecraft mc){mc.resize(profiles[profile][0],profiles[profile][1]);mc.gameSettings.chatScale=(chatOption&1)==0?1:.5f;mc.gameSettings.chatWidth=(chatOption&2)==0?1:.5f;mc.gameSettings.chatOpacity=1;mc.ingameGUI.getChatGUI().refreshChat();mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion(new TextComponentString(hostMessages.get(hostMessages.size()-1)),1131);chatMatrix=true;captured=false;wait=0;}
 @SubscribeEvent public void render(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.END)frames++;if(!done&&chatMatrix&&e.phase==TickEvent.Phase.START){Minecraft mc=Minecraft.getMinecraft();int[] p=profiles[profile];if(mc.displayWidth!=p[0])mc.resize(p[0],p[1]);}}
 @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){if(done||e.phase!=TickEvent.Phase.END)return;ticks++;wait++;Minecraft mc=Minecraft.getMinecraft();try{
  Files.createDirectories(out);check(ticks<14000,"Timed out stage "+stage);if(serverError!=null)throw new RuntimeException(serverError);
  switch(stage){
   case 0:if(ticks>100&&mc.currentScreen instanceof GuiMainMenu){ConsoleStartup.finish();ClientConfig.controller=false;ClientConfig.consoleHud=true;mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.renderDistanceChunks=2;mc.gameSettings.guiScale=0;mc.resize(Display.getWidth(),Display.getHeight());shader(true);next(1);}break;
   case 1:if(wait>25){gamma(gammas[gammaIndex]);request("menu-gamma-"+gammas[gammaIndex]);next(2);}break;
   case 2:if(captured&&wait>2){samples.put(gammas[gammaIndex],lastSample);nativeFrame("native-gamma-"+gammas[gammaIndex]);compare("native-without-world",gammas[gammaIndex]);if(++gammaIndex<3)next(1);else{check(!Arrays.equals(samples.get(0),samples.get(100)),"Gamma fixture did not exercise the display curve");gamma(50);next(3);}}break;
   case 3:if(wait>10){next(4);mc.launchIntegratedServer("qa1131-presentation","QA presentation 1.13.1",new WorldSettings(83226,GameType.CREATIVE,true,false,WorldType.FLAT));if(!done)next(5);}break;
   case 5:if(mc.player!=null&&wait>60){check(enteringFrames>0,"No actual entering-level samples");checks.put("actual_entering_frames_matched",enteringFrames);delegated=staticField(ConsoleDisplayGamma.class,"delegatedPack");staticSet(ConsoleDisplayGamma.class,"delegatedPack",null);gammaIndex=0;gamma(gammas[gammaIndex]);mc.displayGuiScreen(new GuiScreenWorking());request("gui-loading-gamma-"+gammas[gammaIndex]);next(6);}break;
   case 6:if(captured&&wait>5){compare("gui-with-world-before-shader-delegation",gammas[gammaIndex]);nativeFrame("native-world-gamma-"+gammas[gammaIndex]);compare("native-with-world-before-shader-delegation",gammas[gammaIndex]);if(++gammaIndex<3){gamma(gammas[gammaIndex]);request("gui-loading-gamma-"+gammas[gammaIndex]);wait=0;}else{staticSet(ConsoleDisplayGamma.class,"delegatedPack",delegated);mc.displayGuiScreen(null);gamma(50);shader(false);task=mc.getIntegratedServer().addScheduledTask(()->setup(mc));next(7);}}break;
   case 7:if(task.isDone()&&wait>40){task.get();mc.ingameGUI.setOverlayMessage("",false);task=mc.getIntegratedServer().addScheduledTask(()->{EntityPlayerMP p=owner(mc);p.dismountRidingEntity();p.startRiding(horses[mount],true);horseId=horses[mount].getEntityId();});next(8);}break;
   case 8:if(wait>120)throw new AssertionError("Native mount did not synchronize");if(task.isDone()&&mc.player.getRidingEntity()!=null&&mc.player.getRidingEntity().getEntityId()==horseId&&wait>12){task.get();String text=ReflectionHelper.getPrivateValue(GuiIngame.class,mc.ingameGUI,"overlayMessage","field_73838_g");check(text.isEmpty(),"Native keyboard mount hint leaked: "+text);mc.ingameGUI.setOverlayMessage("QA unrelated overlay",false);next(9);}break;
   case 9:if(wait>8){String text=ReflectionHelper.getPrivateValue(GuiIngame.class,mc.ingameGUI,"overlayMessage","field_73838_g");check(text.equals("QA unrelated overlay"),"Unrelated overlay was cleared");if(++mount<3){next(7);}else{checks.put("horse_donkey_mule_mount_hints_hidden",true);checks.put("unrelated_overlay_preserved",true);mc.ingameGUI.setOverlayMessage("",false);task=mc.getIntegratedServer().addScheduledTask(()->{EntityPlayerMP p=owner(mc);p.dismountRidingEntity();p.setPositionAndUpdate(.5,65,.5);check(p.trySleep(new BlockPos(0,65,-1))==EntityPlayer.SleepResult.OK,"Native host bed rejected sleep");});next(10);}}break;
   case 10:if(task.isDone()&&wait>20){task.get();check(mc.player.isPlayerSleeping(),"Native host sleep not synchronized");check(hostMessages.contains(LceSleepAnnouncements.message(true,"LegacyQA")),"Host self announcement missing");check(guestMessages.contains(LceSleepAnnouncements.message(false,"LegacyQA")),"Other-player announcement missing");check(spectatorMessages.contains(LceSleepAnnouncements.message(false,"LegacyQA")),"Spectator did not receive named announcement");hostNoticeCount=hostMessages.size();guestNoticeCount=guestMessages.size();spectatorNoticeCount=spectatorMessages.size();task=mc.getIntegratedServer().addScheduledTask(()->{owner(mc).getServerWorld().updateAllPlayersSleepingFlag();owner(mc).getServerWorld().updateAllPlayersSleepingFlag();});next(11);}break;
   case 11:if(task.isDone()&&wait>15){task.get();check(hostMessages.size()==hostNoticeCount&&guestMessages.size()==guestNoticeCount&&spectatorMessages.size()==spectatorNoticeCount,"Repeated sleeping update duplicated announcements");checks.put("native_self_other_and_spectator_announcements",true);checks.put("unchanged_sleepers_do_not_repeat",true);task=mc.getIntegratedServer().addScheduledTask(()->{owner(mc).wakeUpPlayer(false,true,false);guest.setPosition(4.5,65,.5);check(guest.trySleep(new BlockPos(4,65,-1))==EntityPlayer.SleepResult.OK,"Native guest bed rejected sleep");});next(12);}break;
   case 12:if(task.isDone()&&wait>20){task.get();check(hostMessages.contains(LceSleepAnnouncements.message(false,"QA_Guest")),"Host missing named guest announcement");check(guestMessages.contains(LceSleepAnnouncements.message(true,"QA_Guest")),"Guest missing self announcement");task=mc.getIntegratedServer().addScheduledTask(()->{WorldServer w=owner(mc).getServerWorld();int a=guestMessages.size(),b=spectatorMessages.size();check(owner(mc).trySleep(new BlockPos(0,65,-1))==EntityPlayer.SleepResult.OK,"Second host sleep rejected");check(guestMessages.size()==a&&spectatorMessages.size()==b,"All-asleep transition created an announcement");check((Boolean)ReflectionHelper.getPrivateValue(WorldServer.class,w,"allPlayersSleeping","field_73068_P"),"Native all-asleep flag changed");guest.wakeUpPlayer(false,true,false);});next(13);}break;
   case 13:if(task.isDone()&&wait>20){task.get();checks.put("guest_self_and_host_named_messages",true);checks.put("all_asleep_silent_and_native_flag_retained",true);check(mc.player.isPlayerSleeping(),"Host is not in native bed screen");check(mc.currentScreen instanceof ConsoleSleepScreen,"Native sleep screen not replaced");profile=chatOption=0;chatView(mc);next(14);}break;
   case 14:if(captured&&wait>5){if(++chatOption<4){chatView(mc);}else if(++profile<profiles.length){chatOption=0;chatView(mc);}else{mc.resize(Display.getWidth(),Display.getHeight());mc.gameSettings.chatScale=1;mc.gameSettings.chatWidth=1;mc.ingameGUI.getChatGUI().refreshChat();next(15);}}break;
   case 15:if(wait>5){mc.ingameGUI.getChatGUI().deleteChatLine(1131);task=mc.getIntegratedServer().addScheduledTask(()->{EntityPlayerMP p=owner(mc);p.wakeUpPlayer(false,true,false);check(p.trySleep(new BlockPos(0,65,-1))==EntityPlayer.SleepResult.OK,"Final native bed entry rejected");});next(16);}break;
   case 16:if(task.isDone()&&wait>20){task.get();check(hostMessages.get(hostMessages.size()-1).equals(LceSleepAnnouncements.message(true,"LegacyQA")),"Final live sleep announcement not received");ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",out.resolve("sleep-world-messages.png").toFile());finish(mc);}break;
  }
 }catch(Throwable error){fail(error);}}
 private void finish(Minecraft mc)throws Exception{Map<String,Object> report=new LinkedHashMap<>();report.put("status","passed");report.put("mod_version",version());report.put("forge",net.minecraftforge.common.ForgeVersion.getVersion());report.put("optifine","1.11.2 HD U G5");report.put("checks",checks);report.put("gamma_cases",gammaCases);report.put("chat_cases",chatCases);report.put("host_messages",hostMessages);report.put("guest_messages",guestMessages);report.put("spectator_messages",spectatorMessages);report.put("captures",captures);report.put("limits","Software GL; one native client and two server-side player identities with captured native chat packets, not independent remote clients. Private panorama clock is fixed for pixel comparison; production rendering and gamma run unchanged. Chat-edge checks repeat a captured native message to hold normal opacity and use a flat underlay before the real chat render; no physical display/controller testing.");Files.write(out.resolve("report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report).getBytes("UTF-8"));done=true;System.out.println("PRESENT1131 PASS");}
 private void fail(Throwable error){if(done)return;done=true;error.printStackTrace();try{Files.createDirectories(out);Files.write(out.resolve("failure.txt"),("stage="+stage+" "+error).getBytes("UTF-8"));}catch(Exception ignored){}}
}
