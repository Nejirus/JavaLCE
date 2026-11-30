package dev.legacyconsole.world;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.network.ConsoleConnections;
import dev.legacyconsole.network.MapPlayerState;
import net.minecraft.entity.player.*;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.world.storage.MapData;

/** Runs immediately before the matching vanilla map packet is sent, preserving decoration order. */
public final class MapPlayerColors {
  private MapPlayerColors() {}

  public static Packet<?> packet(
      Packet<?> packet, MapData map, ItemStack stack, EntityPlayer viewer) {
    if (packet == null || !(viewer instanceof EntityPlayerMP)) return packet;
    EntityPlayerMP player = (EntityPlayerMP) viewer;
    if (!ConsoleConnections.hasConsole(player)) return packet;

    byte[] slots = new byte[map.mapDecorations.size()];
    int i = 0;
    for (String key : map.mapDecorations.keySet()) {
      EntityPlayerMP owner = viewer.getServer().getPlayerList().getPlayerByUsername(key);
      slots[i++] = (byte) (owner == null ? -1 : Ps4PlayerColors.index(owner));
    }
    LegacyConsole.NETWORK.sendTo(new MapPlayerState(stack.getMetadata(), slots), player);
    return packet;
  }
}
