package dev.legacyconsole.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class PlayerColorState implements IMessage {
  private NBTTagCompound data;

  public PlayerColorState() {}

  public PlayerColorState(NBTTagCompound data) {
    this.data = data;
  }

  public void fromBytes(ByteBuf b) {
    data = ByteBufUtils.readTag(b);
  }

  public void toBytes(ByteBuf b) {
    ByteBufUtils.writeTag(b, data);
  }

  public static final class Handler implements IMessageHandler<PlayerColorState, IMessage> {
    public IMessage onMessage(PlayerColorState m, MessageContext ctx) {
      dev.legacyconsole.LegacyConsole.proxy.receivePlayerColorState(m.data);
      return null;
    }
  }
}
