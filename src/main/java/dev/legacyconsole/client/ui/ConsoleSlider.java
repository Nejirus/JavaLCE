package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import java.util.function.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

final class ConsoleSlider extends GuiButton {
  private final DoubleSupplier value;
  private final DoubleConsumer change;
  private final Supplier<String> label;
  private boolean dragging;
  private double lastDragValue = Double.NaN;

  ConsoleSlider(
      int id,
      int x,
      int y,
      int w,
      DoubleSupplier value,
      DoubleConsumer change,
      Supplier<String> label) {
    super(id, x, y, w, 20, "");
    this.value = value;
    this.change = change;
    this.label = label;
  }

  @Override
  public void drawButton(Minecraft mc, int mx, int my) {
    if (!visible) return;
    float[] r = LceWidgets.bounds(this);
    hovered = ConsoleTheme.buttonHover(this, mx, my);
    boolean focus = MenuFocus.focused(this, hovered);
    if (dragging) {
      // Resource reloads may consume the release event while this GUI is open.
      // A released mouse must stop dragging before another expensive setting change.
      if (org.lwjgl.input.Mouse.isButtonDown(0)) update(mx);
      else dragging = false;
    }
    LceWidgets.slider(r,value.getAsDouble(),focus,enabled);
    displayString = label.get();
    drawCenteredString(
        mc.fontRendererObj,
        ConsoleTheme.fit(displayString, (int)r[2] - 8),
        xPosition + width / 2,
        (int)(r[1] + (r[3] - 8) / 2),
        ConsolePackPalette.color(enabled?(focus?"FJ_Label_Selected":"FJ_Label"):"FJ_Label_Inactive",
            enabled ? (focus ? 0xffffff00 : ConsoleTheme.TEXT) : ConsoleTheme.MUTED));
  }

  private void update(int mx) {
    float[] r = LceWidgets.bounds(this);
    double next = Math.max(0, Math.min(1, (mx - r[0] - 4) / (double) (r[2] - 8)));
    if (Double.compare(next, lastDragValue) == 0) return;
    lastDragValue = next;
    change.accept(next);
  }

  @Override
  public boolean mousePressed(Minecraft mc, int mx, int my) {
    if (!enabled || !visible || !ConsoleTheme.buttonHover(this, mx, my)) return false;
    dragging = true;
    lastDragValue = Double.NaN;
    update(mx);
    return true;
  }

  @Override
  public void mouseReleased(int x, int y) {
    dragging = false;
  }

  @Override
  public void playPressSound(net.minecraft.client.audio.SoundHandler handler) {
    ConsoleAudio.play("focus");
  }
}
