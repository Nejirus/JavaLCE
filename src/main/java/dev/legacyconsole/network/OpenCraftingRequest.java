package dev.legacyconsole.network;

import dev.legacyconsole.LegacyConsole;
import dev.legacyconsole.crafting.ConsoleContainer;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class OpenCraftingRequest implements IMessage {
  @Override
  public void fromBytes(ByteBuf buf) {}

  @Override
  public void toBytes(ByteBuf buf) {}

  public static final class Handler implements IMessageHandler<OpenCraftingRequest, IMessage> {
    @Override
    public IMessage onMessage(OpenCraftingRequest message, MessageContext context) {
      final EntityPlayerMP player = context.getServerHandler().playerEntity;
      player
          .getServerWorld()
          .addScheduledTask(
              () -> {
                if (!player.isDead
                    && !player.isSpectator()
                    && player.openContainer == player.inventoryContainer)
                  player.openGui(
                      LegacyConsole.instance, ConsoleContainer.PERSONAL, player.world, 0, 0, 0);
              });
      return null;
    }
  }
}
