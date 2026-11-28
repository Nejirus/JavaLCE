package dev.legacyconsole.client.ui;

import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.*;

public final class ConsoleServerOptions extends ConsolePanelScreen {
  private final ConsolePlayScreen play;
  private final ServerList servers;
  private final int index;

  public ConsoleServerOptions(ConsolePlayScreen play, ServerList servers, int index) {
    super(play, servers.getServerData(index).serverName);
    this.play = play;
    this.servers = servers;
    this.index = index;
    panelH = 162;
  }

  @Override
  public void initGui() {
    super.initGui();
    addRow(0, 0, "Join Server");
    addRow(1, 1, "Edit Server");
    addRow(2, 2, "Delete Server");
    addRow(3, 3, "Back");
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id == 0) play.connect(servers.getServerData(index));
    else if (b.id == 1) mc.displayGuiScreen(new ConsoleServerEditor(play, servers, index));
    else if (b.id == 2)
      mc.displayGuiScreen(
          new ConsoleConfirmScreen(
              this,
              "Delete Server",
              "Remove this server from your list?",
              () -> {
                servers.removeServerData(index);
                servers.saveServerList();
                mc.displayGuiScreen(play);
              }));
    else back();
  }
}
