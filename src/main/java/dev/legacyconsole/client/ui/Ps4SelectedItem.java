package dev.legacyconsole.client.ui;

import java.util.Objects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** 1.17.1 selection notifications, adapted to 1.11's separate subtype/durability metadata. */
public final class Ps4SelectedItem {
  private Ps4SelectedItem() {}

  public static boolean changed(int slot, int previousSlot, ItemStack item, ItemStack previous) {
    if (slot != previousSlot
        || item.isEmpty() != previous.isEmpty()
        || item.getItem() != previous.getItem()) return true;
    if (!item.isEmpty()
        && !item.isItemStackDamageable()
        && item.getMetadata() != previous.getMetadata()) return true;
    if (ItemStack.areItemStackTagsEqual(item, previous)) return false;
    return !Objects.equals(withoutWear(item), withoutWear(previous));
  }

  private static NBTTagCompound withoutWear(ItemStack item) {
    if (!item.hasTagCompound()) return null;
    NBTTagCompound tag = item.getTagCompound().copy();
    tag.removeTag("Damage");
    return tag.hasNoTags() ? null : tag;
  }
}
