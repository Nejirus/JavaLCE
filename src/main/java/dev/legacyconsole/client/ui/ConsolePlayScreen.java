package dev.legacyconsole.client.ui;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.player.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.server.*;
import net.minecraft.client.resources.language.*;
import net.minecraft.client.sounds.*;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.model.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.entity.vehicle.*;
import net.minecraft.world.entity.decoration.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.level.saveddata.maps.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.flat.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.*;
import net.minecraft.resources.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.*;
import net.minecraft.network.chat.*;
import net.minecraft.network.protocol.game.*;
import net.minecraft.sounds.*;
import net.minecraft.util.*;
import net.minecraft.server.*;
import net.minecraft.server.level.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.server.IntegratedServer;
import dev.legacyconsole.port.*;
import dev.legacyconsole.port.Gui;
import dev.legacyconsole.port.GlStateManager;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import dev.legacyconsole.port.ReflectionHelper;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;





import net.minecraft.server.packs.resources.*;
import net.minecraft.server.packs.*;
import com.google.gson.*;
import java.nio.charset.StandardCharsets;
/** PS4 Load/Create/Join scene, reached from Play Game on the title screen. */
public final class ConsolePlayScreen extends ConsolePanelScreen implements ControllerScreen {
  private static final ExecutorService PINGS=Executors.newFixedThreadPool(3,r->{
    Thread thread=new Thread(r,"Legacy server status");thread.setDaemon(true);return thread;
  });
  private final List<LevelSummary> worlds=new ArrayList<>();
  private final List<ServerData> lanServers=new ArrayList<>();
  private final Map<String,ResourceLocation> icons=new HashMap<>();
  private final Ps4PlayNavigation navigation;
  private final ServerStatusPinger pinger=new ServerStatusPinger();
  private ServerList servers;
  private LanServerDetection.LanServerList lanList;
  private LanServerDetection.LanServerDetector lanThread;
  private Ps4MenuArt art;
  private float[] list;
  private int pendingJoinSelection=-1;
  private String error="";

  public ConsolePlayScreen(Screen parent,int previousTab) {
    super(parent,"Play Game");
    navigation=new Ps4PlayNavigation(previousTab);
  }

  @Override public void initGui() {
    art=new Ps4MenuArt("LoadCreateJoinMenu",width,height);
    loadData();startLan();syncLanServers();
    navigation.update(worlds.size(),2,servers.size()+lanServers.size());
    if(pendingJoinSelection>=0) {
      navigation.tab=2;navigation.select(pendingJoinSelection);pendingJoinSelection=-1;
    }
    rebuild();
  }

  private void loadData() {
    error="";worlds.clear();
    try {
      worlds.addAll(mc.getLevelSource().getLevelList());Collections.sort(worlds);
    } catch(Exception exception) {
      error="Unable to read world list";LegacyConsole.log.warn(error,exception);
    }
    servers=new ServerList(mc);
  }

  private void startLan() {
    if(lanThread!=null && lanThread.isAlive())return;
    // Child menus stop discovery. Keep its results when restarting on return.
    if(lanList==null)lanList=new LanServerDetection.LanServerList();
    try {
      lanThread=new LanServerDetection.LanServerDetector(lanList);lanThread.start();
    } catch(IOException exception) {LegacyConsole.log.debug("LAN discovery unavailable",exception);}
  }

  private void syncLanServers() {
    if(lanList==null)return;
    synchronized(lanList) {
      lanServers.clear();
      for(LanServer server:lanList.getServers())
        lanServers.add(new ServerData(server.getMotd(),server.getAddress(),true));
      lanList.markClean();
    }
  }

  private ServerData server(int index) {
    return index<servers.size()?servers.get(index):lanServers.get(index-servers.size());
  }

  private String rowTitle(int tab,int index) {
    if(tab==0)return worlds.get(index).getLevelName();
    if(tab==2)return server(index).name;
    // Keep the 1.95 tutorial shipped by this branch in the native Create list.
    return index==0?"Create New World":"Play Tutorial";
  }

  private void rebuild() {
    String control=new String[]{"LoadGameList","NewGameList","JoinGameGamesList"}[navigation.tab];
    list=art.control(control,50,50);
    // Match the native 30-source-pixel side inset above the first row as well.
    list[1]=art.py(247);
    list[3]=620*art.scale;
    navigation.rows=Math.max(1,(int)(list[3]/(90*art.scale)));
    navigation.update(worlds.size(),2,servers.size()+lanServers.size());
    buttonList.clear();
    int first=navigation.first[navigation.tab];
    for(int i=first;i<Math.min(navigation.count[navigation.tab],first+navigation.rows);i++) {
      EntryButton button=new EntryButton(navigation.tab,i);
      buttonList.add(LceWidgets.place(button,list[0],list[1]+(i-first)*90*art.scale,list[2],90*art.scale));
    }
    MenuFocus.set(this,navigation.id());
  }

  private void switchTab(int delta) {
    navigation.switchTab(delta);rebuild();ControllerMenus.focus(this,navigation.id());ConsoleAudio.play("tab");
  }

  private void moved(boolean changed) {
    rebuild();ControllerMenus.focus(this,navigation.id());
    if(changed)ConsoleAudio.play("focus");
  }

  private void activate(int tab,int index) {
    if(index<0 || index>=navigation.count[tab])return;
    navigation.tab=tab;navigation.select(index);
    if(tab==0)mc.setScreen(new ConsoleLoadWorld(this,worlds.get(index)));
    else if(tab==2)mc.setScreen(new ConsoleJoinGame(this,server(index)));
    else if(index==0)mc.setScreen(new ConsoleCreateWorld(this));
    else ConsoleTutorialWorld.launch(this);
  }

  private void options() {
    int index=navigation.selected[navigation.tab];
    if(navigation.tab==0 && index<worlds.size())
      mc.setScreen(new ConsoleWorldOptions(this,worlds.get(index)));
    else if(navigation.tab==2 && index<servers.size())
      mc.setScreen(new ConsoleServerOptions(this,servers,index));
    else if(navigation.tab==2)activate(2,index);
  }

  private void refresh() {pinger.removeAll();loadData();rebuild();}
  public void connect(ServerData server) {net.minecraft.client.gui.screens.ConnectScreen.startConnecting(this,mc,net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(server.ip),server);}
  public void loadWorld(LevelSummary level) {loadWorld(level,()->{});}

  public void loadWorld(LevelSummary level,Runnable beforeLaunch) {
    loadWorldWhen(level,()->{beforeLaunch.run();return true;});
  }
  public void loadWorldWhen(LevelSummary level,java.util.function.BooleanSupplier beforeLaunch) {
    Runnable launch=()->{
      if(!level.isDisabled()) {
        if(beforeLaunch.getAsBoolean())ConsoleTutorialWorld.load(level.getLevelId());
      }
    };
    if(level.askToOpenWorld())mc.setScreen(new ConsoleConfirmScreen(this,"World Version",
        "This world was saved in "+level.getWorldVersionName().getString()+". Opening it in 1.17.1 may damage the save.",launch));
    else launch.run();
  }

  @Override protected void actionPerformed(GuiButton button) {
    if(button instanceof EntryButton) {
      EntryButton entry=(EntryButton)button;activate(entry.column,entry.index);
    }
  }

  @Override public void handleMouseInput() throws IOException {
    super.handleMouseInput();int wheel=Mouse.getEventDWheel();
    if(wheel!=0)moved(navigation.move(wheel>0?-1:1));
  }

  @Override protected void keyTyped(char c,int key) throws IOException {
    if(key==Keyboard.KEY_UP || key==Keyboard.KEY_DOWN)moved(navigation.move(key==Keyboard.KEY_UP?-1:1));
    else if(key==Keyboard.KEY_LEFT || key==Keyboard.KEY_RIGHT || key==Keyboard.KEY_TAB)switchTab(key==Keyboard.KEY_LEFT?-1:1);
    else if(key==Keyboard.KEY_PRIOR || key==Keyboard.KEY_NEXT)moved(navigation.page(key==Keyboard.KEY_PRIOR?-1:1));
    else if(key==Keyboard.KEY_RETURN)activate(navigation.tab,navigation.selected[navigation.tab]);
    else if(key==Keyboard.KEY_F5)refresh();
    else if(key==Keyboard.KEY_DELETE)options();
    else if(key==Keyboard.KEY_J)mc.setScreen(new JoinOptions());
    else super.keyTyped(c,key);
  }

  @Override public void updateScreen() {
    pinger.tick();
    if(lanList!=null && lanList.isDirty()) {
      syncLanServers();rebuild();
    }
    for(int i=0;i<servers.size();i++) {
      ServerData server=servers.get(i);
      if(!server.pinged) {
        server.pinged=true;server.ping=-2;server.motd=new TextComponent("Connecting…");
        PINGS.submit(()->{
          try {pinger.pingServer(server,()->{});}catch(Exception exception) {
            server.ping=-1;server.motd=new TextComponent("Unable to connect");
          }
        });
      }
    }
  }

  @Override public void onGuiClosed() {
    pinger.removeAll();
    if(lanThread!=null) {lanThread.interrupt();lanThread=null;}
    for(ResourceLocation texture:icons.values())mc.getTextureManager().release(texture);
    icons.clear();
  }

  @Override public void drawScreen(int mx,int my,float partial) {
    Ps4MenuArt.backdrop(width,height);
    String[] off={"TabOff_Load","TabOff_Create","TabOff_Join"};
    for(int i=0;i<3;i++)if(i!=navigation.tab)art.group(off[i]);
    art.groupExcept(new String[]{"LoadGame","NewGame","JoinGame"}[navigation.tab],"FJ_PanelRecess");
    // The PS4 Load tab reserves a bottom strip for platform save-space information.
    // Java has no such bar; use Create/Join's uniform bottom inset on all three tabs.
    art.widget("skinHDGraphics:FJ_PanelRecess",525,217,873,680);
    String[] titles={"Load","Create","Join"};
    for(int i=0;i<3;i++)art.centeredLabel(titles[i],495+i*310,navigation.tab==i?110:118,
        310,navigation.tab==i?76:68,"FJ_Label_Black",ConsoleTheme.DARK);
    if(!ControllerCursor.active())for(GuiButton button:buttonList)if(ConsoleTheme.buttonHover(button,mx,my)) {
      EntryButton entry=(EntryButton)button;
      if(navigation.select(entry.index))moved(false);
      break;
    }
    for(GuiButton button:buttonList)button.drawButton(mc,mx,my);
    if(navigation.count[navigation.tab]==0)
      art.label(navigation.tab==0?"No saved worlds":"No games found",555,255,780,"FJ_Label_Black",ConsoleTheme.DARK);
    if(!error.isEmpty())art.label(error,555,850,780,"FJ_Label_Red",0xffb03030);
    if(navigation.canScrollDown())scrollArrow(false);
    if(navigation.canScrollUp())scrollArrow(true);
    List<String> hints=new ArrayList<>(Arrays.asList("cross","Select","circle","Back"));
    if(navigation.tab!=1 && navigation.count[navigation.tab]>0)Collections.addAll(hints,"square","Options");
    if(navigation.tab==2)Collections.addAll(hints,"triangle","Join Options");
    Collections.addAll(hints,"left_bumper","","right_bumper","Select Tab");
    ConsoleTheme.footer(width,height,hints.toArray(new String[0]));
  }

  private void scrollArrow(boolean up) {
    float[] r=Ps4PlayNavigation.arrowBounds(list,art.scale,up);
    Ps4MenuArt.widgetAt("skinHDGraphics:"+(up?"scrollUp":"scrollDown"),r[0],r[1],r[2],r[3]);
  }

  @Override protected void mouseClicked(int x,int y,int button) throws IOException {
    if(button==0 && y>=art.py(110) && y<art.py(186) && x>=art.px(495) && x<art.px(1425)) {
      int next=Math.min(2,(int)((x-art.px(495))/(310*art.scale)));
      navigation.tab=next;rebuild();return;
    }
    for(GuiButton row:buttonList)if(ConsoleTheme.buttonHover(row,x,y)) {
      EntryButton entry=(EntryButton)row;navigation.select(entry.index);MenuFocus.set(this,navigation.id());
      if(button==1){options();return;}
    }
    super.mouseClicked(x,y,button);
  }

  @Override public void controllerOpened(){rebuild();ControllerMenus.focus(this,navigation.id());}
  @Override public boolean controllerDirection(int direction) {
    if(direction==PadState.UP || direction==PadState.DOWN)moved(navigation.move(direction==PadState.UP?-1:1));
    else switchTab(direction==PadState.LEFT?-1:1);
    return true;
  }
  @Override public boolean controllerButton(int button) {
    if(button==PadState.CROSS){activate(navigation.tab,navigation.selected[navigation.tab]);return true;}
    if(button==PadState.SQUARE){options();return true;}
    if(button==PadState.TRIANGLE && navigation.tab==2){mc.setScreen(new JoinOptions());return true;}
    if(button==PadState.L2 || button==PadState.R2){moved(navigation.page(button==PadState.L2?-1:1));return true;}
    if(button==PadState.L1 || button==PadState.R1){switchTab(button==PadState.L1?-1:1);return true;}
    return false;
  }

  private final class EntryButton extends GuiButton {
    final int column,index;
    EntryButton(int column,int index){super(100+index,0,0,200,30,rowTitle(column,index));this.column=column;this.index=index;}
    @Override public void drawButton(Minecraft game,int mx,int my) {
      hovered=ConsoleTheme.buttonHover(this,mx,my);
      boolean focus=ControllerCursor.active()?navigation.selected[column]==index:hovered;
      float[] r=LceWidgets.bounds(this);art.listButton(r,focus);
      ResourceLocation texture=column==1?(index==1?new ResourceLocation("legacyconsole","textures/ps4/tutorial/icon.png"):null):icon(column,index);
      if(column==1&&index==0) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(r[0]+15*art.scale,r[1]+13*art.scale,0);
        GlStateManager.scale(4*art.scale,4*art.scale,1);
        ConsoleTheme.item(new ItemStack(Blocks.GRASS_BLOCK),0,0);
        GlStateManager.popMatrix();
      } else if(texture!=null)PortGraphics.bind(texture);
      else PortGraphics.bind(new ResourceLocation("textures/misc/unknown_server.png"));
      if(column!=1||index==1) {
        GlStateManager.color(1,1,1,1);
        GlStateManager.pushMatrix();GlStateManager.translate(r[0]+15*art.scale,r[1]+13*art.scale,0);
        GlStateManager.scale(64*art.scale,64*art.scale,1);drawModalRectWithCustomSizedTexture(0,0,0,0,1,1,1,1);GlStateManager.popMatrix();
      }
      GlStateManager.pushMatrix();GlStateManager.translate(r[0]+95*art.scale,
          r[1]+(90-FontCompat.get().FONT_HEIGHT*3)/2*art.scale,0);
      GlStateManager.scale(3*art.scale,3*art.scale,1);
      ConsoleTheme.rawText(ConsoleTheme.fit(rowTitle(column,index),(int)((r[2]-110*art.scale)/(3*art.scale))),0,0,
          ConsolePackPalette.color(focus?"FJ_Label_Selected":"FJ_Label",focus?0xffffff00:ConsoleTheme.TEXT));
      GlStateManager.popMatrix();
    }
    @Override public boolean mousePressed(Minecraft game,int x,int y){return enabled&&visible&&ConsoleTheme.buttonHover(this,x,y);}
    @Override public void playPressSound(SoundManager sounds){ConsoleAudio.play("confirm");}
  }

  private ResourceLocation icon(int column,int index) {
    String key=column==0?"world:"+worlds.get(index).getLevelId():"server:"+server(index).ip;
    if(icons.containsKey(key))return icons.get(key);
    try {
      BufferedImage image=null;
      if(column==0) {
        File file=worlds.get(index).getIcon();
        if(file.isFile())image=ImageIO.read(file);
      } else if(server(index).getIconB64()!=null)
        image=ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(server(index).getIconB64())));
      if(image!=null && image.getWidth()==64 && image.getHeight()==64) {
        ResourceLocation texture=mc.getTextureManager().register("legacy_play_icon",new DynamicTexture(NativeImages.fromBufferedImage(image)));
        icons.put(key,texture);return texture;
      }
    } catch(Exception ignored) {}
    return null;
  }

  /** Native Java server-address actions replace platform-only console invitations. */
  private final class JoinOptions extends ConsolePanelScreen {
    JoinOptions() {super(ConsolePlayScreen.this,"Join Game");panelH=154;}
    @Override public void initGui() {
      super.initGui();addRow(0,0,"Add Server");addRow(1,1,"Direct Connection");addRow(2,2,"Refresh");addRow(3,3,"Back");
    }
    @Override protected void actionPerformed(GuiButton button) {
      if(button.id==0 || button.id==1) {
        pendingJoinSelection=button.id==0?servers.size():navigation.selected[2];
        mc.setScreen(new ConsoleServerEditor(ConsolePlayScreen.this,servers,button.id==0?-1:-2));
      } else if(button.id==2) {
        refresh();mc.setScreen(ConsolePlayScreen.this);
      } else back();
    }
  }
}
