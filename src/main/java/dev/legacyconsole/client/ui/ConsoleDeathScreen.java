package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.input.*;
import java.io.IOException;
import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.ITextComponent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** UIScene_DeathMenu / DeathMenu720 over native respawn and hardcore handling. */
public final class ConsoleDeathScreen extends GuiGameOver implements ControllerScreen {
  private int fadeTicks;
  private boolean focused;

  public ConsoleDeathScreen(ITextComponent cause) {
    super(cause);
  }

  @Override
  public void initGui() {
    super.initGui();
    focused = false;
    fadeTicks = Math.max(fadeTicks, mc.player.deathTime);
    boolean hardcore = mc.world.getWorldInfo().isHardcoreModeEnabled();
    buttonList.clear();
    buttonList.add(
        new ConsoleButton(
            0,
            width / 2 - 100,
            Math.round(height * 400f / 720f),
            200,
            20,
            I18n.format(hardcore ? "deathScreen.spectate" : "deathScreen.respawn")));
    buttonList.add(
        new ConsoleButton(
            1, width / 2 - 100, Math.round(height * 450f / 720f), 200, 20, "Exit Game"));
    for (GuiButton b : buttonList) b.enabled = false;
    MenuFocus.enter(this, buttonList);
  }

  @Override
  public void updateScreen() {
    super.updateScreen(); // Retain Java's initial respawn-button delay.
    fadeTicks = Math.min(21, fadeTicks + 1);
    if (!focused && !buttonList.isEmpty() && buttonList.get(0).enabled) {
      focused = true;
      MenuFocus.enter(this, buttonList);
      ControllerMenus.focus(this, 0);
    }
  }

  @Override
  protected void actionPerformed(GuiButton button) throws IOException {
    if (!button.enabled) return;
    if (button.id == 0) super.actionPerformed(button);
    else if (button.id == 1)
      mc.displayGuiScreen(
          new ConsoleConfirmScreen(
              this,
              "Exit Game",
              mc.isSingleplayer()
                  ? "Save and exit to the main menu?"
                  : "Disconnect from this server?",
              () -> {
                if (mc.world != null) mc.world.sendQuittingDisconnectingPacket();
                mc.loadWorld((WorldClient) null);
                mc.displayGuiScreen(new GuiMainMenu());
              }));
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    // Gui.cpp: DEATHFADE_DURATION=21, alpha 220, RGB 0x200000.
    int alpha = (int) (220 * Math.min(1, (fadeTicks + partial) / 21f));
    drawRect(0, 0, width, height, alpha << 24 | 0x200000);
    GlStateManager.pushMatrix();
    GlStateManager.scale(2, 2, 1);
    int titleY = Math.round(height * 206f / 720f) / 2;
    // DeathMenu720 uses FJ_Label_OutlineTitle.
    for (int dy = -1; dy <= 1; dy++)
      for (int dx = -1; dx <= 1; dx++)
        if (dx != 0 || dy != 0)
          ConsoleTheme.centered("You Died!", width / 4 + dx, titleY + dy, 0xff000000);
    ConsoleTheme.centered("You Died!", width / 4, titleY, ConsoleTheme.TEXT);
    GlStateManager.popMatrix();
    for (GuiButton b : buttonList) b.drawButton(mc, mx, my);
    ConsoleTheme.footer(width, height, "cross", "Select");
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    if (key == Keyboard.KEY_UP || key == Keyboard.KEY_DOWN)
      MenuFocus.move(this, buttonList, key == Keyboard.KEY_UP ? -1 : 1);
    else if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
      GuiButton b = ConsoleMenuLayout.activation(this, buttonList);
      if (b != null) actionPerformed(b);
    }
    // LCE consumes Cancel: backing out cannot dismiss death or respawn the player.
  }

  @Override
  public void handleMouseInput() throws IOException {
    super.handleMouseInput();
    int wheel = Mouse.getEventDWheel();
    if (wheel != 0) MenuFocus.move(this, buttonList, wheel > 0 ? -1 : 1);
  }

  @Override
  public boolean controllerDirection(int direction) {
    if (direction == PadState.UP || direction == PadState.DOWN)
      MenuFocus.move(this, buttonList, direction == PadState.UP ? -1 : 1);
    return true;
  }

  @Override
  public boolean controllerButton(int button) {
    return button == PadState.CIRCLE || button == PadState.OPTIONS;
  }
}
