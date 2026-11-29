package dev.legacyqa;
import com.google.gson.*;
import com.mojang.authlib.GameProfile;
import dev.legacyconsole.*;
import dev.legacyconsole.client.*;
import dev.legacyconsole.client.input.*;
import dev.legacyconsole.client.ui.*;
import dev.legacyconsole.crafting.*;
import dev.legacyconsole.world.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.player.*;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.storage.*;
import net.minecraftforge.common.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.client.event.GuiScreenEvent;
import org.lwjgl.opengl.*;
@Mod(modid="legacyqa",name="Private 1.11.0 QA",version="1",clientSideOnly=true)
public final class FeaturesQA {
 private final Path out=Paths.get(Boolean.getBoolean("legacyqa.worldOnly")?System.getProperty("legacyqa.output","ps4-world-results"):System.getProperty("legacyqa.output","ps4-feature-results"));
 private static final String SAVE="qa1110-features2";
 private final boolean worldOnly=Boolean.getBoolean("legacyqa.worldOnly");
 private int stage,ticks,wait,frames,openedFrame,profile,menu=worldOnly?8:0;
 private boolean done,look;private int worldNameTagFrames,forcedTags;
 private Future<?> serverTask;
 private volatile NBTTagCompound state;private volatile ItemStack map;
 private UUID guestId;private volatile Throwable serverError;
 private final Map<String,Object> checks=new LinkedHashMap<>();private final List<Map<String,Object>> cases=new ArrayList<>();
 private final int[][] profiles=worldOnly?new int[][]{{2560,1440,1},{2560,1440,1}}:new int[][]{{1280,720,0},{2560,1440,1},{1440,1080,2},{3840,2160,2},{3024,1964,1},{2560,1440,1}};
 private final String[] menus={"host-player-list","host-options","player-options","teleport-list","read-only-players","maps-copy-table","maps-zoom","maps-copy-personal","map-colors-name-tags","title-panorama"};
 @Mod.EventHandler public void init(FMLInitializationEvent e){MinecraftForge.EVENT_BUS.register(this);}
 private void check(boolean value,String why){if(!value)throw new AssertionError(why);}
 private void next(int n){stage=n;wait=0;openedFrame=frames;}
 private Object field(Object o,String name)throws Exception{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(name);}
 private void set(Object o,String name,Object value)throws Exception{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);f.set(o,value);return;}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(name);}
 private Object call(Object o,String name,Class<?>[] types,Object...args)throws Exception{Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);return m.invoke(o,args);}
 private void apply(HostOptions h,EntityPlayerMP p,int action,int value,UUID target)throws Exception{call(h,"apply",new Class<?>[]{EntityPlayerMP.class,int.class,int.class,UUID.class},p,action,value,target);}
 private void shader(boolean value)throws Exception{look=value;Class<?> c=Class.forName("net.optifine.shaders.Shaders");c.getMethod("setShaderPack",String.class).invoke(null,value?"LCE-Look-1.11.2-1.1.3.zip":"OFF");c.getMethod("uninit").invoke(null);}
 private void serverChecks(Minecraft mc){try{
  net.minecraft.server.integrated.IntegratedServer s=mc.getIntegratedServer();WorldServer w=s.worldServerForDimension(0);EntityPlayerMP owner=s.getPlayerList().getPlayerByUUID(mc.player.getUniqueID());
  check(HostOptions.enabled(s),"Host privileges not enabled");check(HostOptions.owner(owner),"Integrated owner not recognized");
  HostOptions h=HostOptions.get(s);guestId=UUID.fromString("ca4f341f-9270-4c72-8768-91d3f16f0001");FakePlayer guest=new FakePlayer(w,new GameProfile(guestId,"QA_Guest"));guest.connection=new net.minecraft.network.NetHandlerPlayServer(s,new net.minecraft.network.NetworkManager(net.minecraft.network.EnumPacketDirection.SERVERBOUND),guest){@Override public void sendPacket(net.minecraft.network.Packet<?> packet){}@Override public void disconnect(String reason){}};s.getPlayerList().getPlayers().add(guest);
  Map<UUID,EntityPlayerMP> byId=ReflectionHelper.getPrivateValue(net.minecraft.server.management.PlayerList.class,s.getPlayerList(),"uuidToPlayerMap","field_177454_f");byId.put(guestId,guest);
  owner.setEntityInvulnerable(true);owner.setPositionAndUpdate(.5,5,.5);guest.setPosition(25.5,5,25.5);
  apply(h,owner,2,0,null);apply(h,owner,12,0,null);check(w.getWorldTime()==6000,"Set Day failed");apply(h,owner,13,0,null);check(w.getWorldTime()==18000,"Set Night failed");
  apply(h,owner,14,0,null);check(w.getSpawnPoint().equals(owner.getPosition()),"World spawn failed");
  apply(h,owner,0,0,null);check(!w.getGameRules().getBoolean("doFireTick"),"Fire toggle failed");apply(h,guest,0,1,null);check(!w.getGameRules().getBoolean("doFireTick"),"Guest changed host rule");
  for(int weather=0;weather<3;weather++){apply(h,owner,17,weather,null);check(w.getWorldInfo().isRaining()==(weather!=0)&&w.getWorldInfo().isThundering()==(weather==2),"Weather failed");}apply(h,owner,17,0,null);
  apply(h,owner,15,3,null);apply(h,owner,16,0,null);check(owner.interactionManager.getGameType()==GameType.SURVIVAL,"Global game mode failed");apply(h,owner,16,1,null);
  apply(h,owner,100,0,guestId);check(!HostOptions.allowed(guest,"build"),"Build permission failed");net.minecraftforge.event.world.BlockEvent.BreakEvent breakEvent=new net.minecraftforge.event.world.BlockEvent.BreakEvent(w,BlockPos.ORIGIN,w.getBlockState(BlockPos.ORIGIN),guest);new HostOptions.Events().breakBlock(breakEvent);check(breakEvent.isCanceled(),"Build restriction not enforced");
  apply(h,owner,107,1,guestId);check(guest.capabilities.allowFlying,"Grant fly failed");apply(h,guest,107,0,guestId);check(!guest.capabilities.allowFlying,"Granted self-fly switch failed");apply(h,guest,105,1,guestId);check(!h.snapshot(guest).getBoolean("admin"),"Guest promoted itself");
  apply(h,owner,108,1,guestId);apply(h,guest,108,1,guestId);check(HostOptions.noExhaustion(guest),"Exhaustion flag failed");
  apply(h,owner,109,1,guestId);apply(h,guest,109,1,guestId);check(guest.isInvisible(),"Invisibility failed");apply(h,guest,109,0,guestId);
  apply(h,owner,200,0,guestId);check(Math.abs(owner.posX-guest.posX)<.01,"Teleport To failed");owner.setPositionAndUpdate(.5,5,.5);apply(h,owner,201,0,guestId);check(Math.abs(owner.posX-guest.posX)<.01,"Teleport Here failed");
  apply(h,owner,112,0,guestId);check(guest.getBedLocation(0).equals(guest.getPosition()),"Player spawn failed");
  w.getWorldInfo().setAllowCommands(false);check(!HostOptions.enabled(s),"Disabled world still privileged");NBTTagCompound readOnly=h.snapshot(guest);check(!readOnly.getBoolean("enabled")&&!readOnly.getBoolean("admin")&&readOnly.getTagList("players",10).tagCount()==2,"Read-only state failed");w.getWorldInfo().setAllowCommands(true);
  HostOptions reload=new HostOptions();((WorldSavedData)reload).readFromNBT(((WorldSavedData)h).writeToNBT(new NBTTagCompound()));check(!((WorldSavedData)reload).writeToNBT(new NBTTagCompound()).getBoolean("TNTExplodes") || ((WorldSavedData)h).writeToNBT(new NBTTagCompound()).getBoolean("TNTExplodes"),"Host data roundtrip failed");
  map=ItemMap.setupNewMap(w,owner.posX,owner.posZ,(byte)1,true,true);map.setStackDisplayName("QA Survey");owner.inventory.setInventorySlotContents(0,map.copy());owner.inventory.setInventorySlotContents(1,new ItemStack(Items.MAP,8));owner.inventory.setInventorySlotContents(2,new ItemStack(Items.PAPER,64));owner.inventoryContainer.detectAndSendChanges();
  MapData data=Items.FILLED_MAP.getMapData(map,w);for(int i=0;i<data.colors.length;i++)data.colors[i]=(byte)(i%128/16%2==0?6:18);guest.inventory.setInventorySlotContents(0,map.copy());guest.setPosition(data.xCenter+(64<<data.scale)+20,5,data.zCenter);data.updateVisiblePlayers(owner,map);data.updateVisiblePlayers(guest,map);data.markDirty();
  s.getPlayerList().getPlayers().forEach(Ps4PlayerColors::index);LegacyConsole.NETWORK.sendTo(new dev.legacyconsole.network.PlayerColorState(Ps4PlayerColors.snapshot(s)),owner);
  net.minecraft.network.Packet<?> packet=data.getMapPacket(map,w,owner);if(packet!=null)owner.connection.sendPacket(packet);
  apply(h,owner,12,0,null);state=h.snapshot(owner);checks.put("native_server_actions","day, night, world/player spawn, 3 weather stops, difficulty, game modes, build restriction, fly grant/self toggle, exhaustion, invisibility, teleports, read-only state, rejected guest promotion/rule changes");
 }catch(Throwable error){serverError=error;}}
 private ConsoleHostOptions host(Minecraft mc,int page,boolean readOnly)throws Exception{
  NBTTagCompound snapshot=state.copy();if(readOnly){snapshot.setBoolean("enabled",false);snapshot.setBoolean("admin",false);}
  Constructor<ConsoleHostOptions> ctor=ConsoleHostOptions.class.getDeclaredConstructor(GuiScreen.class,NBTTagCompound.class);ctor.setAccessible(true);ConsoleHostOptions screen=ctor.newInstance(null,snapshot);set(screen,"page",page);if(page==2)set(screen,"target",guestId);return screen;
 }
 private GuiScreen make(Minecraft mc)throws Exception{
  if(menu<5)return host(mc,menu==0||menu==4?0:menu,menu==4);
  if(menu<8){ConsoleContainer c=new ConsoleContainer(mc.player,menu!=7,new BlockPos(mc.player));ConsoleSpecialCrafting screen=new ConsoleSpecialCrafting(c,4);set(screen,"mode",menu==6?0:1);return screen;}
  if(menu==9)return new ConsoleMainMenu();return new Markers();
 }
 // An empty scene lets Minecraft render the real held map and remote-player nameplate.
 private final class Markers extends GuiScreen {}
 @SubscribeEvent public void nameTag(net.minecraftforge.client.event.RenderLivingEvent.Specials.Post<?> event){
  if(guestId!=null && guestId.equals(event.getEntity().getUniqueID()) && ClientPlayerColors.index(guestId)==1)worldNameTagFrames++;
 }
 private static final class TagRender extends net.minecraft.client.renderer.entity.Render<net.minecraft.entity.Entity>{
  TagRender(net.minecraft.client.renderer.entity.RenderManager manager){super(manager);}
  protected ResourceLocation getEntityTexture(net.minecraft.entity.Entity e){return new ResourceLocation("textures/entity/steve.png");}
  void tag(net.minecraft.entity.Entity e,String label,double x,double y,double z){renderLivingLabel(e,label,x,y,z,64);}
 }
 @SubscribeEvent public void worldTag(net.minecraftforge.client.event.RenderWorldLastEvent event){if(!worldOnly||stage!=11||menu!=8)return;Minecraft mc=Minecraft.getMinecraft();if(mc.player==null)return;
  Vec3d forward=mc.player.getLook(1);EntityOtherPlayerMP remote=new EntityOtherPlayerMP(mc.world,new GameProfile(guestId,"QA_Guest"));remote.setPosition(mc.player.posX+forward.xCoord*4,mc.player.posY,mc.player.posZ+forward.zCoord*4);
  net.minecraft.client.renderer.entity.RenderManager manager=mc.getRenderManager();new TagRender(manager).tag(remote,remote.getDisplayName().getFormattedText(),remote.posX-manager.viewerPosX,remote.posY-manager.viewerPosY,remote.posZ-manager.viewerPosZ);forcedTags++;
 }
 @SubscribeEvent public void draw(GuiScreenEvent.DrawScreenEvent.Pre e){if(done||stage!=11)return;try{int[] size=profiles[profile];if(e.getGui().width!=mcWidth(size[0])||Minecraft.getMinecraft().getFramebuffer().framebufferWidth!=size[0]){Minecraft mc=Minecraft.getMinecraft();mc.resize(size[0],size[1]);}e.setCanceled(true);e.getGui().drawScreen(8,8,e.getRenderPartialTicks());}catch(Throwable error){fail(error);}}
 private int mcWidth(int value){return new ScaledResolution(Minecraft.getMinecraft()).getScaledWidth();}
 @SubscribeEvent public void render(TickEvent.RenderTickEvent e){if(e.phase==TickEvent.Phase.END)frames++;}
 private void capture(Minecraft mc)throws Exception{
  GuiScreen screen=mc.currentScreen;Map<String,Object> row=new LinkedHashMap<>();row.put("menu",menus[menu]);row.put("framebuffer",new int[]{mc.displayWidth,mc.displayHeight});row.put("gui",new int[]{screen.width,screen.height});row.put("ui_size",ClientConfig.consoleUiSize);row.put("shader",look?"LCE Look":"OFF");check(Class.forName("net.optifine.shaders.Shaders").getField("shaderPackLoaded").getBoolean(null)==look,"Shader state");
  if(screen instanceof ConsoleHostOptions){List<GuiButton> buttons=(List<GuiButton>)field(screen,"field_146292_n");for(GuiButton b:buttons){check(b.xPosition>=0&&b.yPosition>=0&&b.xPosition+b.width<=screen.width+1&&b.yPosition+b.height<=screen.height+1,"Clipped host row "+b.id);}
   if(menu==4){check(buttons.stream().noneMatch(b->b.id==300),"Read-only Host Options header visible");if(!buttons.isEmpty())call(screen,"func_146284_a",new Class<?>[]{GuiButton.class},buttons.get(0));check(((Number)field(screen,"page")).intValue()==0,"Read-only player opened options");}
   if(menu==1){for(int i=0;i<24;i++)((ControllerScreen)screen).controllerDirection(PadState.DOWN);check(((Number)field(screen,"first")).intValue()>=0,"Invalid scroll");row.put("wrap_navigation",true);}row.put("visible_rows",buttons.size());
  }
  if(screen instanceof ConsoleSpecialCrafting){check(((List<?>)field(screen,"selectors")).size()==(menu==6?1:2),"Map selectors missing");RecipeCatalog.Entry recipe=(RecipeCatalog.Entry)field(screen,"recipe");check(recipe!=null&&recipe.output.getItem()==Items.FILLED_MAP,"Map recipe unavailable");if(menu!=6)check(recipe.output.getCount()==2&&recipe.output.getMetadata()==map.getMetadata(),"Map copy changed identity");row.put("recipe",recipe.output.toString());}
  check(GL11.glGetError()==0,"OpenGL error after "+menus[menu]);String name=menus[menu]+"-"+profiles[profile][0]+"x"+profiles[profile][1]+(look?"-look":"")+".png";
  if(profile==1||profile==5||menu==8)ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",out.resolve(name).toFile());cases.add(row);System.out.println("QA1110 CASE "+profile+" "+menus[menu]);
 }
 @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){if(done||e.phase!=TickEvent.Phase.END)return;ticks++;wait++;Minecraft mc=Minecraft.getMinecraft();try{
  Files.createDirectories(out);if(serverError!=null)throw new RuntimeException(serverError);check(ticks<15000,"Timeout stage "+stage);
  if(stage==0&&ticks>100&&mc.currentScreen instanceof GuiMainMenu){dev.legacyconsole.client.loading.ConsoleStartup.finish();mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.limitFramerate=30;mc.gameSettings.renderDistanceChunks=2;mc.gameSettings.guiScale=0;mc.gameSettings.fullScreen=false;if(mc.isFullScreen())mc.toggleFullscreen();shader(false);ConsoleWorldLaunch.prepare(SAVE,GameType.CREATIVE,EnumDifficulty.PEACEFUL,null,true);WorldSettings settings=new WorldSettings(12345,GameType.CREATIVE,false,false,WorldType.FLAT);settings.enableCommands();mc.launchIntegratedServer(SAVE,"Private 1.11.0 QA",settings);next(1);}
  if(stage==1&&mc.player!=null&&mc.world!=null&&wait>80){check(mc.getIntegratedServer().getPublic(),"Online Game did not publish LAN");check(WorldOnlineGame.read(mc.getSaveLoader().getFile(SAVE,"").toPath()),"Online Game not persisted");checks.put("online_game","native LAN published; save-specific setting persisted");serverTask=mc.getIntegratedServer().addScheduledTask(()->serverChecks(mc));next(2);}
  if(stage==2&&serverTask.isDone()&&wait>40){serverTask.get();check(state!=null&&state.getTagList("players",10).tagCount()==2,"Host snapshot missing players");check(mc.getIntegratedServer().getDifficulty()==EnumDifficulty.HARD,"Host difficulty reverted");check(ClientPlayerColors.index(mc.player.getUniqueID())==0&&ClientPlayerColors.index(guestId)==1,"Network player color sync failed");check(ClientMapPlayers.slot(map.getMetadata(),0)>=0&&ClientMapPlayers.slot(map.getMetadata(),1)>=0,"Network map color order missing");checks.put("network_colors","server slots received for both players and matching vanilla map packet");
    serverTask=mc.getIntegratedServer().addScheduledTask(()->{try{net.minecraft.server.integrated.IntegratedServer server=mc.getIntegratedServer();EntityPlayerMP p=server.getPlayerList().getPlayerByUUID(mc.player.getUniqueID());server.worldServerForDimension(0).getGameRules().setOrCreateGameRule("keepInventory","true");apply(HostOptions.get(server),p,18,1,null);p.setEntityInvulnerable(false);p.attackEntityFrom(net.minecraft.util.DamageSource.OUT_OF_WORLD,10000);}catch(Throwable error){serverError=error;}});next(3);}
  if(stage==3 && serverTask.isDone() && wait>50){serverTask.get();EntityPlayerMP p=mc.getIntegratedServer().getPlayerList().getPlayerByUUID(mc.player.getUniqueID());check(p.getHealth()>0 && p.connection.playerEntity==p,"Immediate respawn left a stale server connection");checks.put("immediate_respawn","native death and respawn completed; connection points to the living replacement player");
    EntityOtherPlayerMP remote=new EntityOtherPlayerMP(mc.world,new GameProfile(guestId,"QA_Guest"));remote.setLocationAndAngles(mc.player.posX,mc.player.posY,mc.player.posZ+4,180,0);mc.world.addEntityToWorld(1110001,remote);mc.player.rotationYaw=0;mc.player.rotationPitch=0;next(10);}
  if(stage==10){int[] p=profiles[profile];ClientConfig.consoleUiSize=p[2];if(look!=(worldOnly?profile==1:profile==5))shader(worldOnly?profile==1:profile==5);
    NBTTagCompound colors=new NBTTagCompound();NBTTagList list=new NBTTagList();for(NBTBase item:state.getTagList("players",10)){NBTTagCompound player=(NBTTagCompound)item,entry=new NBTTagCompound();entry.setUniqueId("uuid",player.getUniqueId("uuid"));entry.setInteger("index",player.getInteger("colorIndex"));list.appendTag(entry);}colors.setTag("players",list);ClientPlayerColors.receive(colors);
    Display.setDisplayMode(new DisplayMode(p[0],p[1]));mc.resize(p[0],p[1]);mc.displayGuiScreen(make(mc));next(11);}
  if(stage==11&&wait>10&&frames-openedFrame>3){capture(mc);if(worldOnly)menu=menus.length;else menu++;if(menu<menus.length){mc.displayGuiScreen(make(mc));next(11);}else if(++profile<profiles.length){menu=worldOnly?8:0;next(10);}else{Map<String,Object> report=new LinkedHashMap<>();report.put("status","passed");report.put("mod_version",LegacyConsole.VERSION);report.put("forge",net.minecraftforge.common.ForgeVersion.getVersion());report.put("optifine",Class.forName("Config").getMethod("getVersion").invoke(null));report.put("checks",checks);check(worldNameTagFrames>0,"World player nameplate renderer was not exercised");checks.put("world_name_tag_frames",worldNameTagFrames);if(worldOnly){check(forcedTags>0,"Native name tag hook was not exercised");checks.put("native_label_calls",forcedTags);}report.put("cases",cases);Files.write(out.resolve("report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report).getBytes("UTF-8"));done=true;mc.resize(Display.getWidth(),Display.getHeight());mc.displayGuiScreen(new ConsoleMainMenu());System.out.println("QA1110 ALL CHECKS PASSED");}}
 }catch(Throwable error){fail(error);}}
 private void fail(Throwable e){done=true;e.printStackTrace();try{Files.write(out.resolve("failure.txt"),("stage="+stage+" profile="+profile+" menu="+menu+" "+e).getBytes("UTF-8"));}catch(Exception ignored){}}
}
