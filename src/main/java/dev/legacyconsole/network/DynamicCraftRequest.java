package dev.legacyconsole.network;

import dev.legacyconsole.crafting.*;
import io.netty.buffer.ByteBuf;
import java.util.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class DynamicCraftRequest implements IMessage {
  private int window, batches;
  private final List<ItemStack> inputs = new ArrayList<>();

  public DynamicCraftRequest() {}

  public DynamicCraftRequest(int window, List<ItemStack> inputs, int batches) {
    this.window = window;
    this.inputs.addAll(inputs);
    this.batches = batches;
  }

  @Override
  public void fromBytes(ByteBuf b) {
    window = b.readInt();
    batches = b.readUnsignedByte();
    int size = b.readUnsignedByte();
    if (size != 4 && size != 9) throw new IllegalArgumentException("Invalid custom recipe size");
    for (int i = 0; i < size; i++) inputs.add(ByteBufUtils.readItemStack(b));
  }

  @Override
  public void toBytes(ByteBuf b) {
    b.writeInt(window);
    b.writeByte(batches);
    b.writeByte(inputs.size());
    for (ItemStack s : inputs) ByteBufUtils.writeItemStack(b, s);
  }

  public static final class Handler implements IMessageHandler<DynamicCraftRequest, IMessage> {
    @Override
    public IMessage onMessage(DynamicCraftRequest m, MessageContext context) {
      EntityPlayerMP p = context.getServerHandler().playerEntity;
      p.getServerWorld()
          .addScheduledTask(
              () -> {
                if (!(p.openContainer instanceof ConsoleContainer)
                    || m.batches < 1
                    || m.batches > 64) return;
                ConsoleContainer c = (ConsoleContainer) p.openContainer;
                long tick = p.world.getTotalWorldTime();
                if (c.windowId != m.window || c.lastCraftTick == tick || !c.canInteractWith(p))
                  return;
                c.lastCraftTick = tick;
                NativeCrafting.craft(
                    p, c, DynamicRecipes.entry(m.inputs, p.world, c.table), m.batches);
              });
      return null;
    }
  }
}
