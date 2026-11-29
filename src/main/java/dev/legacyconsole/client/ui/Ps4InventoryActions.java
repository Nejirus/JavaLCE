package dev.legacyconsole.client.ui;

import java.util.ArrayList;
import java.util.Collections;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** PS4 pointer action decision tree, adapted to the 1.11 slot API. */
public final class Ps4InventoryActions {
  public static String[] prompts(Slot slot, ItemStack carried, EntityPlayer player) {
    ArrayList<String> out = new ArrayList<>();
    if (slot != null && slot.canBeHovered()) {
      ItemStack stack = slot.getStack();
      boolean item = !stack.isEmpty();
      if (carried.isEmpty()) {
        if (item && slot.canTakeStack(player)) {
          Collections.addAll(out, "cross", "Take");
          if (stack.getCount() > 1) Collections.addAll(out, "square", "Split");
        }
      } else if (slot.isItemValid(carried)) {
        boolean same =
            item && stack.isItemEqual(carried) && ItemStack.areItemStackTagsEqual(stack, carried);
        int remaining = slot.getItemStackLimit(carried) - (same ? stack.getCount() : 0);
        if (item && !same) {
          if (slot.canTakeStack(player)) Collections.addAll(out, "cross", "Swap");
        } else if (remaining > 0) {
          Collections.addAll(out, "cross", "Place");
          if (carried.getCount() > 1 && remaining > 1)
            Collections.addAll(out, "square", "Place One");
        }
      }
      if (item && slot.canTakeStack(player)) Collections.addAll(out, "triangle", "Quick Move");
    }
    Collections.addAll(out, "circle", "Back");
    if (slot != null && slot.getHasStack() && !Ps4Descriptions.get(slot.getStack()).isEmpty())
      Collections.addAll(out, "right_trigger", "What's This?");
    return out.toArray(new String[0]);
  }

  private Ps4InventoryActions() {}
}
