package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.Ps4Spawn;
import java.util.*;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.border.WorldBorder;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class LegacyWorldEvents {
  private final Set<MinecraftServer> initialized =
      Collections.newSetFromMap(new WeakHashMap<MinecraftServer, Boolean>());

  /** Vanilla 1.11 always initializes clients with the Overworld's border. */
  public static WorldBorder playerBorder(WorldBorder original, WorldServer destination) {
    return LegacyWorldType.isLegacy(destination) ? destination.getWorldBorder() : original;
  }

  public static void applyBorder(World world, Ps4WorldSize size) {
    WorldBorder border = world.getWorldBorder();
    border.setCenter(0, 0);
    border.setTransition(world.provider.getDimension() == -1 ? size.netherBlocks() : size.blocks);
    border.setWarningDistance(0);
    border.setWarningTime(0);
    border.setDamageAmount(0);
    border.setDamageBuffer(0);
  }

  @SubscribeEvent
  public void load(WorldEvent.Load event) {
    World world = event.getWorld();
    if (!world.isRemote && (LegacyWorldType.isOverworld(world) || LegacyNetherBorder.isNether(world)))
      applyBorder(
          world, LegacyWorldSettings.forWorld(world).size);
  }

  @SubscribeEvent
  public void tick(TickEvent.ServerTickEvent event) {
    if (event.phase != TickEvent.Phase.END) return;
    MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
    if (server == null
        || server.worldServerForDimension(0) == null
        || !LegacyWorldType.isOverworld(server.worldServerForDimension(0))
        || !initialized.add(server)) return;
    for (WorldServer world : server.worlds)
      if (world != null && world.provider.getDimension() != 0) {
        if (LegacyNetherBorder.isNether(world))
          applyBorder(world, LegacyWorldSettings.forWorld(world).size);
        else {
          world.getWorldBorder().setCenter(0, 0);
          world.getWorldBorder().setTransition(59999968);
        }
      }
  }

  @SubscribeEvent
  public void spawn(WorldEvent.CreateSpawnPosition event) {
    World world = event.getWorld();
    if (world.isRemote || !LegacyWorldType.isOverworld(world)) return;
    LegacyWorldSettings settings =
        LegacyWorldSettings.parse(world.getWorldInfo().getGeneratorOptions());
    LegacyBiomeProvider source = (LegacyBiomeProvider) world.getBiomeProvider();
    int[] result =
        Ps4Spawn.select(
            new Random(world.getSeed()),
            settings.size.blocks,
            source.layers().quartArea(-64, -64, 129, 129),
            (x, z) -> {
              BlockPos pos = new BlockPos(x, 63, z);
              while (pos.getY() < 255 && !world.isAirBlock(pos.up())) pos = pos.up();
              return world.getBlockState(pos).getBlock() == Blocks.GRASS;
            });
    BlockPos spawn = new BlockPos(result[0], 64, result[1]);
    world.setSpawnPoint(spawn);
    applyBorder(world, settings.size);
    event.setCanceled(true);
    if (event.getSettings().isBonusChestEnabled())
      new net.minecraft.world.gen.feature.WorldGeneratorBonusChest()
          .generate(world, world.rand, world.getTopSolidOrLiquidBlock(spawn).up());
  }
}
