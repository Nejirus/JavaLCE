package dev.legacyconsole.client.ui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.IInventory;

/** Original PS4 single/double chest scene; original synchronized slot IDs remain intact. */
public final class Ps4ChestScreen extends Ps4ContainerScreen {
  private final int rows;
  private final String title;

  public Ps4ChestScreen(GuiContainer source) {
    super(
        source,
        source instanceof net.minecraft.client.gui.inventory.GuiShulkerBox
            ? "ChestMenu155"
            : source.inventorySlots.inventorySlots.size() - 36 == 54
                ? "ChestLargeMenu"
                : "ChestMenu");
    int count = inventorySlots.inventorySlots.size() - 36;
    rows = count / 9;
    if (rows != 3 && rows != 6)
      throw new IllegalArgumentException("Unsupported chest rows: " + rows);
    IInventory contents = inventorySlots.getSlot(0).inventory;
    title = contents.getDisplayName().getUnformattedText();
  }

  @Override
  protected void layoutControls() {
    for (int i = 0; i < rows * 9; i++) place(i, art.cell("containerList", i % 9, i / 9, 9, rows));
    navigationGrid(2, "containerList", 9, rows);
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    art.backgrounds();
    art.label(title, "chestLabel");
    art.label(I18n.format("container.inventory"), "inventoryLabel");
    drawHolders(mx, my);
  }
}
