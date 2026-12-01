package dev.legacyconsole.worldgen;

import com.google.gson.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import net.minecraft.init.Bootstrap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.*;

/** Optional native-oracle fixture; never included in a release JAR. */
public final class GroundAudit {
  private static final Gson JSON = new Gson();
  private static int base, mode, salt;

  public static final class GroundWorld extends World {
    private GroundWorld() {
      super(null, null, null, null, false);
    }

    @Override
    protected IChunkProvider createChunkProvider() {
      return null;
    }

    @Override
    protected boolean isChunkLoaded(int x, int z, boolean allowEmpty) {
      return true;
    }

    @Override
    public BlockPos getTopSolidOrLiquidBlock(BlockPos position) {
      int relief = mode == 0 ? 0 : ((position.getX() * 13 + position.getZ() * 17 + salt) & 31);
      return new BlockPos(position.getX(), base + relief, position.getZ());
    }
  }

  private static void set(Object target, String name, Object value) throws Exception {
    for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
        return;
      } catch (NoSuchFieldException ignored) {
      }
    }
    throw new NoSuchFieldException(name);
  }

  private static int[] coordinates(StructureBoundingBox box) {
    return new int[] {box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ};
  }

  private static StructureBoundingBox bounds(JsonArray values) {
    return new StructureBoundingBox(
        values.get(0).getAsInt(), values.get(1).getAsInt(), values.get(2).getAsInt(),
        values.get(3).getAsInt(), values.get(4).getAsInt(), values.get(5).getAsInt());
  }

  public static void main(String[] args) throws Exception {
    Bootstrap.register();
    Field field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
    field.setAccessible(true);
    sun.misc.Unsafe unsafe = (sun.misc.Unsafe) field.get(null);
    // Only surface-height queries and the provider are used; no chunks/server are constructed.
    GroundWorld world = (GroundWorld) unsafe.allocateInstance(GroundWorld.class);
    set(world, "provider", new WorldProviderSurface() {
      @Override
      public int getAverageGroundLevel() {
        return 64;
      }
    });
    Method village = StructureVillagePieces.Village.class.getDeclaredMethod(
        "getAverageGroundLevel", World.class, StructureBoundingBox.class);
    village.setAccessible(true);
    Method temple = Class.forName(
        "net.minecraft.world.gen.structure.ComponentScatteredFeaturePieces$Feature")
        .getDeclaredMethod("offsetToAverageGroundLevel", World.class, StructureBoundingBox.class, int.class);
    temple.setAccessible(true);

    JsonArray cases = new JsonParser().parse(new String(
        Files.readAllBytes(Paths.get(args[0])), StandardCharsets.UTF_8)).getAsJsonArray();
    JsonArray results = new JsonArray();
    for (JsonElement element : cases) {
      JsonObject input = element.getAsJsonObject();
      base = input.get("base").getAsInt();
      mode = input.get("mode").getAsInt();
      salt = input.get("salt").getAsInt();
      StructureBoundingBox clip = bounds(input.getAsJsonArray("clip"));
      StructureComponent piece = new StructureVillagePieces.House4Garden();
      set(piece, "boundingBox", bounds(input.getAsJsonArray("box")));
      JsonObject result = new JsonObject();
      result.addProperty("village", (Integer) village.invoke(piece, world, clip));

      piece = new ComponentScatteredFeaturePieces.JunglePyramid();
      set(piece, "boundingBox", bounds(input.getAsJsonArray("box")));
      set(piece, "horizontalPos", -1);
      boolean accepted = (Boolean) temple.invoke(piece, world, clip, input.get("offset").getAsInt());
      result.addProperty("temple", accepted);
      result.add("templeBox", JSON.toJsonTree(coordinates(piece.getBoundingBox())));
      results.add(result);
    }
    Files.write(Paths.get(args[1]), JSON.toJson(results).getBytes(StandardCharsets.UTF_8));
    System.out.println("GROUND CASES " + results.size());
  }
}
