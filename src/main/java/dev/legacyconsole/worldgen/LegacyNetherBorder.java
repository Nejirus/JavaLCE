package dev.legacyconsole.worldgen;

import dev.legacyconsole.worldgen.ps4.Ps4Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.ChunkDataEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** Finite Nether protection, plus shell repair for chunks from the earlier Java terrain generator. */
public final class LegacyNetherBorder {
  public static final int HEIGHT = 128;
  private static final java.util.Set<Chunk> NATIVE = java.util.Collections.synchronizedSet(java.util.Collections.newSetFromMap(new java.util.WeakHashMap<Chunk,Boolean>()));
  private static final String NATIVE_TAG = "LegacyNetherTerrain155";

  static void nativeTerrain(Chunk chunk) {NATIVE.add(chunk);}

  @SubscribeEvent public void read(ChunkDataEvent.Load event) {
    if (event.getData().getBoolean(NATIVE_TAG)) nativeTerrain(event.getChunk());
  }

  @SubscribeEvent public void save(ChunkDataEvent.Save event) {
    if (NATIVE.contains(event.getChunk())) event.getData().setBoolean(NATIVE_TAG,true);
  }

  public static boolean isNether(World world) {
    return LegacyWorldType.isLegacy(world) && world.provider.getDimension() == -1;
  }

  public static boolean protects(World world, BlockPos position) {
    return isNether(world) && world.getBlockState(position).getBlock() == Blocks.BEDROCK;
  }

  /** Match the source's portal ratio as well as its independently rounded chunk extent. */
  public static double movementFactor(double original, WorldProvider provider) {
    if (provider.getDimension() != -1) return original;
    World world = ReflectionHelper.getPrivateValue(
        WorldProvider.class, provider, "world", "field_76579_a");
    return isNether(world)
        ? LegacyWorldSettings.forWorld(world).size.netherScale
        : original;
  }

  public static boolean boundaryChunk(Ps4WorldSize size, int x, int z) {
    int min = -size.netherChunks() / 2, max = size.netherChunks() / 2 - 1;
    return x >= min && x <= max && z >= min && z <= max
        && (x == min || x == max || z == min || z == max);
  }

  /**
   * HellRandomLevelSource::buildSurfaces (0x2d6fe0) draws up to four inward
   * bedrock cells at every height. Use its chunk seed, column draws and edge
   * predicates without changing Java's terrain RNG. The standalone shell
   * does not consume terrain-dependent nether-wart draws from the PS4 surface.
   */
  public static byte[] mask(Ps4WorldSize size, int cx, int cz) {
    if (!boundaryChunk(size, cx, cz)) return null;
    int min = -size.netherChunks() / 2, max = size.netherChunks() / 2 - 1;
    Ps4Random random = new Ps4Random(cx * 341873128712L + cz * 132897987541L);
    byte[] result = new byte[16 * 16 * HEIGHT];
    for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
      random.nextDouble(); random.nextDouble(); random.nextDouble();
      for (int y = HEIGHT - 1; y >= 0; y--) {
        boolean wall = false;
        if (cx == min) wall |= x <= random.nextInt(4);
        if (cz == min) wall |= z <= random.nextInt(4);
        if (cx == max) wall |= x + random.nextInt(4) >= 15;
        if (cz == max) wall |= z + random.nextInt(4) >= 15;
        if (wall) result[(x * 16 + z) * HEIGHT + y] = 1;
        else if (y < HEIGHT - 1 - random.nextInt(5)) random.nextInt(5);
      }
    }
    return result;
  }

  public static int apply(World world, Chunk chunk) {
    if (world.isRemote || !isNether(world) || NATIVE.contains(chunk)) return 0;
    Ps4WorldSize size = LegacyWorldSettings.forWorld(world).size;
    byte[] mask = mask(size, chunk.xPosition, chunk.zPosition);
    if (mask == null) return 0;
    int changed = 0;
    BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos();
    for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++)
      for (int y = 0; y < HEIGHT; y++) if (mask[(x * 16 + z) * HEIGHT + y] != 0) {
        position.setPos(chunk.xPosition * 16 + x, y, chunk.zPosition * 16 + z);
        if (chunk.getBlockState(position).getBlock() != Blocks.BEDROCK) {
          chunk.setBlockState(position, Blocks.BEDROCK.getDefaultState());
          changed++;
        }
      }
    if (changed != 0) {
      chunk.generateSkylightMap();
      chunk.setChunkModified();
    }
    return changed;
  }

  /** Repair explored boundary chunks on load; leave exterior chunks and their saved builds intact. */
  @SubscribeEvent public void load(ChunkEvent.Load event) {
    apply(event.getWorld(), event.getChunk());
  }

  /** Population may write into the current chunk and the positive-X/Z neighbours. */
  @SubscribeEvent public void populated(PopulateChunkEvent.Post event) {
    World world = event.getWorld();
    if (world.isRemote || !isNether(world)) return;
    for (int dx = 0; dx <= 1; dx++) for (int dz = 0; dz <= 1; dz++) {
      Chunk chunk = world.getChunkProvider().getLoadedChunk(event.getChunkX() + dx, event.getChunkZ() + dz);
      if (chunk != null) apply(world, chunk);
    }
  }

  @SubscribeEvent public void click(PlayerInteractEvent.LeftClickBlock event) {
    if (!protects(event.getWorld(), event.getPos())) return;
    event.setUseBlock(Event.Result.DENY);
    event.setUseItem(Event.Result.DENY);
    event.setCanceled(true);
  }

  @SubscribeEvent public void breaking(BlockEvent.BreakEvent event) {
    if (protects(event.getWorld(), event.getPos())) event.setCanceled(true);
  }
}
