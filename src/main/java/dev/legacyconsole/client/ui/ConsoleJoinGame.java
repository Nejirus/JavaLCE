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
/** UIScene_JoinMenu's game-details/player-list layout, populated by Java's real server status. */
public final class ConsoleJoinGame extends ConsolePanelScreen
    implements dev.legacyconsole.client.input.ControllerScreen {
  private final ConsolePlayScreen play;
  private final ServerData server;
  private final ServerStatusPinger pinger = new ServerStatusPinger();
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
                  pinger.pingServer(server,()->{});
                } catch (Exception e) {
                  server.ping = -1;
                  server.motd = new TextComponent("Unable to connect");
                }
              },
              "Console game details");
      worker.setDaemon(true);
      worker.start();
    }
  }

  @Override
  public void updateScreen() {
    pinger.tick();
  }

  @Override
  public void onGuiClosed() {
    pinger.removeAll();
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
    art.label(server.name, 1047, 399, 480, "FJ_Label_White", ConsoleTheme.TEXT);
    List<String> motd = fontRendererObj.listFormattedStringToWidth(
        server.motd == null ? "Connecting..." : server.motd.getString(), 160);
    for (int i = 0; i < Math.min(8, motd.size()); i++)
      art.label(motd.get(i), 1047, 453 + i * 30, 480, "FJ_Label_White", ConsoleTheme.TEXT);
    art.label(ServerStatusText.label("Version",server.version), 1047, 747, 480, "FJ_Label_White", ConsoleTheme.TEXT);
    art.label("Latency: " + (server.ping < 0 ? "..." : server.ping + " ms"),
        1047, 783, 480, "FJ_Label_White", ConsoleTheme.TEXT);
    art.label(ServerStatusText.label("Players",server.status),
        1047, 819, 480, "FJ_Label_White", ConsoleTheme.TEXT);
    String[] players = players();
    playerOffset = Math.max(0, Math.min(playerOffset, Math.max(0, players.length - PLAYER_ROWS)));
    if (players.length == 0) {
      String empty = server.status != null
          && ChatFormatting.stripFormatting(server.status.getString()).startsWith("0/")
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
    String names=server.playerList==null?null:String.join("\n",server.playerList.stream().map(Component::getString).toList());
    return names == null || names.isEmpty() ? new String[0] : names.split("\\n");
  }

  @Override
  public void handleMouseInput() throws java.io.IOException {
    super.handleMouseInput();
    int wheel = dev.legacyconsole.port.Mouse.getEventDWheel();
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
