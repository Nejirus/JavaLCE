package dev.legacyconsole.client.ui;

import java.util.List;
import net.minecraft.item.ItemStack;

/** PS4 getEmptyInventorySlot (0xa36890). Failure leaves the new item carried. */
public final class Ps4CreativeHotbar {
  private Ps4CreativeHotbar() {}

  public static ItemStack take(ItemStack icon, boolean fullStack) {
    if (icon.isEmpty()) return ItemStack.EMPTY;
    ItemStack copy = icon.copy();
    copy.setCount(fullStack ? copy.getMaxStackSize() : 1);
    return copy;
  }

  /** Search all merge candidates before empty cells; never overwrite a full bar. */
  public static int findRoom(List<ItemStack> hotbar, ItemStack taken) {
    if (taken.isEmpty()) return -1;
    for (int i = 0; i < 9; i++) {
      ItemStack old = hotbar.get(i);
      if (!old.isEmpty()
          && ItemStack.areItemsEqual(old, taken)
          && ItemStack.areItemStackTagsEqual(old, taken)
          && old.getCount() + taken.getCount() <= taken.getMaxStackSize()) return i;
    }
    for (int i = 0; i < 9; i++) if (hotbar.get(i).isEmpty()) return i;
    return -1;
  }
}
