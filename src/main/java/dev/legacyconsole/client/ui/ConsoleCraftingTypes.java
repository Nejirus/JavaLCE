package dev.legacyconsole.client.ui;

import java.util.*;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.init.*;
import net.minecraft.item.ItemStack;

/** LegacyCraftingScreen.groupTabList plus a 1.11 dynamic-map editor. */
final class ConsoleCraftingTypes {
  static final String[] NAMES = {"Crafting", "Banners", "Fireworks", "Dyeing", "Maps"};

  static void add(List<GuiButton> buttons, int x, int y, int selected, int panelBorder) {
    ItemStack[] icons = {
      new ItemStack(Blocks.CRAFTING_TABLE),
      new ItemStack(Items.BANNER, 1, 15),
      new ItemStack(Items.FIREWORKS),
      new ItemStack(Items.DYE, 1, 6),
      new ItemStack(Items.MAP)
    };
    for (int i = 0; i < NAMES.length; i++) {
      ConsoleItemButton b =
          new ConsoleItemButton(900 + i, x - 29, y + 8 + i * 30, 31, icons[i], true);
      b.width = 29 + panelBorder;
      b.tabEdge = i == 0 ? "up" : i == NAMES.length - 1 ? "down" : "middle";
      b.selected = i == selected;
      buttons.add(b);
    }
  }

  static void draw(List<GuiButton> buttons, boolean selected) {
    for (GuiButton button : buttons)
      if (button instanceof ConsoleItemButton) {
        ConsoleItemButton tab = (ConsoleItemButton) button;
        if (tab.verticalTab && tab.selected == selected) tab.drawTab();
      }
  }
}
