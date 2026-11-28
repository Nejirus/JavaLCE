package dev.legacyconsole.client.ui;

import java.io.IOException;
import net.minecraft.client.gui.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class ConsoleMainMenu extends GuiMainMenu {
  private int top;
  private final LceSplash splash = new LceSplash();

  @Override
  public void initGui() {
    super.initGui();
    buttonList.clear();
    top = Math.round(height * 250f / 720f);
    String[] labels = {"Play Game", "Help & Options", "Exit Game"};
    for (int i = 0; i < labels.length; i++)
      buttonList.add(
          new ConsoleButton(
              i,
              (width - ConsoleOptionLayout.WIDTH) / 2,
              top + i * ConsoleOptionLayout.PITCH,
              ConsoleOptionLayout.WIDTH,
              ConsoleOptionLayout.HEIGHT,
              labels[i]));
    MenuFocus.enter(this, buttonList);
    dev.legacyconsole.client.input.ControllerInput.INSTANCE.prepareMenu();
  }

  @Override
  protected void actionPerformed(GuiButton b) throws IOException {
    if (b.id == 0) mc.displayGuiScreen(new ConsolePlayScreen(this, 0));
    else if (b.id == 1) mc.displayGuiScreen(new ConsoleHelpOptions(this));
    else mc.shutdown();
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_UP || key == Keyboard.KEY_DOWN)
      MenuFocus.move(this, buttonList, key == Keyboard.KEY_UP ? -1 : 1);
    else if (key == Keyboard.KEY_RETURN) {
      GuiButton b = ConsoleMenuLayout.activation(this, buttonList);
      if (b != null) actionPerformed(b);
    }
  }

  @Override
  public void handleMouseInput() throws IOException {
    super.handleMouseInput();
    int wheel = Mouse.getEventDWheel();
    if (wheel != 0) MenuFocus.move(this, buttonList, wheel > 0 ? -1 : 1);
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    ConsoleTheme.background(width, height);
    ConsoleMenuLayout.logo(width, height);
    splash.draw(width, height);
    for (GuiButton b : buttonList) b.drawButton(mc, mx, my);
    String build = "Minecraft 1.11.2 | Legacy Console " + dev.legacyconsole.LegacyConsole.VERSION;
    String copyright = "Copyright Mojang AB";
    ConsoleTheme.text(
        build, width - fontRendererObj.getStringWidth(build) - 6, height - 23, ConsoleTheme.MUTED);
    ConsoleTheme.text(
        copyright,
        width - fontRendererObj.getStringWidth(copyright) - 6,
        height - 12,
        ConsoleTheme.MUTED);
    ConsoleTheme.footer(width, height, "cross", "Select");
  }
}
