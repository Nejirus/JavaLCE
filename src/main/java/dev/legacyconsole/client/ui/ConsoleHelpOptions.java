package dev.legacyconsole.client.ui;

import java.io.IOException;
import net.minecraft.client.gui.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class ConsoleHelpOptions extends ConsolePanelScreen {
  public ConsoleHelpOptions(GuiScreen parent) {
    super(parent, "Help & Options");
    panelW = 260;
    panelH = 184;
  }

  @Override
  public void initGui() {
    super.initGui();
    addRow(3, 0, "Change Skin Parts");
    addRow(0, 1, "How to Play");
    addRow(2, 2, "Settings");
    ConsoleMenuLayout.rows(buttonList, width, height, 225);
    MenuFocus.enter(this, buttonList);
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id == 0) mc.displayGuiScreen(new ConsoleHelpScreen(this));
    else if (b.id == 2) mc.displayGuiScreen(new ConsoleSettingsScreen(this));
    else if (b.id == 3) mc.displayGuiScreen(new ConsoleSkinScreen(this));
    else back();
  }

  @Override
  protected void shell() {
    ConsoleMenuLayout.background(width, height);
    ConsoleMenuLayout.logo(width, height);
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_UP || key == Keyboard.KEY_DOWN)
      MenuFocus.move(this, buttonList, key == Keyboard.KEY_UP ? -1 : 1);
    else if (key == Keyboard.KEY_RETURN) {
      GuiButton b = ConsoleMenuLayout.activation(this, buttonList);
      if (b != null) actionPerformed(b);
    } else super.keyTyped(c, key);
  }

  @Override
  public void handleMouseInput() throws IOException {
    super.handleMouseInput();
    int wheel = Mouse.getEventDWheel();
    if (wheel != 0) MenuFocus.move(this, buttonList, wheel > 0 ? -1 : 1);
  }
}
