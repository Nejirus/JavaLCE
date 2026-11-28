package dev.legacyconsole.client.ui;

import java.util.function.DoubleUnaryOperator;
import net.minecraft.client.settings.GameSettings;

/** Reach an actual native slider value when a 5% nudge snaps back to its origin. */
final class NativeOptionStep {
  private NativeOptionStep() {}

  static float next(GameSettings.Options option, float current, int direction) {
    return next(option.name(), current, direction,
        v -> option.normalizeValue((float) v), v -> option.denormalizeValue((float) v));
  }

  static float next(String name, float current, int direction,
      DoubleUnaryOperator normalize, DoubleUnaryOperator denormalize) {
    if (direction == 0) return current;
    int sign = direction > 0 ? 1 : -1;
    // G5's setters quantize these again after Options.denormalizeValue. Use
    // their real allowed values, preserving native shader incompatibility checks.
    int[] values = name.equals("AA_LEVEL") ? new int[] {0, 2, 4, 6, 8, 12, 16}
        : name.equals("AF_LEVEL") ? new int[] {1, 2, 4, 8, 16} : null;
    if (values != null) {
      if (sign > 0) {
        for (int value : values) if (value > current) return value;
      } else {
        for (int i = values.length - 1; i >= 0; i--)
          if (values[i] < current) return values[i];
      }
      return current;
    }
    double origin = normalize.applyAsDouble(current);
    for (int n = 1; n <= 20; n++) {
      double position = Math.max(0, Math.min(1, origin + sign * n / 20.0));
      float candidate = (float) denormalize.applyAsDouble(position);
      if (sign * (candidate - current) > 0) return candidate;
      if (position == 0 || position == 1) break;
    }
    return current;
  }
}
