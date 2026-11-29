package dev.legacyconsole.client.ui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.IInventory;

/** PS4 FurnaceMenu, with Java's original synchronized furnace slots and progress fields. */
public final class Ps4FurnaceScreen extends Ps4ContainerScreen {
  private final IInventory furnace;
  private final String caption;

  public Ps4FurnaceScreen(GuiContainer original) {
    super(original, "FurnaceMenu");
    furnace = inventorySlots.getSlot(0).inventory;
    caption = furnace.getDisplayName().getUnformattedText();
  }

  @Override
  protected void layoutControls() {
    place(0, "Ingredient");
    place(1, "Fuel");
    place(2, "Result");
    navigationSlot(6, 0);
    navigationSlot(7, 1);
    navigationSlot(8, 2);
  }

  static float fraction(int value, int maximum) {
    return maximum <= 0 ? 0 : Math.max(0, Math.min(1, value / (float) maximum));
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    art.backgrounds();
    art.label(caption, "Furnace_text");
    art.label(I18n.format("container.inventory"), "inventoryLabel");
    art.label(I18n.format("legacyconsole.ps4.ingredient"), "Ingredient_Label");
    art.label(I18n.format("legacyconsole.ps4.fuel"), "Fuel_Label");
    art.progress(
        "FurnaceArrow",
        "Arrow_Off",
        "Arrow_On",
        fraction(furnace.getField(2), furnace.getField(3)),
        true);
    art.progress(
        "FurnaceFire",
        "Flame_Off",
        "Flame_On",
        fraction(furnace.getField(0), furnace.getField(1)),
        false);
    drawHolders(mx, my);
  }
}
