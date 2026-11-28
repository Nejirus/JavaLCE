package dev.legacyconsole.client.ui;

import net.minecraft.client.gui.*;
import net.minecraft.world.storage.*;

public final class ConsoleWorldOptions extends ConsolePanelScreen {
  private final ConsolePlayScreen play;
  private WorldSummary world;

  public ConsoleWorldOptions(ConsolePlayScreen play, WorldSummary world) {
    super(play, "Save Options");
    this.play = play;
    this.world = world;
    panelH = 188;
  }

  @Override
  public void initGui() {
    super.initGui();
    addRow(1, 0, "Rename World");
    addRow(2, 1, "Recreate World");
    addRow(3, 2, "Delete World");
    addRow(4, 3, "Back");
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id == 0) play.loadWorld(world);
    else if (b.id == 1)
      mc.displayGuiScreen(
          new ConsoleKeyboard(
              this,
              "Rename World",
              world.getDisplayName(),
              value -> {
                if (!value.trim().isEmpty()) {
                  mc.getSaveLoader().renameWorld(world.getFileName(), value.trim());
                  WorldInfo info = mc.getSaveLoader().getWorldInfo(world.getFileName());
                  if (info != null)
                    world =
                        new WorldSummary(
                            info,
                            world.getFileName(),
                            value.trim(),
                            world.getSizeOnDisk(),
                            world.requiresConversion());
                }
              }));
    else if (b.id == 2) {
      WorldInfo info = mc.getSaveLoader().getWorldInfo(world.getFileName());
      if (info != null) {
        ConsoleCreateWorld create = new ConsoleCreateWorld(play);
        create.recreateFromExistingWorld(info);
        mc.displayGuiScreen(create);
      }
    } else if (b.id == 3)
      mc.displayGuiScreen(
          new ConsoleConfirmScreen(
              this,
              "Delete World",
              "Delete '" + world.getDisplayName() + "'? This cannot be undone.",
              () -> {
                mc.getSaveLoader().flushCache();
                mc.getSaveLoader().deleteWorldDirectory(world.getFileName());
                mc.displayGuiScreen(play);
              }));
    else back();
  }
}
