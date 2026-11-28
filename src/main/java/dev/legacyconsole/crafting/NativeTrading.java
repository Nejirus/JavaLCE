package dev.legacyconsole.crafting;

import java.util.*;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.stats.StatList;
import net.minecraft.village.*;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** LCE TradingMenu's inventory-funded trade; the native merchant owns offers, stock and rewards. */
public final class NativeTrading {
  private NativeTrading() {}

  public static IMerchant merchant(ContainerMerchant c) {
    return ReflectionHelper.getPrivateValue(
        ContainerMerchant.class, c, "theMerchant", "field_75178_e");
  }

  public static boolean canTrade(EntityPlayer p, MerchantRecipe offer) {
    if (offer.isRecipeDisabled()) return false;
    List<ItemStack> slots = NativeCrafting.copies(p.inventory.mainInventory);
    return consume(slots, offer.getItemToBuy())
        && consume(slots, offer.getSecondItemToBuy())
        && NativeCrafting.insert(slots, offer.getItemToSell().copy());
  }

  /** LCE setRequest1/2RedBox: mark the actual missing payment, including exact NBT. */
  public static boolean[] costWarnings(EntityPlayer player, MerchantRecipe offer) {
    List<ItemStack> slots = NativeCrafting.copies(player.inventory.mainInventory);
    return new boolean[] {
      !consume(slots, offer.getItemToBuy()), !consume(slots, offer.getSecondItemToBuy())
    };
  }

  public static boolean trade(EntityPlayer p, ContainerMerchant c, int index) {
    if (!c.canInteractWith(p)
        || p.isDead
        || p.isSpectator()
        || !p.inventory.getItemStack().isEmpty()) return false;
    IMerchant merchant = merchant(c);
    MerchantRecipeList list = merchant.getRecipes(p);
    if (list == null || index < 0 || index >= list.size()) return false;
    MerchantRecipe offer = list.get(index);
    if (offer.isRecipeDisabled()) return false;
    List<ItemStack> simulated = NativeCrafting.copies(p.inventory.mainInventory);
    InventoryMerchant inputs = c.getMerchantInventory();
    // Return any native input stacks into the same simulated inventory first.
    for (int i = 0; i < 2; i++)
      if (!NativeCrafting.insert(simulated, inputs.getStackInSlot(i).copy())) return false;
    if (!consume(simulated, offer.getItemToBuy())
        || !consume(simulated, offer.getSecondItemToBuy())) return false;
    ItemStack output = offer.getItemToSell().copy();
    if (!NativeCrafting.insert(simulated, output.copy())) return false;
    for (int i = 0; i < simulated.size(); i++) p.inventory.mainInventory.set(i, simulated.get(i));
    inputs.setInventorySlotContents(0, ItemStack.EMPTY);
    inputs.setInventorySlotContents(1, ItemStack.EMPTY);
    merchant.useRecipe(offer);
    output.onCrafting(p.world, p, output.getCount());
    p.addStat(StatList.TRADED_WITH_VILLAGER);
    p.inventory.markDirty();
    c.detectAndSendChanges();
    return true;
  }

  private static boolean consume(List<ItemStack> slots, ItemStack required) {
    if (required.isEmpty()) return true;
    int left = required.getCount();
    for (ItemStack s : slots)
      if (!s.isEmpty()
          && ItemStack.areItemsEqual(s, required)
          && (!required.hasTagCompound()
              || NBTUtil.areNBTEquals(required.getTagCompound(), s.getTagCompound(), false))) {
        int take = Math.min(left, s.getCount());
        s.shrink(take);
        left -= take;
        if (left == 0) return true;
      }
    return false;
  }
}
