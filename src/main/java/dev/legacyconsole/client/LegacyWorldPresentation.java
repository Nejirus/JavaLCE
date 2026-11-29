package dev.legacyconsole.client;

import dev.legacyconsole.worldgen.LegacyWorldType;
import net.minecraft.client.Minecraft;

public final class LegacyWorldPresentation {
  private LegacyWorldPresentation() {}

  public static boolean finiteOverworld() {
    return LegacyWorldType.isOverworld(Minecraft.getMinecraft().world);
  }
}
