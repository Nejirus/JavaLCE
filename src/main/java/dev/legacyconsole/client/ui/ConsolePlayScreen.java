package dev.legacyconsole.client.ui;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.network.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.WorldSummary;
import net.minecraftforge.fml.client.FMLClientHandler;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** PS4 Load/Create/Join scene, reached from Play Game on the title screen. */
public final class ConsolePlayScreen extends ConsolePanelScreen implements ControllerScreen {
  private static final ExecutorService PINGS=Executors.newFixedThreadPool(3,r->{
    Thread thread=new Thread(r,"Legacy server status");thread.setDaemon(true);return thread;
  });
  private final List<WorldSummary> worlds=new ArrayList<>();
  private final List<ServerData> lanServers=new ArrayList<>();
  private final Map<String,ResourceLocation> icons=new HashMap<>();
  private final Ps4PlayNavigation navigation;
  private final ServerPinger pinger=new ServerPinger();
  private ServerList servers;
  private LanServerDetector.LanServerList lanList;
  private LanServerDetector.ThreadLanServerFind lanThread;
  private Ps4MenuArt art;
  private float[] list;
  private int pendingJoinSelection=-1;
  private String error="";

  public ConsolePlayScreen(GuiScreen parent,int previousTab) {
    super(parent,"Play Game");
    FMLClientHandler.instance().setupServerList();
    navigation=new Ps4PlayNavigation(previousTab);
  }

  @Override public void initGui() {
    art=new Ps4MenuArt("LoadCreateJoinMenu",width,height);
    loadData();startLan();syncLanServers();
    navigation.update(worlds.size(),1,servers.countServers()+lanServers.size());
    if(pendingJoinSelection>=0) {
      navigation.tab=2;navigation.select(pendingJoinSelection);pendingJoinSelection=-1;
    }
    rebuild();
  }

  private void loadData() {
    error="";worlds.clear();
    try {
      worlds.addAll(mc.getSaveLoader().getSaveList());Collections.sort(worlds);
    } catch(Exception exception) {
      error="Unable to read world list";LegacyConsole.log.warn(error,exception);
    }
    servers=new ServerList(mc);
  }

  private void startLan() {
    if(lanThread!=null && lanThread.isAlive())return;
    // Child menus stop discovery. Keep its results when restarting on return.
    if(lanList==null)lanList=new LanServerDetector.LanServerList();
    try {
      lanThread=new LanServerDetector.ThreadLanServerFind(lanList);lanThread.start();
    } catch(IOException exception) {LegacyConsole.log.debug("LAN discovery unavailable",exception);}
  }

  private void syncLanServers() {
    if(lanList==null)return;
    synchronized(lanList) {
      lanServers.clear();
      for(LanServerInfo server:lanList.getLanServers())
        lanServers.add(new ServerData(server.getServerMotd(),server.getServerIpPort(),true));
      lanList.setWasNotUpdated();
    }
  }

  private ServerData server(int index) {
    return index<servers.countServers()?servers.getServerData(index):lanServers.get(index-servers.countServers());
  }

  private String rowTitle(int tab,int index) {
    if(tab==0)return worlds.get(index).getDisplayName();
    if(tab==2)return server(index).serverName;
    // This list is for new, tutorial and bundled worlds. Installed packs belong
    // to the world setup screen; no tutorial/bundled saves are shipped yet.
    return "Create New World";
  }

  private void rebuild() {
    String control=new String[]{"LoadGameList","NewGameList","JoinGameGamesList"}[navigation.tab];
    list=art.control(control,50,50);
    // Match the native 30-source-pixel side inset above the first row as well.
    list[1]=art.py(247);
    list[3]=620*art.scale;
    navigation.rows=Math.max(1,(int)(list[3]/(90*art.scale)));
    navigation.update(worlds.size(),1,servers.countServers()+lanServers.size());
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
    if(tab==0)mc.displayGuiScreen(new ConsoleLoadWorld(this,worlds.get(index)));
    else if(tab==2)mc.displayGuiScreen(new ConsoleJoinGame(this,server(index)));
    else mc.displayGuiScreen(new ConsoleCreateWorld(this));
  }

  private void options() {
    int index=navigation.selected[navigation.tab];
    if(navigation.tab==0 && index<worlds.size())
      mc.displayGuiScreen(new ConsoleWorldOptions(this,worlds.get(index)));
    else if(navigation.tab==2 && index<servers.countServers())
      mc.displayGuiScreen(new ConsoleServerOptions(this,servers,index));
    else if(navigation.tab==2)activate(2,index);
  }

  private void refresh() {pinger.clearPendingNetworks();loadData();rebuild();}
  public void connect(ServerData server) {mc.displayGuiScreen(new GuiConnecting(this,mc,server));}
  public void loadWorld(WorldSummary world) {loadWorld(world,()->{});}

  public void loadWorld(WorldSummary world,Runnable beforeLaunch) {
    loadWorldIf(world,()->{beforeLaunch.run();return true;});
  }

  public void loadWorldIf(WorldSummary world,java.util.function.BooleanSupplier beforeLaunch) {
    Runnable launch=()->{
      if(mc.getSaveLoader().canLoadWorld(world.getFileName())) {
        if(beforeLaunch.getAsBoolean())
          FMLClientHandler.instance().tryLoadExistingWorld(new GuiWorldSelection(this),world);
      }
    };
    if(world.askToOpenWorld())mc.displayGuiScreen(new ConsoleConfirmScreen(this,"World Version",
        "This world was saved in "+world.getVersionName()+". Opening it in 1.11.2 may damage the save.",launch));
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
    else if(key==Keyboard.KEY_J)mc.displayGuiScreen(new JoinOptions());
    else super.keyTyped(c,key);
  }

  @Override public void updateScreen() {
    pinger.pingPendingNetworks();
    if(lanList!=null && lanList.getWasUpdated()) {
      syncLanServers();rebuild();
    }
    for(int i=0;i<servers.countServers();i++) {
      ServerData server=servers.getServerData(i);
      if(!server.pinged) {
        server.pinged=true;server.pingToServer=-2;server.serverMOTD="Connecting…";
        PINGS.submit(()->{
          try {pinger.ping(server);}catch(Exception exception) {
            server.pingToServer=-1;server.serverMOTD="Unable to connect";
          }
        });
      }
    }
  }

  @Override public void onGuiClosed() {
    pinger.clearPendingNetworks();
    if(lanThread!=null) {lanThread.interrupt();lanThread=null;}
    for(ResourceLocation texture:icons.values())mc.getTextureManager().deleteTexture(texture);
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
    if(button==PadState.TRIANGLE && navigation.tab==2){mc.displayGuiScreen(new JoinOptions());return true;}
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
      ResourceLocation texture=column==1?null:icon(column,index);
      if(column==1) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(r[0]+15*art.scale,r[1]+13*art.scale,0);
        GlStateManager.scale(4*art.scale,4*art.scale,1);
        ConsoleTheme.item(new net.minecraft.item.ItemStack(net.minecraft.init.Blocks.GRASS),0,0);
        GlStateManager.popMatrix();
      } else if(texture!=null)mc.getTextureManager().bindTexture(texture);
      else mc.getTextureManager().bindTexture(new ResourceLocation("textures/misc/unknown_server.png"));
      if(column!=1) {
        GlStateManager.color(1,1,1,1);
        GlStateManager.pushMatrix();GlStateManager.translate(r[0]+15*art.scale,r[1]+13*art.scale,0);
        GlStateManager.scale(64*art.scale,64*art.scale,1);drawModalRectWithCustomSizedTexture(0,0,0,0,1,1,1,1);GlStateManager.popMatrix();
      }
      GlStateManager.pushMatrix();GlStateManager.translate(r[0]+95*art.scale,
          r[1]+(90-mc.fontRendererObj.FONT_HEIGHT*3)/2*art.scale,0);
      GlStateManager.scale(3*art.scale,3*art.scale,1);
      ConsoleTheme.rawText(ConsoleTheme.fit(rowTitle(column,index),(int)((r[2]-110*art.scale)/(3*art.scale))),0,0,
          ConsolePackPalette.color(focus?"FJ_Label_Selected":"FJ_Label",focus?0xffffff00:ConsoleTheme.TEXT));
      GlStateManager.popMatrix();
    }
    @Override public boolean mousePressed(Minecraft game,int x,int y){return enabled&&visible&&ConsoleTheme.buttonHover(this,x,y);}
    @Override public void playPressSound(SoundHandler sounds){ConsoleAudio.play("confirm");}
  }

  private ResourceLocation icon(int column,int index) {
    String key=column==0?"world:"+worlds.get(index).getFileName():"server:"+server(index).serverIP;
    if(icons.containsKey(key))return icons.get(key);
    try {
      BufferedImage image=null;
      if(column==0) {
        File file=mc.getSaveLoader().getFile(worlds.get(index).getFileName(),"icon.png");
        if(file.isFile())image=ImageIO.read(file);
      } else if(server(index).getBase64EncodedIconData()!=null)
        image=ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(server(index).getBase64EncodedIconData())));
      if(image!=null && image.getWidth()==64 && image.getHeight()==64) {
        ResourceLocation texture=mc.getTextureManager().getDynamicTextureLocation("legacy_play_icon",new DynamicTexture(image));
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
        pendingJoinSelection=button.id==0?servers.countServers():navigation.selected[2];
        mc.displayGuiScreen(new ConsoleServerEditor(ConsolePlayScreen.this,servers,button.id==0?-1:-2));
      } else if(button.id==2) {
        refresh();mc.displayGuiScreen(ConsolePlayScreen.this);
      } else back();
    }
  }
}
