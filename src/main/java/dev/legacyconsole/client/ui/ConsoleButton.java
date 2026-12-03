package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.GuiButton;

public final class ConsoleButton extends GuiButton {
  public boolean selected;
  public boolean allowCheckbox;
  float textScale = 1;
  boolean keyboardKey, keyboardControl;
  // Graphics resource reloads must finish before their activation sound opens a resource stream.
  boolean deferredPressSound;

  public ConsoleButton(int id, int x, int y, int width, int height, String label) {
    super(id, x, y, width, height, label);
  }

  @Override
  public void drawButton(Minecraft mc, int mouseX, int mouseY) {
    if (!visible) return;
    hovered = ConsoleTheme.buttonHover(this, mouseX, mouseY);
    ConsoleTheme.nativeButton(this, mouseX, mouseY);
  }

  @Override
  public boolean mousePressed(Minecraft mc, int x, int y) {
    return enabled && visible && ConsoleTheme.buttonHover(this, x, y);
  }

  @Override
  public void playPressSound(SoundHandler handler) {
    LceMenuButton.press(this);
    if (!deferredPressSound) ConsoleAudio.play("confirm");
  }
}
