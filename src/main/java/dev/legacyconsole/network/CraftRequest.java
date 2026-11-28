package dev.legacyconsole.network;

import dev.legacyconsole.crafting.ConsoleContainer;
import dev.legacyconsole.crafting.NativeCrafting;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class CraftRequest implements IMessage {
  private int window, batches;
  private long recipe;

  public CraftRequest() {}

  public CraftRequest(int window, long recipe, int batches) {
    this.window = window;
    this.recipe = recipe;
    this.batches = batches;
  }

  @Override
  public void fromBytes(ByteBuf buf) {
    window = buf.readInt();
    recipe = buf.readLong();
    batches = buf.readUnsignedByte();
  }

  @Override
  public void toBytes(ByteBuf buf) {
    buf.writeInt(window);
    buf.writeLong(recipe);
    buf.writeByte(batches);
  }

  public static final class Handler implements IMessageHandler<CraftRequest, IMessage> {
    @Override
    public IMessage onMessage(CraftRequest message, MessageContext context) {
      final EntityPlayerMP player = context.getServerHandler().playerEntity;
      player
          .getServerWorld()
          .addScheduledTask(
              () -> {
                if (!(player.openContainer instanceof ConsoleContainer)
                    || message.batches < 1
                    || message.batches > 64) return;
                ConsoleContainer container = (ConsoleContainer) player.openContainer;
                long tick = player.world.getTotalWorldTime();
                if (container.windowId != message.window
                    || container.lastCraftTick == tick
                    || !container.canInteractWith(player)) return;
                container.lastCraftTick = tick;
                NativeCrafting.craft(player, container, message.recipe, message.batches);
              });
      return null;
    }
  }
}
