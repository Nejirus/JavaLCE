package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.ControllerCursor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.item.ItemStack;

final class ConsoleItemButton extends GuiButton {
  ItemStack stack;
  boolean selected;
  boolean warning;
  final boolean verticalTab;
  String tabEdge = "middle";

  ConsoleItemButton(int id, int x, int y, int size, ItemStack stack, boolean tab) {
    super(id, x, y, size, size, "");
    this.stack = stack;
    verticalTab = tab;
  }

  @Override
  public void drawButton(Minecraft mc, int mx, int my) {
    // The container paints side tabs around its frame, in two separate passes.
    if (!visible || verticalTab) return;
    hovered =
        (!ControllerCursor.active() || ControllerCursor.pointerMode())
            && mx >= xPosition
            && my >= yPosition
            && mx < xPosition + width
            && my < yPosition + height;
    ConsoleTheme.sprite(
        warning ? "gui/sprites/container/red_icon_holder" : "lce/crafting_slot",
        xPosition,
        yPosition,
        width,
        height);
    ConsoleTheme.item(stack, xPosition + (width - 16) / 2, yPosition + (height - 16) / 2);
    if ((enabled && hovered || selected) && !verticalTab)
      ConsoleTheme.sprite(
          "gui/sprites/container/select_icon_highlight",
          xPosition - 2,
          yPosition - 2,
          width + 4,
          height + 4);
  }

  void drawTab() {
    if (!visible) return;
    ConsoleTheme.spriteSize(
        "gui/sprites/tiles/" + (selected ? "high" : "low") + "_vert_tab_" + tabEdge,
        xPosition,
        yPosition,
        width - .5f,
        height);
    // The frame-facing extension must not move the visible icon.
    ConsoleTheme.item(stack, xPosition + (31 - 16) / 2, yPosition + (height - 16) / 2);
  }

  @Override
  public void playPressSound(SoundHandler h) {
    ConsoleAudio.play("focus");
  }
}
