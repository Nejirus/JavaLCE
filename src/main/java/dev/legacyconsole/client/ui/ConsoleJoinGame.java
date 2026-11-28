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

  public ConsoleJoinGame(ConsolePlayScreen play, ServerData server) {
    super(play, "Join Game");
    this.play = play;
    this.server = server;
    panelW = 225;
    panelH = 177;
  }

  @Override
  public void initGui() {
    super.initGui();
    panelH = Math.min(177, height - 74);
    panelW = 225;
    panelX = (width - 409) / 2;
    panelY = (height - panelH) / 2 + Math.min(34, Math.max(0, (height - panelH) / 2 - 17));
    buttonList.add(new ConsoleButton(0, (width - 225) / 2, panelY - 25, 225, 20, "Join Game"));
    buttonList.add(new ConsoleButton(1, panelX + 8, panelY + panelH - 26, panelW - 16, 20, "Back"));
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
    ConsoleTheme.sprite(
        "gui/sprites/tiles/pointer_panel", panelX + panelW - 2, panelY + 5, 186, panelH - 10);
    ConsoleTheme.panel(panelX, panelY, panelW, panelH);
    ConsoleTheme.recess(panelX + 7, panelY + 9, panelW - 14, panelH - 42);
    int side = panelX + panelW + 5;
    ConsoleTheme.text(
        ConsoleTheme.fit(server.serverName, 170), side, panelY + 13, ConsoleTheme.TEXT);
    List<String> motd =
        fontRendererObj.listFormattedStringToWidth(
            server.serverMOTD == null ? "Connecting..." : server.serverMOTD, 169);
    for (int i = 0; i < Math.min((panelH - 87) / 10, motd.size()); i++)
      ConsoleTheme.text(motd.get(i), side, panelY + 32 + i * 10, ConsoleTheme.TEXT);
    ConsoleTheme.text(
        "Version: " + server.gameVersion, side, panelY + panelH - 43, ConsoleTheme.TEXT);
    ConsoleTheme.text(
        "Latency: " + (server.pingToServer < 0 ? "..." : server.pingToServer + " ms"),
        side,
        panelY + panelH - 31,
        ConsoleTheme.TEXT);
    ConsoleTheme.text(
        "Players: " + (server.populationInfo == null ? "..." : server.populationInfo),
        side,
        panelY + panelH - 19,
        ConsoleTheme.TEXT);
    String names = server.playerList;
    String[] players = names == null || names.isEmpty() ? new String[0] : names.split("\n");
    int rows = Math.max(1, (panelH - 48) / 30);
    playerOffset = Math.max(0, Math.min(playerOffset, Math.max(0, players.length - rows)));
    if (players.length == 0)
      fontRendererObj.drawSplitString(
          server.populationInfo != null
                  && net.minecraft.util.text.TextFormatting.getTextWithoutFormattingCodes(
                          server.populationInfo)
                      .startsWith("0/")
              ? "No players online"
              : "Player list not provided",
          panelX + 15,
          panelY + 21,
          panelW - 30,
          ConsoleTheme.DARK);
    else
      for (int i = 0; i < rows && playerOffset + i < players.length; i++) {
        ConsoleButton player =
            new ConsoleButton(
                100 + i,
                panelX + 8,
                panelY + 15 + i * 30,
                panelW - 16,
                30,
                players[playerOffset + i]);
        player.drawButton(mc, mx, my);
      }
    if (players.length > rows) {
      ConsoleTheme.sprite("gui/sprites/widget/scroll_up", panelX + panelW - 11, panelY + 10, 7, 5);
      ConsoleTheme.sprite(
          "gui/sprites/widget/scroll_down", panelX + panelW - 11, panelY + panelH - 42, 7, 5);
    }
    for (GuiButton button : buttonList) button.drawButton(mc, mx, my);
    ConsoleTheme.footer(width, height, "cross", "Join / Select", "circle", "Back");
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
