package dev.legacyconsole.worldgen;

import java.lang.reflect.Constructor;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.world.gen.structure.*;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** mcps4155 fortress weight order, piece limits and finite-world boxes. */
public final class Ps4NetherStructures {
  private static final ThreadLocal<Ps4WorldSize> SIZE = new ThreadLocal<>();
  private Ps4NetherStructures() {}

  static <T> T build(Ps4WorldSize size, Supplier<T> action) {
    Ps4WorldSize old = SIZE.get();SIZE.set(size);
    try {return action.get();}
    finally {if (old == null) SIZE.remove();else SIZE.set(old);}
  }

  public static boolean bounds(StructureBoundingBox box) {
    Ps4WorldSize size = SIZE.get();
    if (box == null || box.minY <= 10) return false;
    if (size == null) return true;
    // Piece factories divide before converting to blocks; terrain rounds its
    // independent chunk extent upwards. Small therefore has a tighter piece limit.
    int half = (size.blocks / 16 / size.netherScale << 4) / 2;
    return box.minX > 1 - half && box.minZ > 1 - half
        && box.maxX < half - 1 && box.maxZ < half - 1;
  }

  public static void configure(StructureNetherBridgePieces.Start start) {
    if (SIZE.get() == null) return;
    start.primaryWeights = weights(start.primaryWeights, new int[] {0,1,4,5,2,3}, new int[] {30,10,15,15,10,10});
    start.secondaryWeights = weights(start.secondaryWeights, new int[] {6,0,1,2,3,4,5}, new int[] {30,25,15,5,5,10,7});
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static List weights(List original, int[] order, int[] weights) {
    List result = new ArrayList();
    for (int i = 0;i < order.length;i++) {
      Object source = original.get(order[i]);Class type = source.getClass();
      try {
        Constructor constructor = type.getDeclaredConstructor(Class.class,int.class,int.class,boolean.class);
        constructor.setAccessible(true);
        result.add(constructor.newInstance(
            ReflectionHelper.getPrivateValue(type,source,"weightClass","field_78828_a"),weights[i],
            ReflectionHelper.getPrivateValue(type,source,"maxPlaceCount","field_78824_d"),
            ReflectionHelper.getPrivateValue(type,source,"allowInRow","field_78825_e")));
      } catch (ReflectiveOperationException error) {throw new IllegalStateException("Cannot build PS4 fortress weights",error);}
    }
    return result;
  }
}
