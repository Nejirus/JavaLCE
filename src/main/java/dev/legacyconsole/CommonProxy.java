package dev.legacyconsole;

import dev.legacyconsole.crafting.ConsoleContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class CommonProxy implements IGuiHandler {
  public void preInit(FMLPreInitializationEvent event) {}

  public void init() {}

  /** The physical client supplies its integrated-server publication state. */
  public boolean isPublished(net.minecraft.server.MinecraftServer server) {
    return server.isDedicatedServer();
  }

  public void receiveHostState(net.minecraft.nbt.NBTTagCompound data) {}

  public void receivePlayerColorState(net.minecraft.nbt.NBTTagCompound data) {}

  public void receiveMapPlayers(int id, byte[] slots) {}

  @Override
  public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
    if (id != ConsoleContainer.PERSONAL && id != ConsoleContainer.TABLE) return null;
    ConsoleContainer container =
        new ConsoleContainer(player, id == ConsoleContainer.TABLE, new BlockPos(x, y, z));
    return container.canInteractWith(player) ? container : null;
  }

  @Override
  public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
    return null;
  }
}
