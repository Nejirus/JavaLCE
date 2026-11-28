package dev.legacyconsole.client.ui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;

/** The 50 catalog slots and 9 quick-select slots from LCE's ItemPickerMenu. */
final class ConsoleCreativeContainer extends Container {
  final InventoryBasic catalog = new InventoryBasic("Creative", false, CreativePage.SIZE);

  ConsoleCreativeContainer(EntityPlayer player) {
    for (int i = 0; i < CreativePage.SIZE; i++)
      addSlotToContainer(
          new Slot(catalog, i, 0, 0) {
            @Override
            public boolean isItemValid(ItemStack stack) {
              return false;
            }
          });
    for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(player.inventory, i, 0, 0));
  }

  @Override
  public boolean canInteractWith(EntityPlayer player) {
    return player.capabilities.isCreativeMode;
  }

  @Override
  public boolean canDragIntoSlot(Slot slot) {
    return slot.inventory != catalog;
  }

  @Override
  public boolean canMergeSlot(ItemStack stack, Slot slot) {
    return slot.inventory != catalog;
  }

  @Override
  public ItemStack transferStackInSlot(EntityPlayer player, int slot) {
    return ItemStack.EMPTY;
  }
}
