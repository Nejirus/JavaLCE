package dev.legacyconsole.network;

import dev.legacyconsole.crafting.*;
import io.netty.buffer.ByteBuf;
import java.util.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.*;

/** Server-validated atomic transaction for PS4 staged banner designs. */
public final class Ps4BannerCraftRequest implements IMessage {
  private int window, batches;
  private ItemStack banner = ItemStack.EMPTY;
  private final List<Ps4BannerPatterns.Layer> layers = new ArrayList<>();

  public Ps4BannerCraftRequest() {}

  public Ps4BannerCraftRequest(
      int window, ItemStack banner, List<Ps4BannerPatterns.Layer> layers, int batches) {
    this.window = window;
    this.banner = Ps4BannerPatterns.unit(banner);
    this.layers.addAll(layers);
    this.batches = batches;
  }

  public void fromBytes(ByteBuf b) {
    window = b.readInt();
    batches = b.readUnsignedByte();
    banner = ByteBufUtils.readItemStack(b);
    int n = b.readUnsignedByte();
    if (n < 1 || n > 6) throw new IllegalArgumentException("Invalid banner layers");
    for (int i = 0; i < n; i++) {
      String recipe = ByteBufUtils.readUTF8String(b);
      if (recipe.length() > 16) throw new IllegalArgumentException("Invalid banner pattern");
      layers.add(new Ps4BannerPatterns.Layer(recipe, b.readUnsignedByte()));
    }
  }

  public void toBytes(ByteBuf b) {
    b.writeInt(window);
    b.writeByte(batches);
    ByteBufUtils.writeItemStack(b, banner);
    b.writeByte(layers.size());
    for (Ps4BannerPatterns.Layer layer : layers) {
      ByteBufUtils.writeUTF8String(b, layer.recipe());
      b.writeByte(layer.color());
    }
  }

  public static final class Handler implements IMessageHandler<Ps4BannerCraftRequest, IMessage> {
    public IMessage onMessage(Ps4BannerCraftRequest m, MessageContext ctx) {
      EntityPlayerMP p = ctx.getServerHandler().playerEntity;
      p.getServerWorld()
          .addScheduledTask(
              () -> {
                if (!(p.openContainer instanceof ConsoleContainer)) return;
                ConsoleContainer c = (ConsoleContainer) p.openContainer;
                long tick = p.world.getTotalWorldTime();
                if (c.windowId != m.window || c.lastCraftTick == tick || !c.canInteractWith(p))
                  return;
                c.lastCraftTick = tick;
                Ps4BannerCrafting.craft(p, c, m.banner, m.layers, m.batches);
              });
      return null;
    }
  }
}
