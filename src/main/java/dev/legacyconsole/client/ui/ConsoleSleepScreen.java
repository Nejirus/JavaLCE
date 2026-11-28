package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.input.*;
import java.io.IOException;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.network.play.client.CPacketEntityAction;
import org.lwjgl.input.Keyboard;

/** Active LCE sleeping path: darkened world and a use-button Wake Up prompt. */
public final class ConsoleSleepScreen extends GuiScreen implements ControllerScreen {
  private boolean wakeSent;

  @Override
  public void initGui() {
    // Minecraft.cpp disables InBedChatScreen; LocalPlayer::handleMouseClick owns waking.
    buttonList.clear();
  }

  @Override
  public boolean doesGuiPauseGame() {
    return false;
  }

  @Override
  public void updateScreen() {
    // Follow the server's normal wake flag, including sunrise and interrupted sleep.
    if (mc.player != null && !mc.player.isPlayerSleeping() && mc.currentScreen == this)
      mc.displayGuiScreen(null);
  }

  private void wake() {
    if (wakeSent || mc.player == null || !mc.player.isPlayerSleeping()) return;
    wakeSent = true;
    ControllerInput.INSTANCE.blockUseAfterWake();
    mc.player.connection.sendPacket(
        new CPacketEntityAction(mc.player, CPacketEntityAction.Action.STOP_SLEEPING));
    // End the local bed pose with the request; the server still sends the final wake position.
    // This also keeps a held item from leaving the screen waiting on a stale sleep flag.
    mc.player.wakeUpPlayer(false, false, false);
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    // The game already renders Gui.cpp's native sleep fade over the world.
    ConsoleTheme.footer(width, height, "left_trigger", "Wake Up");
  }

  @Override
  protected void mouseClicked(int x, int y, int button) throws IOException {
    if (button == 1) wake();
  }

  @Override
  protected void keyTyped(char c, int key) throws IOException {
    // Escape remains a keyboard wake shortcut; no keys can open or submit chat here.
    if (key == Keyboard.KEY_ESCAPE || key == mc.gameSettings.keyBindUseItem.getKeyCode()) wake();
  }

  @Override
  public void controllerOpened() {
    ControllerCursor.navigation();
  }

  @Override
  public boolean controllerDirection(int direction) {
    return true;
  }

  @Override
  public boolean controllerButton(int button) {
    // ControllerMenus dispatches press edges, so holding Use to enter bed cannot wake it.
    if (button == PadState.L2) wake();
    return true;
  }
}
