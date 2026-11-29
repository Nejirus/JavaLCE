package dev.legacyconsole.crafting;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.storage.MapData;
import net.minecraft.world.storage.MapDecoration;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Keep in-bounds players as arrows in Java's one-pixel off-map indicator strip. */
public final class MapTracking {
  public static void correctEdge(MapData map, EntityPlayer player) {
    if (!map.trackingPosition || player.dimension != map.dimension || player.isDead) return;
    MapDecoration icon = map.mapDecorations.get(player.getName());
    if (icon == null || icon.getType() != MapDecoration.Type.PLAYER_OFF_MAP) return;
    int half = 64 << map.scale;
    if (player.posX < map.xCenter - half
        || player.posX >= map.xCenter + half
        || player.posZ < map.zCenter - half
        || player.posZ >= map.zCenter + half) return;
    // Preserve vanilla's clamped edge coordinates, yaw rounding and dimension-specific spin.
    double yaw = player.rotationYaw + (player.rotationYaw < 0 ? -8 : 8);
    byte rotation = (byte) (int) (yaw * 16 / 360);
    if (player.world.provider.shouldMapSpin(player.getName(), player.posX, player.posZ, yaw)) {
      int time = (int) (player.world.getWorldTime() / 10);
      rotation = (byte) (time * time * 34187121 + time * 121 >> 15 & 15);
    }
    map.mapDecorations.put(
        player.getName(),
        new MapDecoration(MapDecoration.Type.PLAYER, icon.getX(), icon.getY(), rotation));
  }

  public static void correctEdges(MapData map) {
    for (MapData.MapInfo info : map.playersArrayList) correctEdge(map, info.entityplayerObj);
  }

  @SubscribeEvent
  public void playerTick(TickEvent.PlayerTickEvent event) {
    if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) return;
    Set<Integer> seen = new HashSet<>();
    // This event runs after native inventory map updates, before EntityPlayerMP sends map packets.
    for (int i = 0; i < event.player.inventory.getSizeInventory(); i++) {
      ItemStack stack = event.player.inventory.getStackInSlot(i);
      if (stack.getItem() != Items.FILLED_MAP || !seen.add(stack.getMetadata())) continue;
      MapData map = Items.FILLED_MAP.getMapData(stack, event.player.world);
      if (map != null) {
        LegacyMaps.observed(event.player);
        correctEdges(map);
      }
    }
  }
}
