package dev.legacyconsole.client.ui;

import net.minecraft.client.gui.*;

public final class ConsoleConfirmScreen extends ConsolePanelScreen {
  private final String message;
  private final Runnable confirmed;

  public ConsoleConfirmScreen(GuiScreen parent, String title, String message, Runnable confirmed) {
    super(parent, title);
    this.message = message;
    this.confirmed = confirmed;
    panelH = 152;
  }

  @Override
  public void initGui() {
    boolean setting = parent instanceof ConsoleSettingsScreen;
    if (setting) panelW = ConsoleOptionLayout.WIDTH + 16;
    super.initGui();
    int inset = setting ? 8 : 18;
    buttonList.add(
        new ConsoleButton(0, panelX + inset, panelY + 94, panelW - inset * 2, 20, "Cancel"));
    buttonList.add(
        new ConsoleButton(
            1, panelX + inset, panelY + (setting ? 119 : 118), panelW - inset * 2, 20, "Confirm"));
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id == 1) confirmed.run();
    else back();
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    super.drawScreen(mx, my, partial);
    fontRendererObj.drawSplitString(
        message, panelX + 18, panelY + 36, panelW - 36, ConsolePackPalette.confirmationText());
  }
}
