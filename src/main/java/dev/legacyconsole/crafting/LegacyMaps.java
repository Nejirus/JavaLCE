package dev.legacyconsole.crafting;

import dev.legacyconsole.worldgen.*;
import java.util.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.chunk.*;
import net.minecraft.world.storage.*;

/** Legacy-only map creation/sampling; existing Java worlds retain the native map grid. */
public final class LegacyMaps extends WorldSavedData {
  private static final String ID = "legacyconsole_map_history";
  private final Set<String> opened = new HashSet<>();
  private static java.lang.ref.WeakReference<Chunk> empty = new java.lang.ref.WeakReference<>(null);

  public LegacyMaps() {
    super(ID);
  }

  public LegacyMaps(String name) {
    super(name);
  }

  private static LegacyMaps history(World world) {
    LegacyMaps data = (LegacyMaps) world.getPerWorldStorage().getOrLoadData(LegacyMaps.class, ID);
    if (data == null) {
      data = new LegacyMaps();
      world.getPerWorldStorage().setData(ID, data);
    }
    return data;
  }

  public static int center(double coordinate, int scale) {
    if (scale < 0 || scale > 4) throw new IllegalArgumentException("Map scale outside 0..4");
    int width = 128 << scale;
    double tile = coordinate / width;
    return scale < 3
        ? (int) Math.floor(tile) * width + width / 2
        : (int) (Math.copySign(Math.floor(Math.abs(tile) + .5), tile) * width);
  }

  public static ItemStack open(
      World world,
      double x,
      double z,
      byte scale,
      boolean tracking,
      boolean unlimited,
      EntityPlayer player) {
    if (LegacyWorldType.isOverworld(world) && !world.isRemote) {
      LegacyMaps data = history(world);
      scale = (byte) (data.opened.contains(player.getUniqueID().toString()) ? 0 : 3);
      data.markOpened(player);
    }
    return ItemMap.setupNewMap(world, x, z, scale, tracking, unlimited);
  }

  private void markOpened(EntityPlayer player) {
    if (opened.add(player.getUniqueID().toString())) markDirty();
  }

  public static void observed(EntityPlayer player) {
    if (LegacyWorldType.isOverworld(player.world) && !player.world.isRemote)
      history(player.world).markOpened(player);
  }

  public static void calculateCenter(MapData data, double x, double z, int scale, World world) {
    if (LegacyWorldType.isOverworld(world)) {
      data.xCenter = center(x, scale);
      data.zCenter = center(z, scale);
    } else data.calculateMapCenter(x, z, scale);
  }

  public static Chunk sample(World world, BlockPos pos) {
    if (LegacyWorldType.isOverworld(world)
        && !LegacyWorldSettings.parse(world.getWorldInfo().getGeneratorOptions())
            .size
            .containsBlock(pos.getX(), pos.getZ())) {
      Chunk chunk = empty.get();
      if (chunk == null || chunk.getWorld() != world) {
        chunk = new EmptySample(world);
        empty = new java.lang.ref.WeakReference<>(chunk);
      }
      return chunk;
    }
    return world.getChunkFromBlockCoords(pos);
  }
  /** Minecraft's EmptyChunk is client-only in 1.11; the server sampler needs only this contract. */
  private static final class EmptySample extends Chunk {
    EmptySample(World world) {
      super(world, 0, 0);
    }

    @Override
    public boolean isEmpty() {
      return true;
    }
  }

  @Override
  public void readFromNBT(NBTTagCompound tag) {
    opened.clear();
    NBTTagList list = tag.getTagList("Players", 8);
    for (int i = 0; i < list.tagCount(); i++) opened.add(list.getStringTagAt(i));
  }

  @Override
  public NBTTagCompound writeToNBT(NBTTagCompound tag) {
    NBTTagList list = new NBTTagList();
    for (String player : new TreeSet<>(opened)) list.appendTag(new NBTTagString(player));
    tag.setTag("Players", list);
    return tag;
  }
}
