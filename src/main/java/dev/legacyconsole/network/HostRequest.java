package dev.legacyconsole.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class HostRequest implements IMessage {
  private int action, value;
  private UUID target;

  public HostRequest() {}

  public HostRequest(int action, int value, UUID target) {
    this.action = action;
    this.value = value;
    this.target = target;
  }

  public void fromBytes(ByteBuf b) {
    action = b.readInt();
    value = b.readInt();
    if (b.readBoolean()) target = new UUID(b.readLong(), b.readLong());
  }

  public void toBytes(ByteBuf b) {
    b.writeInt(action);
    b.writeInt(value);
    b.writeBoolean(target != null);
    if (target != null) {
      b.writeLong(target.getMostSignificantBits());
      b.writeLong(target.getLeastSignificantBits());
    }
  }

  public static final class Handler implements IMessageHandler<HostRequest, IMessage> {
    public IMessage onMessage(HostRequest m, MessageContext ctx) {
      net.minecraft.entity.player.EntityPlayerMP p = ctx.getServerHandler().playerEntity;
      p.getServerWorld()
          .addScheduledTask(
              () -> dev.legacyconsole.world.HostOptions.request(p, m.action, m.value, m.target));
      return null;
    }
  }
}
