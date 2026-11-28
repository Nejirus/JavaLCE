package dev.legacyconsole.crafting;

import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

public final class ConsoleContainer extends Container {
  public static final int PERSONAL = 0, TABLE = 1;
  public final boolean table;
  public final BlockPos origin;
  private final UUID owner;
  private final EntityPlayer player;
  public int status, crafted, revision;
  public long lastCraftTick = Long.MIN_VALUE;

  public ConsoleContainer(EntityPlayer player, boolean table, BlockPos origin) {
    this.table = table;
    this.origin = origin;
    this.owner = player.getUniqueID();
    this.player = player;
    for (int row = 0; row < 3; row++)
      for (int col = 0; col < 9; col++)
        addSlotToContainer(
            new Slot(player.inventory, col + row * 9 + 9, 71 + col * 18, 143 + row * 18));
    for (int col = 0; col < 9; col++)
      addSlotToContainer(new Slot(player.inventory, col, 71 + col * 18, 201));
  }

  @Override
  public void addListener(IContainerListener listener) {
    super.addListener(listener);
    MapCrafting.syncOwned(player);
    detectAndSendChanges();
  }

  @Override
  public boolean canInteractWith(EntityPlayer player) {
    return owner.equals(player.getUniqueID())
        && !player.isDead
        && !player.isSpectator()
        && (!table
            || (player.world.getBlockState(origin).getBlock() == Blocks.CRAFTING_TABLE
                && player.getDistanceSq(origin.getX() + .5, origin.getY() + .5, origin.getZ() + .5)
                    <= 64));
  }

  @Override
  public ItemStack transferStackInSlot(EntityPlayer player, int index) {
    if (index < 0 || index >= inventorySlots.size()) return ItemStack.EMPTY;
    Slot slot = inventorySlots.get(index);
    if (!slot.getHasStack()) return ItemStack.EMPTY;
    ItemStack stack = slot.getStack(), copy = stack.copy();
    if (!mergeItemStack(stack, index < 27 ? 27 : 0, index < 27 ? 36 : 27, false))
      return ItemStack.EMPTY;
    if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
    else slot.onSlotChanged();
    slot.onTake(player, stack);
    return copy;
  }

  public void result(int status, int crafted) {
    this.status = status;
    this.crafted = crafted;
    this.revision = (revision + 1) & 32767;
    for (IContainerListener listener : listeners) {
      listener.sendProgressBarUpdate(this, 0, status);
      listener.sendProgressBarUpdate(this, 1, crafted);
      listener.sendProgressBarUpdate(this, 2, revision);
    }
    detectAndSendChanges();
  }

  @Override
  public void updateProgressBar(int id, int value) {
    if (id == 0) status = value;
    if (id == 1) crafted = value;
    if (id == 2) revision = value;
  }
}
