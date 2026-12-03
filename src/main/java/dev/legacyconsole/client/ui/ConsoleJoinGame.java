package dev.legacyconsole.client.ui;

import java.util.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.ServerPinger;

/** UIScene_JoinMenu's game-details/player-list layout, populated by Java's real server status. */
public final class ConsoleJoinGame extends ConsolePanelScreen
    implements dev.legacyconsole.client.input.ControllerScreen {
  private final ConsolePlayScreen play;
  private final ServerData server;
  private final ServerPinger pinger = new ServerPinger();
  private boolean started;
  private int playerOffset;
  private Ps4MenuArt art;
  private static final int PLAYER_ROWS = 5;

  public ConsoleJoinGame(ConsolePlayScreen play, ServerData server) {
    super(play, "Join Game");
    this.play = play;
    this.server = server;

  }

  @Override
  public void initGui() {
    super.initGui();
    LceGlyphLayout.Family glyphs=ConsoleTheme.glyphFamily();
    float footerTop=glyphs.originY(height)+Math.min(glyphs.glyph("cross").bounds[2],
        glyphs.glyph("circle").bounds[2])/glyphs.units;
    art = new Ps4MenuArt("JoinMenu", width, height,
        dev.legacyconsole.client.ClientConfig.consoleUiSize,
        footerTop-30*Math.min(width/1920f,height/1080f));
    ConsoleButton join=art.place(new ConsoleButton(0, 0, 0, 0, 0, "Join Game"), "JoinGame", 600, 60);
    join.textScale=3*art.scale;
    buttonList.add(join);
    if (!started) {
      started = true;
      Thread worker =
          new Thread(
              () -> {
                try {
                  pinger.ping(server);
                } catch (Exception e) {
                  server.pingToServer = -1;
                  server.serverMOTD = "Unable to connect";
                }
              },
              "Console game details");
      worker.setDaemon(true);
      worker.start();
    }
  }

  @Override
  public void updateScreen() {
    pinger.pingPendingNetworks();
  }

  @Override
  public void onGuiClosed() {
    pinger.clearPendingNetworks();
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id == 0) play.connect(server);
    else back();
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    ConsoleTheme.background(width, height);
    art.background();
    art.group("GamePlayersBackground");
    // GameInfo is the native white HTML label beside FJ_PointerTextPanel.
    // A Java status ping cannot supply the PS4 host-option bitfield, so retain
    // the actual server's name, MOTD, version, latency and population here.
    art.label(server.serverName, 1047, 399, 480, "FJ_Label_White", ConsoleTheme.TEXT);
    List<String> motd = fontRendererObj.listFormattedStringToWidth(
        server.serverMOTD == null ? "Connecting..." : server.serverMOTD, 160);
    for (int i = 0; i < Math.min(8, motd.size()); i++)
      art.label(motd.get(i), 1047, 453 + i * 30, 480, "FJ_Label_White", ConsoleTheme.TEXT);
    art.label("Version: " + server.gameVersion, 1047, 747, 480, "FJ_Label_White", ConsoleTheme.TEXT);
    art.label("Latency: " + (server.pingToServer < 0 ? "..." : server.pingToServer + " ms"),
        1047, 783, 480, "FJ_Label_White", ConsoleTheme.TEXT);
    art.label("Players: " + (server.populationInfo == null ? "..." : server.populationInfo),
        1047, 819, 480, "FJ_Label_White", ConsoleTheme.TEXT);
    String[] players = players();
    playerOffset = Math.max(0, Math.min(playerOffset, Math.max(0, players.length - PLAYER_ROWS)));
    if (players.length == 0) {
      String empty = server.populationInfo != null
          && net.minecraft.util.text.TextFormatting.getTextWithoutFormattingCodes(server.populationInfo).startsWith("0/")
          ? "No players online" : "Player list not provided";
      art.label(empty, 394, 406, 600, "FJ_Label_Black", ConsoleTheme.DARK);
    } else {
      float[] r = art.control("GamePlayers", 50, 50);
      for (int i = 0; i < PLAYER_ROWS && playerOffset + i < players.length; i++) {
        // The source normal ListButton is 600x90, centered in the 630x480 list.
        // Its unused bottom strip contains the original 48x33 scroll arrows.
        float[] row = {r[0]+15*art.scale, r[1]+i*90*art.scale, 600*art.scale, 90*art.scale};
        art.listButton(row, false);
        art.centeredLabel(players[playerOffset + i], 394, 376 + i * 90, 600, 90,
            "FJ_Label_Black", ConsoleTheme.DARK);
      }
    }
    float[] list=art.control("GamePlayers",50,50);
    if (playerOffset > 0) scrollArrow(list,true);
    if (playerOffset + PLAYER_ROWS < players.length) scrollArrow(list,false);
    for (GuiButton button : buttonList) button.drawButton(mc, mx, my);
    ConsoleTheme.footer(width, height, "cross", "Select", "circle", "Back");
  }

  private void scrollArrow(float[] list,boolean up) {
    float[] r=Ps4PlayNavigation.arrowBounds(list,art.scale,up);
    Ps4MenuArt.widgetAt("skinHDGraphics:"+(up?"scrollUp":"scrollDown"),r[0],r[1],r[2],r[3]);
  }

  private String[] players() {
    String names = server.playerList;
    return names == null || names.isEmpty() ? new String[0] : names.split("\\n");
  }

  @Override
  public void handleMouseInput() throws java.io.IOException {
    super.handleMouseInput();
    int wheel = org.lwjgl.input.Mouse.getEventDWheel();
    if (wheel != 0) playerOffset += wheel > 0 ? -1 : 1;
  }

  @Override
  public boolean controllerDirection(int d) {
    return false;
  }

  @Override
  public boolean controllerButton(int b) {
    if (b == dev.legacyconsole.client.input.PadState.L2
        || b == dev.legacyconsole.client.input.PadState.R2) {
      playerOffset += b == dev.legacyconsole.client.input.PadState.L2 ? -1 : 1;
      return true;
    }
    return false;
  }
}
