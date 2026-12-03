package dev.legacyconsole.client;

import dev.legacyconsole.worldgen.LegacyWorldType;
import net.minecraft.client.Minecraft;

public final class LegacyWorldPresentation {
  private LegacyWorldPresentation() {}

  public static boolean finiteWorld() {
    return finiteOverworld()
        || dev.legacyconsole.worldgen.LegacyNetherBorder.isNether(Minecraft.getMinecraft().world);
  }

  public static boolean finiteOverworld() {
    return LegacyWorldType.isOverworld(Minecraft.getMinecraft().world);
  }
}
