package dev.legacyconsole;

import dev.legacyconsole.crafting.ConsoleContainer;
import dev.legacyconsole.crafting.RecipeCatalog;
import dev.legacyconsole.network.CraftRequest;
import dev.legacyconsole.network.DynamicCraftRequest;
import dev.legacyconsole.network.OpenCraftingRequest;
import dev.legacyconsole.network.TradeRequest;
import java.util.Map;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumActionResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.Logger;

@Mod(
    modid = LegacyConsole.ID,
    name = "Legacy Console",
    version = LegacyConsole.VERSION,
    acceptedMinecraftVersions = "[1.11.2]",
    dependencies = "required-after:forge@[13.20.1.2588,)")
public final class LegacyConsole {
  public static final String ID = "legacyconsole";
  public static final String VERSION = "1.15.1";

  @Mod.Instance(ID)
  public static LegacyConsole instance;

  @SidedProxy(
      clientSide = "dev.legacyconsole.client.ClientProxy",
      serverSide = "dev.legacyconsole.CommonProxy")
  public static CommonProxy proxy;

  public static Logger log;
  public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(ID);

  @NetworkCheckHandler
  public boolean compatible(Map<String, String> remoteMods, Side side) {
    return VERSION.equals(remoteMods.get(ID));
  }

  @Mod.EventHandler
  public void preInit(FMLPreInitializationEvent event) {
    log = event.getModLog();
    dev.legacyconsole.worldgen.LegacyWorldType.INSTANCE.getWorldTypeID();
    NETWORK.registerMessage(
        OpenCraftingRequest.Handler.class, OpenCraftingRequest.class, 0, Side.SERVER);
    NETWORK.registerMessage(CraftRequest.Handler.class, CraftRequest.class, 1, Side.SERVER);
    NETWORK.registerMessage(
        DynamicCraftRequest.Handler.class, DynamicCraftRequest.class, 2, Side.SERVER);
    NETWORK.registerMessage(TradeRequest.Handler.class, TradeRequest.class, 3, Side.SERVER);
    NETWORK.registerMessage(
        dev.legacyconsole.network.Ps4BannerCraftRequest.Handler.class,
        dev.legacyconsole.network.Ps4BannerCraftRequest.class,
        4,
        Side.SERVER);
    NETWORK.registerMessage(
        dev.legacyconsole.network.HostRequest.Handler.class,
        dev.legacyconsole.network.HostRequest.class,
        5,
        Side.SERVER);
    NETWORK.registerMessage(
        dev.legacyconsole.network.HostState.Handler.class,
        dev.legacyconsole.network.HostState.class,
        6,
        Side.CLIENT);
    NETWORK.registerMessage(
        dev.legacyconsole.network.PlayerColorState.Handler.class,
        dev.legacyconsole.network.PlayerColorState.class,
        7,
        Side.CLIENT);
    NETWORK.registerMessage(
        dev.legacyconsole.network.MapPlayerState.Handler.class,
        dev.legacyconsole.network.MapPlayerState.class,
        8,
        Side.CLIENT);
    proxy.preInit(event);
  }

  @Mod.EventHandler
  public void init(FMLInitializationEvent event) {
    NetworkRegistry.INSTANCE.registerGuiHandler(this, proxy);
    MinecraftForge.EVENT_BUS.register(this);
    MinecraftForge.EVENT_BUS.register(new dev.legacyconsole.worldgen.LegacyWorldEvents());
    MinecraftForge.EVENT_BUS.register(new dev.legacyconsole.worldgen.LegacyNetherBorder());
    MinecraftForge.EVENT_BUS.register(new dev.legacyconsole.world.ConsoleNetherReset());
    MinecraftForge.EVENT_BUS.register(new dev.legacyconsole.world.WorldPolicy.Enforcer());
    MinecraftForge.EVENT_BUS.register(new dev.legacyconsole.crafting.MapTracking());
    MinecraftForge.EVENT_BUS.register(new dev.legacyconsole.world.SignInteraction());
    MinecraftForge.EVENT_BUS.register(new dev.legacyconsole.world.HostOptions.Events());
    MinecraftForge.EVENT_BUS.register(new dev.legacyconsole.world.Ps4PlayerColors.Events());
    proxy.init();
  }

  @Mod.EventHandler
  public void postInit(FMLPostInitializationEvent event) {
    RecipeCatalog.invalidate();
  }

  @SubscribeEvent
  public void openTable(PlayerInteractEvent.RightClickBlock event) {
    if (event.getWorld().isRemote
        || event.getEntityPlayer().isSneaking()
        || event.getEntityPlayer().isSpectator()) return;
    if (event.getWorld().getBlockState(event.getPos()).getBlock() == Blocks.CRAFTING_TABLE) {
      event.setCanceled(true);
      event.setCancellationResult(EnumActionResult.SUCCESS);
      event
          .getEntityPlayer()
          .openGui(
              this,
              ConsoleContainer.TABLE,
              event.getWorld(),
              event.getPos().getX(),
              event.getPos().getY(),
              event.getPos().getZ());
    }
  }
}
