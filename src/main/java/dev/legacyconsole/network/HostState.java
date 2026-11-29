package dev.legacyconsole.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class HostState implements IMessage {
  private NBTTagCompound data;

  public HostState() {}

  public HostState(NBTTagCompound data) {
    this.data = data;
  }

  public void fromBytes(ByteBuf b) {
    data = ByteBufUtils.readTag(b);
  }

  public void toBytes(ByteBuf b) {
    ByteBufUtils.writeTag(b, data);
  }

  public static final class Handler implements IMessageHandler<HostState, IMessage> {
    public IMessage onMessage(HostState m, MessageContext ctx) {
      dev.legacyconsole.LegacyConsole.proxy.receiveHostState(m.data);
      return null;
    }
  }
}
