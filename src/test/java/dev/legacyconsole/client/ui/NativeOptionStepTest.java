package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import java.util.function.DoubleUnaryOperator;
import net.minecraft.client.settings.GameSettings;
import org.junit.Test;

public class NativeOptionStepTest {
  @Test public void nativeMipmapLevelsReachEveryLevelInBothDirections() {
    float value = 0;
    for (int level = 1; level <= 4; level++) {
      value = NativeOptionStep.next(GameSettings.Options.MIPMAP_LEVELS, value, 1);
      assertEquals(level, value, 0);
    }
    for (int level = 3; level >= 0; level--) {
      value = NativeOptionStep.next(GameSettings.Options.MIPMAP_LEVELS, value, -1);
      assertEquals(level, value, 0);
    }
  }

  @Test public void optionalG5MipmapTypeReachesTrilinearAndBack() {
    float value = 0;
    for (int type = 1; type <= 3; type++) {
      value = NativeOptionStep.next("MIPMAP_TYPE", value, 1, v -> v / 3, v -> Math.round(v * 3));
      assertEquals(type, value, 0);
    }
    for (int type = 2; type >= 0; type--) {
      value = NativeOptionStep.next("MIPMAP_TYPE", value, -1, v -> v / 3, v -> Math.round(v * 3));
      assertEquals(type, value, 0);
    }
  }

  @Test public void continuousBrightnessKeepsItsFivePercentNudge() {
    assertEquals(.55f, NativeOptionStep.next(GameSettings.Options.GAMMA, .5f, 1), .000001f);
    assertEquals(.45f, NativeOptionStep.next(GameSettings.Options.GAMMA, .5f, -1), .000001f);
  }

  private void allowedValues(String name, int[] values) {
    DoubleUnaryOperator identity = v -> v;
    for (int i = 0; i < values.length; i++) {
      assertEquals(values[Math.min(i + 1, values.length - 1)],
          NativeOptionStep.next(name, values[i], 1, identity, identity), 0);
      assertEquals(values[Math.max(i - 1, 0)],
          NativeOptionStep.next(name, values[i], -1, identity, identity), 0);
    }
  }

  @Test public void antialiasingSkipsValuesRejectedByG5() {
    allowedValues("AA_LEVEL", new int[] {0, 2, 4, 6, 8, 12, 16});
  }

  @Test public void anisotropicFilteringUsesG5PowersOfTwo() {
    allowedValues("AF_LEVEL", new int[] {1, 2, 4, 8, 16});
  }

  @Test public void endpointsStayClampedAndZeroDirectionDoesNothing() {
    assertEquals(4, NativeOptionStep.next(GameSettings.Options.MIPMAP_LEVELS, 4, 1), 0);
    assertEquals(0, NativeOptionStep.next(GameSettings.Options.MIPMAP_LEVELS, 0, -1), 0);
    assertEquals(2, NativeOptionStep.next(GameSettings.Options.MIPMAP_LEVELS, 2, 0), 0);
    assertEquals(1, NativeOptionStep.next(GameSettings.Options.GAMMA, 1, 1), 0);
    assertEquals(0, NativeOptionStep.next(GameSettings.Options.GAMMA, 0, -1), 0);
  }
}
