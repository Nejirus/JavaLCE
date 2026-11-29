package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ConsoleAudio;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** PS4 BrewingStandMenu1080.fui and UIScene_BrewingStandMenu progress logic. */
public final class ConsoleBrewingScreen extends Ps4ContainerScreen {
  private final IInventory stand;

  public ConsoleBrewingScreen(GuiContainer original) {
    super(original, "BrewingStandMenu");
    stand = inventorySlots.getSlot(0).inventory;
  }

  @Override
  protected void layoutControls() {
    place(0, "Bottle1");
    place(1, "Bottle2");
    place(2, "Bottle3");
    place(3, "Ingredient");
    place(4, "BrewingPlate");
    for (int i = 0; i < 5; i++) navigationSlot(0x2b + i, i);
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    art.backgrounds();
    art.label(I18n.format("container.brewing"), "BrewingStandText");
    art.label(I18n.format("container.inventory"), "inventoryLabel");
    drawHolders(mx, my);
    if (!inventorySlots.getSlot(4).getHasStack()) art.emptyIcon("BrewingBlazePowderIcon");
    art.progress(
        "BrewingArrow",
        "BrewingArrow_Off",
        "BrewingArrow_On",
        Ps4MenuLogic.brewingArrowFill(Ps4MenuLogic.brewingArrow(stand.getField(0))),
        false,
        false);
    art.progress(
        "BrewingBubbles",
        "BrewingBubbles_Off",
        "BrewingBubbles_On",
        Ps4MenuLogic.progress(Ps4MenuLogic.brewingBubbles(stand.getField(0)), 0, 30),
        false);
    art.progress(
        "BrewingPlateBar",
        "BrewingPlateEmpty",
        "BrewingPlateFull",
        Ps4MenuLogic.brewingFuel(stand.getField(1)),
        true);
  }

  @Override
  protected void handleMouseClick(Slot slot, int id, int button, ClickType type) {
    if (slot != null
        && slot.inventory == mc.player.inventory
        && type == ClickType.QUICK_MOVE
        && slot.getStack().getItem() == Items.BLAZE_POWDER) {
      // 1.11 tries ingredient before fuel and fails when reagent is occupied.
      // Keep the newer fuel-first behavior through ordinary server-validated clicks.
      Slot fuel = inventorySlots.getSlot(4);
      ItemStack source = slot.getStack(), existing = fuel.getStack();
      if (!mc.player.inventory.getItemStack().isEmpty()
          || !fuel.isItemValid(source)
          || !existing.isEmpty()
              && (!existing.isItemEqual(source)
                  || !ItemStack.areItemStackTagsEqual(existing, source)
                  || existing.getCount() >= fuel.getItemStackLimit(source))) return;
      click(slot.slotNumber);
      click(4);
      if (!mc.player.inventory.getItemStack().isEmpty()) click(slot.slotNumber);
      ConsoleAudio.inventoryAction(type, button);
      return;
    }
    super.handleMouseClick(slot, id, button, type);
  }

  private void click(int id) {
    mc.playerController.windowClick(inventorySlots.windowId, id, 0, ClickType.PICKUP, mc.player);
  }
}
