package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import dev.legacyconsole.client.input.ControllerCursor;
import dev.legacyconsole.client.input.ControllerMenus;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** A single focus owner; pointer hover and controller focus never compete. */
public final class MenuFocus {
  private static GuiScreen screen;
  private static int id = Integer.MIN_VALUE;

  private MenuFocus() {}

  /** LCE's explicit NavUp/NavDown links wrap at the first and last visible row. */
  public static GuiButton vertical(List<GuiButton> buttons, int current, int delta) {
    GuiButton origin = null, first = null;
    for (GuiButton b : buttons) {
      if (!b.enabled || !b.visible) continue;
      if (b.id == current) origin = b;
      if (first == null
          || b.yPosition < first.yPosition
          || b.yPosition == first.yPosition && b.xPosition < first.xPosition) first = b;
    }
    if (origin == null || delta == 0) return origin == null ? first : origin;
    GuiButton next = null, wrap = null;
    float best = Float.MAX_VALUE, wrapAcross = Float.MAX_VALUE;
    int x = origin.xPosition + origin.width / 2, y = origin.yPosition + origin.height / 2;
    for (GuiButton b : buttons) {
      if (!b.enabled || !b.visible) continue;
      int bx = b.xPosition + b.width / 2, by = b.yPosition + b.height / 2;
      int dy = by - y, across = Math.abs(bx - x);
      if ((delta > 0 && dy > 3) || (delta < 0 && dy < -3)) {
        float score = Math.abs(dy) + across * 3;
        if (score < best) {
          best = score;
          next = b;
        }
      }
      int wy = wrap == null ? 0 : wrap.yPosition + wrap.height / 2;
      if (wrap == null || (delta > 0 ? by < wy : by > wy) || by == wy && across < wrapAcross) {
        wrap = b;
        wrapAcross = across;
      }
    }
    return next == null ? wrap : next;
  }

  public static boolean move(GuiScreen owner, List<GuiButton> buttons, int delta) {
    GuiButton next = vertical(buttons, id(owner), delta);
    if (next == null) return false;
    int previous = id(owner);
    ControllerCursor.navigation();
    ControllerMenus.focus(owner, next.id);
    if (previous != next.id) ConsoleAudio.play("focus");
    return true;
  }

  public static void enter(GuiScreen next, List<GuiButton> buttons) {
    LceMenuButton.enter(next);
    screen = next;
    id = Integer.MIN_VALUE;
    GuiButton first = null;
    for (GuiButton b : buttons)
      if (b.enabled
          && b.visible
          && (first == null
              || b.yPosition < first.yPosition
              || b.yPosition == first.yPosition && b.xPosition < first.xPosition)) first = b;
    if (first != null) id = first.id;
  }

  public static void set(GuiScreen owner, int value) {
    screen = owner;
    id = value;
  }

  public static int id(GuiScreen owner) {
    return screen == owner ? id : Integer.MIN_VALUE;
  }

  public static boolean focused(GuiButton b, boolean hover) {
    return ControllerCursor.active() && !ControllerCursor.pointerMode()
        ? screen == Minecraft.getMinecraft().currentScreen && id == b.id
        : hover;
  }

  public static GuiButton button(GuiScreen owner) {
    List<GuiButton> buttons =
        ReflectionHelper.getPrivateValue(GuiScreen.class, owner, "buttonList", "field_146292_n");
    for (GuiButton b : buttons) if (b.id == id(owner) && b.enabled && b.visible) return b;
    return null;
  }
}
