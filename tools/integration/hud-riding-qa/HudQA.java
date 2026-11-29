package dev.legacyqa;
import com.google.gson.*;
import dev.legacyconsole.*;
import dev.legacyconsole.client.*;
import dev.legacyconsole.client.input.*;
import dev.legacyconsole.client.loading.*;
import dev.legacyconsole.client.ui.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.*;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.*;
import net.minecraft.init.*;
import net.minecraft.inventory.*;
import net.minecraft.item.*;
import net.minecraft.potion.*;
import net.minecraft.world.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.client.event.*;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.opengl.*;
@Mod(modid="legacyqa",name="Private HUD and riding QA",version="1",clientSideOnly=true)
public final class HudQA {
 private static int mask=-1;
 public static PadState poll(ControllerInput input){try{
  if(mask<0){Method m=ControllerInput.class.getDeclaredMethod("poll");m.setAccessible(true);return (PadState)m.invoke(input);}
  Constructor<PadState> c=PadState.class.getDeclaredConstructor(String.class);c.setAccessible(true);PadState p=c.newInstance("DualShock 4 private QA");Field b=PadState.class.getDeclaredField("buttons");b.setAccessible(true);b.setInt(p,mask);return p;
 }catch(Exception e){throw new RuntimeException(e);}}
 private final Path out=Paths.get("/workspace/qa1112/hud1130-results");
 private int stage,ticks,wait,frames,opened,profile,size,mount,guiMount,wearTicks,lastRemaining;
 private boolean done,gammaPending;
 private double jumpBaseY,maxJumpY;
 private Future<?> task;
 private volatile Throwable serverError;
 private final int[][] profiles={{1280,720},{2560,1440},{1920,1080},{1440,1080},{3840,2160},{3024,1964}};
 private final List<Map<String,Object>> cases=new ArrayList<>();private final Map<String,Object> checks=new LinkedHashMap<>();
 private final List<Long> loadingTimes=new ArrayList<>();
 private final List<String> captures=new ArrayList<>();
 private final int[] horseIds=new int[3];private final List<AbstractHorse> serverHorses=new ArrayList<>();
 private Object information;
 @Mod.EventHandler public void init(FMLInitializationEvent e){MinecraftForge.EVENT_BUS.register(this);}
 private static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 private void next(int n){stage=n;wait=0;opened=frames;System.out.println("HUD1130 STAGE "+stage+" mount="+mount+" profile="+profile+" size="+size);}
 private static Object field(Object target,String name)throws Exception{Field f=target.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(target);}
 private static void set(Object target,String name,Object value)throws Exception{Field f=target.getClass().getDeclaredField(name);f.setAccessible(true);f.set(target,value);}
 private EntityPlayerMP player(Minecraft mc){return mc.getIntegratedServer().getPlayerList().getPlayerByUUID(mc.player.getUniqueID());}
 private IInventory inventory(AbstractHorse horse){return ReflectionHelper.getPrivateValue(AbstractHorse.class,horse,"horseChest","field_110296_bG");}
 private void shader(boolean on)throws Exception{Class<?> c=Class.forName("net.optifine.shaders.Shaders");c.getMethod("setShaderPack",String.class).invoke(null,on?"LCE-Look-1.11.2-1.1.3.zip":"OFF");c.getMethod("uninit").invoke(null);checks.put("look_loaded",on);}
 private void capture(Minecraft mc,String label)throws Exception{
  check(GL11.glGetError()==0,"OpenGL error: "+label);ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",out.resolve(label+".png").toFile());captures.add(label);
 }
 private final class Probe extends LoadingScreenRenderer {
  Probe(Minecraft mc){super(mc);}
  @Override public void setLoadingProgress(int amount){
   long before=ReflectionHelper.getPrivateValue(LoadingScreenRenderer.class,this,"systemTime","field_73723_d");super.setLoadingProgress(amount);
   long after=ReflectionHelper.getPrivateValue(LoadingScreenRenderer.class,this,"systemTime","field_73723_d");
   if(before!=after&&stage<3)loadingTimes.add(System.nanoTime());
  }
 }
 private void setup(Minecraft mc){try{
  EntityPlayerMP p=player(mc);WorldServer w=p.getServerWorld();p.setGameType(GameType.SURVIVAL);p.setEntityInvulnerable(true);p.capabilities.disableDamage=true;p.sendPlayerAbilities();
  w.setWorldTime(6000);w.getGameRules().setOrCreateGameRule("doDaylightCycle","false");w.getGameRules().setOrCreateGameRule("naturalRegeneration","false");
  ItemStack sword=new ItemStack(Items.DIAMOND_SWORD);sword.addEnchantment(Enchantments.SHARPNESS,5);sword.addEnchantment(Enchantments.UNBREAKING,3);p.inventory.setInventorySlotContents(0,sword);p.inventory.setInventorySlotContents(1,new ItemStack(Items.SADDLE));p.inventory.setInventorySlotContents(2,new ItemStack(Items.IRON_HORSE_ARMOR));p.inventory.setInventorySlotContents(3,new ItemStack(Blocks.COBBLESTONE,32));p.inventory.currentItem=0;
  p.addPotionEffect(new PotionEffect(MobEffects.WITHER,12000,0));p.addPotionEffect(new PotionEffect(MobEffects.SPEED,12000,0));
  double x=w.getSpawnPoint().getX()+.5,z=w.getSpawnPoint().getZ()+.5,y=w.getHeight((int)x,(int)z)+1;p.setPositionAndUpdate(x,y,z);
  AbstractHorse[] horses={new EntityHorse(w),new EntityDonkey(w),new EntityMule(w)};
  for(int i=0;i<horses.length;i++){
   AbstractHorse h=horses[i];h.setPosition(x+i*2,y,z+2);h.setHorseTamed(true);h.setOwnerUniqueId(p.getUniqueID());h.setNoAI(true);h.setHealth(20);h.setCustomNameTag(new String[]{"QA Horse","QA Donkey","QA Mule"}[i]);
   if(h instanceof AbstractChestHorse){((AbstractChestHorse)h).setChested(true);ReflectionHelper.findMethod(AbstractHorse.class,"initHorseChest","func_110226_cD").invoke(h);inventory(h).setInventorySlotContents(0,new ItemStack(Items.SADDLE));}
   w.spawnEntity(h);horseIds[i]=h.getEntityId();serverHorses.add(h);
  }
 }catch(Throwable e){serverError=e;throw new RuntimeException(e);}}
 private void mounted(Minecraft mc,int n){try{EntityPlayerMP p=player(mc);p.dismountRidingEntity();if(n>0){AbstractHorse h=serverHorses.get(n-1);p.setPositionAndUpdate(h.posX,h.posY,h.posZ);p.startRiding(h,true);}else p.setPositionAndUpdate(serverHorses.get(0).posX+2,serverHorses.get(0).posY+1,serverHorses.get(0).posZ+3);}catch(Throwable e){serverError=e;throw new RuntimeException(e);}}
 private void locateInformation()throws Exception{
  Map<?,?> listeners=ReflectionHelper.getPrivateValue(EventBus.class,MinecraftForge.EVENT_BUS,"listeners");
  for(Object subscriber:listeners.keySet())if(subscriber instanceof ConsoleHud){information=field(subscriber,"information");return;}throw new AssertionError("Production HUD subscriber not found");
 }
 private void view(Minecraft mc){int[] p=profiles[profile];mc.resize(p[0],p[1]);ClientConfig.hudSize=size;mc.displayGuiScreen(null);}
 private void inspect(Minecraft mc)throws Exception{
  check(LceHudRenderer.supported(mc),"Mounted/effect HUD fell back to Java");
  check(mount==0?mc.player.getRidingEntity()==null:mc.player.getRidingEntity()!=null&&mc.player.getRidingEntity().getEntityId()==horseIds[mount-1],"Wrong mount state");
  ScaledResolution res=new ScaledResolution(mc);LceHudLayout l=LceHudRenderer.layout(res);check(l.width<=res.getScaledWidth()*.9f+.01,"HUD escaped safe zone");
  check(l.hotbarY+31.5*l.factor<=res.getScaledHeight()*.95+.01,"HUD escaped bottom safe zone");
  List<String> lines=(List<String>)field(information,"selected");check(lines.size()>=3,"Missing enchantment/stat lines");for(String line:lines)check(!line.contains("When in Main Hand"),"Java heading leaked into popup");
  float base=Math.min(res.getScaledWidth()/1920f,res.getScaledHeight()/1080f),bottom=l.rootY-16*l.factor+27*base;
  int text=lines.stream().mapToInt(mc.fontRendererObj::getStringWidth).max().orElse(1);Ps4InformationLayout.Hotbar popup=Ps4InformationLayout.hotbar(res.getScaledWidth(),res.getScaledHeight(),bottom,Ps4InformationLayout.selectedScale(res.getScaledWidth(),res.getScaledHeight()),text,lines.size(),Ps4InformationLayout.crosshairClearance(mc.displayHeight,size));
  check(Math.abs(popup.scale()-Ps4InformationLayout.selectedScale(res.getScaledWidth(),res.getScaledHeight()))<.001,"Popup shrank with HUD size");
  Map<String,Object> row=new LinkedHashMap<>();row.put("framebuffer",new int[]{mc.displayWidth,mc.displayHeight});row.put("hud_size",size);row.put("mount",mount);row.put("factor",l.factor);row.put("popup_scale",popup.scale());cases.add(row);
  if(profile==1&&(size==0||size==2)||profile==3&&mount==1&&size==2||profile==4&&mount==1&&size==1)capture(mc,"hud-"+mount+"-"+profile+"-"+size);
 }
 private GuiContainer container(Minecraft mc){check(mc.currentScreen instanceof Ps4HorseScreen,"Native horse menu was not replaced");return (GuiContainer)mc.currentScreen;}
 private void transfer(Minecraft mc,Item item,int destination)throws Exception{
  GuiContainer screen=container(mc);int from=-1;for(Slot s:screen.inventorySlots.inventorySlots)if(s.inventory==mc.player.inventory&&s.getHasStack()&&s.getStack().getItem()==item){from=s.slotNumber;break;}check(from>=0,"Missing transaction item");
  mc.playerController.windowClick(screen.inventorySlots.windowId,from,0,ClickType.PICKUP,mc.player);mc.playerController.windowClick(screen.inventorySlots.windowId,destination,0,ClickType.PICKUP,mc.player);
 }
 private void gamma(Minecraft mc)throws Exception{
  ScaledResolution r=new ScaledResolution(mc);GlStateManager.matrixMode(GL11.GL_PROJECTION);GlStateManager.loadIdentity();GlStateManager.ortho(0,r.getScaledWidth(),r.getScaledHeight(),0,1000,3000);GlStateManager.matrixMode(GL11.GL_MODELVIEW);GlStateManager.loadIdentity();GlStateManager.translate(0,0,-2000);mc.getFramebuffer().bindFramebuffer(true);
  Method pano=Ps4Panorama.class.getDeclaredMethod("render",int.class,int.class,double.class,boolean.class);pano.setAccessible(true);
  ConsoleLoading.beginFrame();pano.invoke(null,r.getScaledWidth(),r.getScaledHeight(),7.0,false);BufferedImage normal=net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer());ConsoleLoading.endFrame();
  GlStateManager.enableFog();GL11.glFogi(GL11.GL_FOG_MODE,GL11.GL_EXP);GL11.glFogf(GL11.GL_FOG_DENSITY,1);GlStateManager.enableLighting();GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);GlStateManager.enableTexture2D();OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,0,0);
  boolean srgb=GLContext.getCapabilities().GL_EXT_framebuffer_sRGB||GLContext.getCapabilities().GL_ARB_framebuffer_sRGB;if(srgb)GL11.glEnable(0x8db9);
  ConsoleLoading.beginFrame();pano.invoke(null,r.getScaledWidth(),r.getScaledHeight(),7.0,false);BufferedImage entering=net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer());ConsoleLoading.endFrame();
  check(GL11.glIsEnabled(GL11.GL_FOG),"Loading canvas did not restore caller fog");check(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE)==OpenGlHelper.lightmapTexUnit,"Loading canvas did not restore active texture");
  int errors=0;for(int y=0;y<normal.getHeight();y++)for(int x=0;x<normal.getWidth();x++)if((normal.getRGB(x,y)&0xffffff)!=(entering.getRGB(x,y)&0xffffff))errors++;
  check(errors==0,"Loading panorama color changed under world render state: "+errors);checks.put("panorama_mismatched_pixels",errors);
  ImageIO.write(entering,"png",out.resolve("loading-panorama-color.png").toFile());captures.add("loading-panorama-color");
  if(srgb)GL11.glDisable(0x8db9);GlStateManager.disableFog();GlStateManager.disableLighting();mc.entityRenderer.disableLightmap();GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);check(GL11.glGetError()==0,"Gamma test GL error");
 }
 @SubscribeEvent public void render(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.START&&!done&&stage==12){int[] p=profiles[profile];Minecraft mc=Minecraft.getMinecraft();if(mc.displayWidth!=p[0]||mc.getFramebuffer().framebufferWidth!=p[0])mc.resize(p[0],p[1]);mc.player.setAir(150);try{set(information,"remaining",60);}catch(Exception error){fail(error);}}
  if(e.phase==TickEvent.Phase.END){frames++;if(gammaPending){gammaPending=false;try{gamma(Minecraft.getMinecraft());}catch(Throwable error){fail(error);}}}
 }
 @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){if(done||e.phase!=TickEvent.Phase.END)return;ticks++;wait++;Minecraft mc=Minecraft.getMinecraft();try{
  Files.createDirectories(out);if(serverError!=null)throw new RuntimeException(serverError);check(ticks<20000,"QA timeout stage "+stage);
  if(stage>0&&stage<3&&!(mc.loadingScreen instanceof Probe))mc.loadingScreen=new Probe(mc);
  switch(stage){
   case 0:if(ticks>100&&mc.currentScreen instanceof GuiMainMenu){ConsoleStartup.finish();mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.limitFramerate=60;mc.gameSettings.renderDistanceChunks=2;mc.gameSettings.guiScale=0;if(mc.isFullScreen())mc.toggleFullscreen();shader(false);ClientConfig.consoleHud=true;ClientConfig.glyphStyle=1;mask=0;next(1);}break;
   case 1:if(wait>20){mc.loadingScreen=new Probe(mc);mc.launchIntegratedServer("qa1130-presentation","QA HUD 1.13.0",new WorldSettings(83226,GameType.CREATIVE,true,false,dev.legacyconsole.worldgen.LegacyWorldType.INSTANCE).setGeneratorOptions(new dev.legacyconsole.worldgen.LegacyWorldSettings(dev.legacyconsole.worldgen.Ps4WorldSize.CLASSIC,dev.legacyconsole.worldgen.Ps4BiomeScale.SMALL).toJson()));next(2);}break;
   case 2:if(mc.player!=null&&mc.world!=null&&wait>60){task=mc.getIntegratedServer().addScheduledTask(()->setup(mc));next(3);}break;
   case 3:if(task.isDone()&&wait>40){task.get();locateInformation();List<Long> intervals=new ArrayList<>();for(int i=1;i<loadingTimes.size();i++)intervals.add((loadingTimes.get(i)-loadingTimes.get(i-1))/1000000);Collections.sort(intervals);check(intervals.size()>20,"Too few loading samples");long median=intervals.get(intervals.size()/2);check(median<80,"Loading still throttled: "+median);checks.put("loading_frames",loadingTimes.size());checks.put("loading_median_ms",median);task=mc.getIntegratedServer().addScheduledTask(()->mounted(mc,1));next(4);}break;
   case 4:if(task.isDone()&&mc.player.getRidingEntity()!=null&&wait>40){task.get();mask=PadState.TRIANGLE;next(5);}break;
   case 5:if(wait>80&&!(mc.currentScreen instanceof Ps4HorseScreen))throw new AssertionError("Triangle opened "+mc.currentScreen);if(mc.currentScreen instanceof Ps4HorseScreen){mask=0;container(mc);capture(mc,"horse-inventory-empty");next(6);}break;
   case 6:if(wait>20){transfer(mc,Items.SADDLE,0);transfer(mc,Items.IRON_HORSE_ARMOR,1);next(7);}break;
   case 7:if(wait>30){task=mc.getIntegratedServer().addScheduledTask(()->{AbstractHorse h=serverHorses.get(0);check(h.isHorseSaddled()&&inventory(h).getStackInSlot(1).getItem()==Items.IRON_HORSE_ARMOR,"Native horse equipment transaction failed");});next(8);}break;
   case 8:if(task.isDone()){task.get();capture(mc,"horse-inventory-equipped");checks.put("triangle_horse_inventory",true);checks.put("native_saddle_and_armor",true);mc.player.closeScreen();mask=0;next(9);}break;
   case 9:if(wait>30){mask=PadState.CROSS;next(10);}break;
   case 10:if(wait==18){check(mc.player.getHorseJumpPower()>.5,"Cross did not charge native horse jump");checks.put("cross_jump_charge",mc.player.getHorseJumpPower());jumpBaseY=maxJumpY=mc.player.getRidingEntity().posY;mask=0;next(11);}break;
   case 11:if(mc.player.getRidingEntity()!=null)maxJumpY=Math.max(maxJumpY,mc.player.getRidingEntity().posY);if(wait>25){check(maxJumpY>jumpBaseY+.15,"Cross release did not execute native jump");checks.put("native_jump_height",maxJumpY-jumpBaseY);mount=0;profile=size=0;task=mc.getIntegratedServer().addScheduledTask(()->mounted(mc,mount));next(13);}break;
   case 13:if(task.isDone()&&wait>15){task.get();view(mc);next(12);}break;
   case 12:if(wait>6&&frames-opened>3){inspect(mc);if(++size<3){ClientConfig.hudSize=size;next(12);}else{size=0;if(++profile<profiles.length){view(mc);next(12);}else if(++mount<4){profile=0;task=mc.getIntegratedServer().addScheduledTask(()->mounted(mc,mount));next(13);}else{profile=1;size=1;view(mc);next(14);}}}break;
   case 14:if(wait>20){gammaPending=true;next(15);}break;
   case 15:if(wait>10){mask=PadState.R3;next(16);}break;
   case 16:if(wait>80)throw new AssertionError("R3 did not dismount");if(wait>10&&mc.player.getRidingEntity()==null){mask=0;next(17);}break;
   case 17:if(wait>10){check(!ControllerInput.INSTANCE.sneak&&!mc.gameSettings.keyBindSneak.isKeyDown(),"Dismount latched crouch");checks.put("r3_dismount_without_latched_crouch",true);task=mc.getIntegratedServer().addScheduledTask(()->mounted(mc,2));next(18);}break;
   case 18:if(task.isDone()&&wait>20){task.get();mask=PadState.TRIANGLE;next(19);}break;
   case 19:if(wait>80&&!(mc.currentScreen instanceof Ps4HorseScreen))throw new AssertionError("Donkey inventory did not open");if(mc.currentScreen instanceof Ps4HorseScreen){mask=0;capture(mc,"donkey-inventory");GuiContainer screen=container(mc);check(screen.inventorySlots.inventorySlots.size()==53,"Wrong donkey cargo count");int from=-1;for(Slot slot:screen.inventorySlots.inventorySlots)if(slot.inventory==mc.player.inventory&&slot.getHasStack()&&slot.getStack().getItem()==Item.getItemFromBlock(Blocks.COBBLESTONE))from=slot.slotNumber;check(from>=0,"Cargo item missing");mc.playerController.windowClick(screen.inventorySlots.windowId,from,0,ClickType.QUICK_MOVE,mc.player);next(20);}break;
   case 20:if(wait>20){task=mc.getIntegratedServer().addScheduledTask(()->{int count=0;IInventory inv=inventory(serverHorses.get(1));for(int i=2;i<inv.getSizeInventory();i++)count+=inv.getStackInSlot(i).getCount();check(count==32,"Native donkey quick move failed");});next(21);}break;
   case 21:if(task.isDone()){task.get();checks.put("native_donkey_cargo_transaction",true);mc.player.closeScreen();mask=0;task=mc.getIntegratedServer().addScheduledTask(()->mounted(mc,3));next(28);}break;
   case 28:if(task.isDone()&&wait>20&&!ControllerInput.INSTANCE.blocksMenuJump()&&mc.player.getRidingEntity()!=null&&mc.player.getRidingEntity().getEntityId()==horseIds[2]){task.get();mask=PadState.TRIANGLE;next(29);}break;
   case 29:if(wait>80&&!(mc.currentScreen instanceof Ps4HorseScreen))throw new AssertionError("Mule inventory did not open");if(mc.currentScreen instanceof Ps4HorseScreen){mask=0;check(container(mc).inventorySlots.inventorySlots.size()==53,"Wrong mule cargo count");capture(mc,"mule-inventory");checks.put("native_mule_inventory",true);mc.player.closeScreen();next(22);}break;
   case 22:if(wait>25){lastRemaining=60;wearTicks=0;mc.player.inventory.currentItem=4;next(23);}break;
   case 23:if(wait>2){mc.player.inventory.currentItem=0;next(24);}break;
   case 24:if(wait>3){lastRemaining=((Number)field(information,"remaining")).intValue();next(25);}break;
   case 25:{int n=((Number)field(information,"remaining")).intValue();check(n<=lastRemaining,"Tool wear restarted the popup");lastRemaining=n;mc.player.getHeldItemMainhand().setItemDamage(++wearTicks);if(wait>65){check(n==0,"Popup did not retire after sixty ticks");checks.put("wear_did_not_restart_popup",true);shader(true);next(26);}break;}
   case 26:if(wait>50){boolean loaded=Class.forName("net.optifine.shaders.Shaders").getField("shaderPackLoaded").getBoolean(null);check(loaded,"LCE Look not loaded");checks.put("lce_look_verified",loaded);capture(mc,"hud-with-look");gammaPending=true;next(27);}break;
   case 27:if(wait>15){check(!gammaPending,"Gamma fixture did not run");shader(false);finish(mc);}break;
  }
 }catch(Throwable error){fail(error);}}
 private void finish(Minecraft mc)throws Exception{Map<String,Object> report=new LinkedHashMap<>();report.put("status","passed");report.put("mod_version",LegacyConsole.VERSION);report.put("forge",net.minecraftforge.common.ForgeVersion.getVersion());report.put("optifine","1.11.2 HD U G5");report.put("checks",checks);report.put("cases",cases);report.put("captures",captures);report.put("limits","Software GL framebuffer tests; simulated SDL input through a private poll shim. Physical PS4/Retina/controller hardware and remote multiplayer are unverified. Popup timer is held only for layout captures; separate live ticks verify expiry and durability behavior.");Files.write(out.resolve("report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report).getBytes("UTF-8"));done=true;mask=0;mc.resize(Display.getWidth(),Display.getHeight());mc.displayGuiScreen(new ConsolePauseMenu());System.out.println("HUD1130 PASS");}
 private void fail(Throwable error){done=true;mask=0;error.printStackTrace();try{Files.createDirectories(out);Files.write(out.resolve("failure.txt"),("stage="+stage+" profile="+profile+" size="+size+" mount="+mount+" "+error).getBytes("UTF-8"));}catch(Exception ignored){}}
}
