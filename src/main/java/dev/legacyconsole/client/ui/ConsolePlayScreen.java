package dev.legacyconsole.client.ui;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.*;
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

/** LCE LoadOrJoinMenu: Create/saves on the left, available games on the right. */
public final class ConsolePlayScreen extends ConsolePanelScreen implements ControllerScreen {
  private static final ExecutorService PINGS=Executors.newFixedThreadPool(3,r->{
    Thread thread=new Thread(r,"Legacy server status");thread.setDaemon(true);return thread;
  });
  private final List<WorldSummary> worlds=new ArrayList<>();
  private final List<ServerData> lanServers=new ArrayList<>();
  private final Map<String,ResourceLocation> icons=new HashMap<>();
  private final LcePlayNavigation navigation;
  private final ServerPinger pinger=new ServerPinger();
  private ServerList servers;
  private LanServerDetector.LanServerList lanList;
  private LanServerDetector.ThreadLanServerFind lanThread;
  private LcePlayLayout layout;
  private boolean entered,switched;
  private int lastColumn,pendingJoinSelection=-1;
  private long fadeStarted;
  private String error="";

  public ConsolePlayScreen(GuiScreen parent,int previousTab) {
    super(parent,"Play Game");
    FMLClientHandler.instance().setupServerList();
    navigation=new LcePlayNavigation(5,previousTab==2?1:0);
  }

  @Override public void initGui() {
    layout=new LcePlayLayout(width,height,mc.displayHeight);
    loadData();startLan();syncLanServers();
    navigation.update(worlds.size(),servers.countServers()+lanServers.size());
    if(pendingJoinSelection>=0) {
      navigation.select(1,pendingJoinSelection);pendingJoinSelection=-1;
    }
    if(!entered) {
      lastColumn=navigation.column;fadeStarted=System.nanoTime();entered=true;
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

  private String rowTitle(int column,int index) {
    return column==0?(index==0?LcePlayLayout.label("IDS_CREATE_NEW_WORLD"):worlds.get(index-1).getDisplayName())
        :server(index).serverName;
  }

  private void rebuild() {
    navigation.update(worlds.size(),servers.countServers()+lanServers.size());
    buttonList.clear();
    for(int c=0;c<2;c++)for(int i=navigation.first[c];i<Math.min(navigation.count[c],navigation.first[c]+layout.rows);i++)
      buttonList.add(layout.place(new EntryButton(c,i),c,i-navigation.first[c]));
    if(lastColumn!=navigation.column) {
      lastColumn=navigation.column;fadeStarted=System.nanoTime();switched=true;
    }
    MenuFocus.set(this,navigation.id());
  }

  private void moved(boolean changed) {
    rebuild();ControllerMenus.focus(this,navigation.id());
    if(changed)ConsoleAudio.play("focus");
  }

  private void activate(int column,int index) {
    if(index<0 || index>=navigation.count[column])return;
    navigation.select(column,index);
    if(column==0)mc.displayGuiScreen(index==0?new ConsoleCreateWorld(this):new ConsoleLoadWorld(this,worlds.get(index-1)));
    else mc.displayGuiScreen(new ConsoleJoinGame(this,server(index)));
  }

  private void options() {
    int index=navigation.selected[navigation.column];
    if(navigation.column==0) {
      if(index>0)mc.displayGuiScreen(new ConsoleWorldOptions(this,worlds.get(index-1)));
    } else if(index<servers.countServers())
      mc.displayGuiScreen(new ConsoleServerOptions(this,servers,index));
    else activate(1,index);
  }

  private void refresh() {pinger.clearPendingNetworks();loadData();rebuild();}
  public void connect(ServerData server) {mc.displayGuiScreen(new GuiConnecting(this,mc,server));}
  public void loadWorld(WorldSummary world) {loadWorld(world,()->{});}

  public void loadWorld(WorldSummary world,Runnable beforeLaunch) {
    Runnable launch=()->{
      if(mc.getSaveLoader().canLoadWorld(world.getFileName())) {
        beforeLaunch.run();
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

  @Override protected void mouseClicked(int x,int y,int button) throws IOException {
    for(GuiButton row:buttonList)if(ConsoleTheme.buttonHover(row,x,y)) {
      EntryButton entry=(EntryButton)row;
      navigation.select(entry.column,entry.index);MenuFocus.set(this,navigation.id());
      if(button==1) {options();return;}
    }
    super.mouseClicked(x,y,button);
  }

  @Override public void handleMouseInput() throws IOException {
    super.handleMouseInput();int wheel=Mouse.getEventDWheel();
    if(wheel!=0)moved(navigation.move(wheel>0?-1:1));
  }

  @Override protected void keyTyped(char c,int key) throws IOException {
    if(key==Keyboard.KEY_UP || key==Keyboard.KEY_DOWN)moved(navigation.move(key==Keyboard.KEY_UP?-1:1));
    else if(key==Keyboard.KEY_LEFT || key==Keyboard.KEY_RIGHT || key==Keyboard.KEY_TAB)moved(navigation.switchColumn());
    else if(key==Keyboard.KEY_PRIOR || key==Keyboard.KEY_NEXT)moved(navigation.page(key==Keyboard.KEY_PRIOR?-1:1));
    else if(key==Keyboard.KEY_RETURN)activate(navigation.column,navigation.selected[navigation.column]);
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

  private void label(String text,float x,float y,int color) {
    GlStateManager.pushMatrix();GlStateManager.translate(x,y,0);GlStateManager.scale(layout.scale,layout.scale,1);
    fontRendererObj.drawString(text,0,0,color,false);GlStateManager.popMatrix();
  }

  @Override public void drawScreen(int mx,int my,float partial) {
    ConsoleTheme.background(width,height);ConsoleMenuLayout.logo(width,height);
    // Unnamed depth-one FJ_Panel9Grid from LoadOrJoinMenu720/1080.
    // Recess fades composite against this opaque frame, as in the original scene.
    float[] backing=layout.background;
    LceWidgets.panel("panel",backing[0],backing[1],backing[2],backing[3]);
    if(!ControllerCursor.active())for(GuiButton button:buttonList)if(ConsoleTheme.buttonHover(button,mx,my)) {
      EntryButton entry=(EntryButton)button;
      if(navigation.select(entry.column,entry.index))moved(false);
      break;
    }
    long elapsed=System.nanoTime()-fadeStarted;
    for(int c=0;c<2;c++) {
      float[] r=layout.panels[c];
      float alpha=c==navigation.column?layout.alpha(true,elapsed):(switched?layout.alpha(false,elapsed):.5f);
      LceWidgets.panel("recess",r[0],r[1],r[2],r[3],alpha);
      float[] title=layout.titles[c];
      label(LcePlayLayout.label(c==0?"IDS_START_GAME":"IDS_JOIN_GAME"),title[0],title[1],ConsoleTheme.DARK);
    }
    for(GuiButton button:buttonList)button.drawButton(mc,mx,my);
    if(navigation.count[1]==0) {
      String text=LcePlayLayout.label("IDS_NO_GAMES_FOUND");
      label(text,layout.lists[1][0]+(layout.lists[1][2]-fontRendererObj.getStringWidth(text)*layout.scale)/2,
          layout.noGames[1],ConsoleTheme.DARK);
    }
    if(!error.isEmpty())label(ConsoleTheme.fit(error,200),layout.lists[0][0],layout.lists[0][1]+layout.rowHeight,0xffb03030);
    for(int c=0;c<2;c++) {
      float right=layout.lists[c][0]+layout.lists[c][2];
      float y=layout.lists[c][1]+layout.rows*layout.rowHeight+3*layout.scale;
      if(navigation.first[c]>0)ConsoleTheme.spriteAt(layout.image("scroll_up"),right-32*layout.scale,y,16*layout.scale,11*layout.scale);
      if(navigation.first[c]+layout.rows<navigation.count[c])ConsoleTheme.spriteAt(layout.image("scroll_down"),right-16*layout.scale,y,16*layout.scale,11*layout.scale);
    }
    List<String> hints=new ArrayList<>(Arrays.asList("cross","Select","circle","Back"));
    if(navigation.column==1 || navigation.selected[0]>0)Collections.addAll(hints,"square","Options");
    Collections.addAll(hints,"triangle","Join Options");
    ConsoleTheme.footer(width,height,hints.toArray(new String[0]));
  }

  @Override public void controllerOpened() {rebuild();ControllerMenus.focus(this,navigation.id());}
  @Override public boolean controllerDirection(int direction) {
    moved(direction==PadState.UP || direction==PadState.DOWN
        ?navigation.move(direction==PadState.UP?-1:1):navigation.switchColumn());return true;
  }
  @Override public boolean controllerButton(int button) {
    if(button==PadState.CROSS) {activate(navigation.column,navigation.selected[navigation.column]);return true;}
    if(button==PadState.SQUARE || button==PadState.R1) {options();return true;}
    if(button==PadState.TRIANGLE) {mc.displayGuiScreen(new JoinOptions());return true;}
    if(button==PadState.L2 || button==PadState.R2) {moved(navigation.page(button==PadState.L2?-1:1));return true;}
    return button==PadState.L1;
  }

  private final class EntryButton extends GuiButton {
    final int column,index;
    EntryButton(int column,int index) {
      super(LcePlayNavigation.id(column,index),0,0,200,30,rowTitle(column,index));
      this.column=column;this.index=index;
    }
    @Override public void drawButton(net.minecraft.client.Minecraft game,int mx,int my) {
      hovered=ConsoleTheme.buttonHover(this,mx,my);
      boolean focus=ControllerCursor.active()?navigation.column==column && navigation.selected[column]==index:hovered;
      float[] r=LceWidgets.bounds(this);
      // Both states use the source's 60/90-pixel list-button art, including its bevel.
      if(focus)ConsoleTheme.spriteAt(LceWidgets.path("list_button_selected"),r[0],r[1],r[2],r[3]);
      else ConsoleTheme.spriteAt(layout.image("list_button"),r[0],r[1],r[2],r[3]);
      ResourceLocation icon=icon(column,index);
      if(icon!=null) {
        game.getTextureManager().bindTexture(icon);GlStateManager.color(1,1,1,1);
        GlStateManager.pushMatrix();GlStateManager.translate(r[0]+layout.iconX(column),r[1]+layout.iconY(),0);
        GlStateManager.scale(layout.iconSize,layout.iconSize,1);
        drawModalRectWithCustomSizedTexture(0,0,0,0,1,1,1,1);GlStateManager.popMatrix();
      } else if(column==1)ConsoleTheme.spriteAt("lce/widgets/default_pack_icon",r[0]+layout.iconX(column),r[1]+layout.iconY(),layout.iconSize,layout.iconSize);
      float textX=layout.textX(column);
      label(ConsoleTheme.fit(rowTitle(column,index),(int)((r[2]-textX)/layout.scale)-4),r[0]+textX,
          r[1]+(r[3]-fontRendererObj.FONT_HEIGHT*layout.scale)/2,focus?0xffffff00:ConsoleTheme.TEXT);
    }
    @Override public boolean mousePressed(net.minecraft.client.Minecraft game,int x,int y) {
      return enabled && visible && ConsoleTheme.buttonHover(this,x,y);
    }
    @Override public void playPressSound(net.minecraft.client.audio.SoundHandler sounds) {ConsoleAudio.play("confirm");}
  }

  private ResourceLocation icon(int column,int index) {
    if(column==0 && index==0)return null; // Source AddDefaultButtons passes an empty texture name.
    String key=column==0?"world:"+worlds.get(index-1).getFileName():"server:"+server(index).serverIP;
    if(icons.containsKey(key))return icons.get(key);
    try {
      BufferedImage image=null;
      if(column==0) {
        File file=mc.getSaveLoader().getFile(worlds.get(index-1).getFileName(),"icon.png");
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
        pendingJoinSelection=button.id==0?servers.countServers():navigation.selected[1];
        mc.displayGuiScreen(new ConsoleServerEditor(ConsolePlayScreen.this,servers,button.id==0?-1:-2));
      } else if(button.id==2) {
        refresh();mc.displayGuiScreen(ConsolePlayScreen.this);
      } else back();
    }
  }
}
