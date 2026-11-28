package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ClientConfig;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** 720p scenes /2 and 1080p scenes /3 share a 640x360 logical console canvas. */
public final class ConsoleDisplayScale {
  private static final Field WIDTH = field("scaledWidth", "field_78333_a");
  private static final Field HEIGHT = field("scaledHeight", "field_78331_b");
  private static final Field WIDTH_D = field("scaledWidthD", "field_78332_c");
  private static final Field HEIGHT_D = field("scaledHeightD", "field_78329_d");
  private static final Field FACTOR = field("scaleFactor", "field_78330_e");

  private ConsoleDisplayScale() {}

  private static Field field(String... names) {
    return ReflectionHelper.findField(ScaledResolution.class, names);
  }

  public static int automaticFactor(int width, int height) {
    return Math.max(1, Math.min(width / 640, height / 360));
  }

  /** Called at the end of ScaledResolution's constructor, including OptiFine's version. */
  public static void apply(ScaledResolution scaled, Minecraft game) {
    if (!ClientConfig.consoleMenus || game.gameSettings.guiScale != 0) return;
    int factor = automaticFactor(game.displayWidth, game.displayHeight);
    double width = game.displayWidth / (double) factor;
    double height = game.displayHeight / (double) factor;
    try {
      FACTOR.setInt(scaled, factor);
      WIDTH_D.setDouble(scaled, width);
      HEIGHT_D.setDouble(scaled, height);
      WIDTH.setInt(scaled, (int) Math.ceil(width));
      HEIGHT.setInt(scaled, (int) Math.ceil(height));
    } catch (IllegalAccessException error) {
      throw new IllegalStateException("Cannot apply console resolution scaling", error);
    }
  }
}
