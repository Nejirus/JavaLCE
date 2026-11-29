package dev.legacyconsole.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class MapPlayerState implements IMessage {
  private int id;
  private byte[] slots;

  public MapPlayerState() {}

  public MapPlayerState(int id, byte[] slots) {
    this.id = id;
    this.slots = slots.clone();
  }

  public void fromBytes(ByteBuf b) {
    id = b.readInt();
    int length = b.readUnsignedShort();
    if (length > 4096 || length > b.readableBytes())
      throw new IllegalArgumentException("Map decoration count");
    slots = new byte[length];
    b.readBytes(slots);
  }

  public void toBytes(ByteBuf b) {
    b.writeInt(id);
    b.writeShort(slots.length);
    b.writeBytes(slots);
  }

  public static final class Handler implements IMessageHandler<MapPlayerState, IMessage> {
    public IMessage onMessage(MapPlayerState m, MessageContext ctx) {
      dev.legacyconsole.LegacyConsole.proxy.receiveMapPlayers(m.id, m.slots);
      return null;
    }
  }
}
