package dev.legacyconsole.network;

import dev.legacyconsole.LegacyConsole;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetworkManager;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.handshake.NetworkDispatcher;

/** Checks a play connection before sending messages that require the client mod. */
public final class ConsoleConnections {
  private ConsoleConnections() {}

  public static boolean hasConsole(EntityPlayerMP player) {
    if (player.connection == null) return false;
    NetworkManager network = player.connection.netManager;
    if (network.channel() == null) return false;
    if (network.isLocalChannel()) return true;
    if (!Boolean.TRUE.equals(network.channel().attr(NetworkRegistry.FML_MARKER).get())) {
      return false;
    }
    NetworkDispatcher dispatcher = NetworkDispatcher.get(network);
    return dispatcher != null
        && LegacyConsole.VERSION.equals(dispatcher.getModList().get(LegacyConsole.ID));
  }
}
