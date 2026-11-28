package dev.legacyconsole.network;

import dev.legacyconsole.crafting.NativeTrading;
import io.netty.buffer.*;
import java.util.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.SPacketCustomPayload;
import net.minecraft.village.MerchantRecipeList;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class TradeRequest implements IMessage {
  private int window, index;
  private static final Map<EntityPlayerMP, Long> LAST = new WeakHashMap<>();

  public TradeRequest() {}

  public TradeRequest(int window, int index) {
    this.window = window;
    this.index = index;
  }

  @Override
  public void fromBytes(ByteBuf b) {
    window = b.readInt();
    index = b.readUnsignedShort();
  }

  @Override
  public void toBytes(ByteBuf b) {
    b.writeInt(window);
    b.writeShort(index);
  }

  public static final class Handler implements IMessageHandler<TradeRequest, IMessage> {
    @Override
    public IMessage onMessage(TradeRequest m, MessageContext context) {
      EntityPlayerMP p = context.getServerHandler().playerEntity;
      p.getServerWorld()
          .addScheduledTask(
              () -> {
                if (!(p.openContainer instanceof ContainerMerchant)
                    || p.openContainer.windowId != m.window) return;
                long tick = p.world.getTotalWorldTime();
                if (Objects.equals(LAST.get(p), tick)) return;
                LAST.put(p, tick);
                ContainerMerchant c = (ContainerMerchant) p.openContainer;
                NativeTrading.trade(p, c, m.index);
                MerchantRecipeList list = NativeTrading.merchant(c).getRecipes(p);
                if (list != null) {
                  PacketBuffer data = new PacketBuffer(Unpooled.buffer());
                  data.writeInt(c.windowId);
                  list.writeToBuf(data);
                  p.connection.sendPacket(new SPacketCustomPayload("MC|TrList", data));
                }
              });
      return null;
    }
  }
}
