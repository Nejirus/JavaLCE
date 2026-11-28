package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import java.io.IOException;
import net.minecraft.client.gui.*;

public abstract class ConsolePanelScreen extends GuiScreen {
  protected final GuiScreen parent;
  protected String title;
  protected int panelX, panelY, panelW = 284, panelH = 194;

  protected ConsolePanelScreen(GuiScreen parent, String title) {
    this.parent = parent;
    this.title = title;
  }

  @Override
  public void initGui() {
    panelW = Math.min(panelW, width - 16);
    panelH = Math.min(panelH, height - 34);
    panelX = (width - panelW) / 2;
    panelY = (height - panelH) / 2;
    buttonList.clear();
  }

  protected void addRow(int id, int row, String label) {
    buttonList.add(
        new ConsoleButton(id, panelX + 18, panelY + 31 + row * 24, panelW - 36, 20, label));
  }

  protected void addToggleRow(int id,int row,String label) {
    addRow(id,row,label);
    ConsoleButton button=(ConsoleButton)buttonList.get(buttonList.size()-1);
    button.allowCheckbox=true;
    button.yPosition+=4;
    button.height=ConsoleOptionLayout.CHECKBOX_HEIGHT;
    if(buttonList.size()>1) {
      GuiButton previous=buttonList.get(buttonList.size()-2);
      if(previous instanceof ConsoleButton && ((ConsoleButton)previous).allowCheckbox)
        button.yPosition=previous.yPosition+ConsoleOptionLayout.CHECKBOX_PITCH;
    }
  }

  protected void shell() {
    if (mc.world == null) ConsoleTheme.background(width, height);
    else drawDefaultBackground();
    ConsoleTheme.panel(panelX, panelY, panelW, panelH);
    ConsoleTheme.centered(title, width / 2, panelY + 13, ConsoleTheme.DARK);
  }

  protected void back() {
    ConsoleAudio.play("back");
    mc.displayGuiScreen(parent);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == 1) back();
    else super.keyTyped(c, key);
  }

  protected String[] footerHints() {
    return new String[] {"cross", "Select", "circle", "Back"};
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    shell();
    super.drawScreen(mx, my, partial);
    ConsoleTheme.footer(width, height, footerHints());
  }
}
