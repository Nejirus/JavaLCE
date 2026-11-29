package dev.legacyconsole.crafting;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.world.storage.MapData;

/** Map callbacks change identity; capacity must be reserved before allocating a map ID. */
public final class MapCrafting {
  private MapCrafting() {}

  public static boolean changesIdentity(ItemStack output) {
    return output.getItem() == Items.FILLED_MAP
        && output.hasTagCompound()
        && (output.getTagCompound().hasKey("map_scale_direction", 99)
            || output.getTagCompound().getBoolean("map_tracking_position"));
  }

  public static MapData sourceMap(ItemStack output, EntityPlayer player) {
    if (output.getItem() != Items.FILLED_MAP
        || !output.hasTagCompound()
        || !output.getTagCompound().hasKey("map_scale_direction", 99)) return null;
    return Items.FILLED_MAP.getMapData(output, player.world);
  }

  /**
   * Use the same fixed, nested grid as fresh Java maps. Choose the destination tile from the
   * crafter's current position, rather than rounding the old center (which can leave the player
   * outside). Existing map IDs and their explored pixels are never repositioned.
   */
  public static void finishUpgrade(ItemStack output, EntityPlayer player, MapData source) {
    if (source == null) return;
    MapData data = Items.FILLED_MAP.getMapData(output, player.world);
    if (data == null) return;
    if (dev.legacyconsole.worldgen.LegacyWorldType.isOverworld(player.world)) {
      data.xCenter = LegacyMaps.center(source.xCenter, data.scale);
      data.zCenter = LegacyMaps.center(source.zCenter, data.scale);
    } else data.calculateMapCenter(player.posX, player.posZ, data.scale);
    // ItemMap.scaleMap in 1.11 copies trackingPosition but drops unlimitedTracking.
    data.unlimitedTracking = source.unlimitedTracking;
    data.markDirty();
  }

  /** Use vanilla map packets so inventory maps can be selected without first holding each one. */
  public static void syncOwned(EntityPlayer player) {
    if (!(player instanceof EntityPlayerMP)) return;
    Set<Integer> sent = new HashSet<>();
    boolean repaired = false;
    for (ItemStack stack : player.inventory.mainInventory) {
      if (stack.getItem() != Items.FILLED_MAP) continue;
      // Earlier releases inserted the copy before its callback. Finish those
      // already-paid upgrades once, without charging ingredients a second time.
      if (changesIdentity(stack)) {
        MapData source = sourceMap(stack, player);
        stack.getItem().onCreated(stack, player.world, player);
        finishUpgrade(stack, player, source);
        repaired = true;
      }
      if (!sent.add(stack.getMetadata())) continue;
      MapData data = Items.FILLED_MAP.getMapData(stack, player.world);
      if (data == null) continue;
      data.updateVisiblePlayers(player, stack);
      MapTracking.correctEdges(data);
      Packet<?> packet = data.getMapPacket(stack, player.world, player);
      if (packet != null) ((EntityPlayerMP) player).connection.sendPacket(packet);
    }
    if (repaired) player.inventory.markDirty();
  }
}
