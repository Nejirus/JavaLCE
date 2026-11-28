package dev.legacyconsole.client.ui;

import net.minecraft.client.gui.*;
import net.minecraft.util.text.*;
import net.minecraft.world.GameType;

public final class ConsoleHostOptions extends ConsolePanelScreen {
  private int mode;
  private boolean cheats;

  public ConsoleHostOptions(GuiScreen parent) {
    super(parent, "Host Options");
    panelH = 164;
  }

  @Override
  public void initGui() {
    super.initGui();
    boolean locked = dev.legacyconsole.world.WorldPolicy.locked(mc.getIntegratedServer());
    if (locked) {
      mode = 0;
      cheats = false;
    }
    addRow(0, 0, "Game Mode: " + GameType.getByID(mode).getName());
    addToggleRow(1, 1, "Allow Cheats: " + (cheats ? "On" : "Off"));
    addRow(2, 2, "Open to LAN");
    addRow(3, 3, "Back");
    ConsoleMenuLayout.rows(buttonList, width, height, ConsoleOptionLayout.WIDTH);
    if (locked) {
      buttonList.get(0).enabled = false;
      buttonList.get(1).enabled = false;
      buttonList.get(1).displayString = "Host Privileges: Off (Locked)";
    }
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    boolean locked = dev.legacyconsole.world.WorldPolicy.locked(mc.getIntegratedServer());
    if (locked) {
      mode = 0;
      cheats = false;
      if (b.id == 0 || b.id == 1) return;
    }
    if (b.id == 0) {
      mode = (mode + 1) % 4;
      initGui();
    } else if (b.id == 1) {
      cheats = !cheats;
      initGui();
    } else if (b.id == 2) {
      String port = mc.getIntegratedServer().shareToLAN(GameType.getByID(mode), cheats);
      mc.displayGuiScreen(null);
      mc.ingameGUI
          .getChatGUI()
          .printChatMessage(
              new TextComponentTranslation(
                  port == null ? "commands.publish.failed" : "commands.publish.started", port));
    } else back();
  }
}
