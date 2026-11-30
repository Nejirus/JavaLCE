package dev.legacyconsole.client.input;

public final class InputMath {
  private static final int LCE_AXIS_DEADZONE = 10000;
  private static final int LCE_AXIS_MAX = 32767;

  private InputMath() {}

  /** Orbis 4J_Input removes the dead zone and rescales each signed axis independently. */
  static float lceMovementAxis(float value) {
    int axis = Math.round(clamp(value, -1, 1) * LCE_AXIS_MAX);
    int range = LCE_AXIS_MAX - LCE_AXIS_DEADZONE;
    if (axis > LCE_AXIS_DEADZONE) return (axis - LCE_AXIS_DEADZONE) / (float) range;
    if (axis < -LCE_AXIS_DEADZONE) return (axis + LCE_AXIS_DEADZONE) / (float) range;
    return 0;
  }

  static float[] lceMovementStick(float x, float sdlY) {
    return new float[] {lceMovementAxis(x), lceMovementAxis(-sdlY)};
  }

  /** SDL reports positive Y downward; gameplay and menu math use positive Y upward. */
  public static float[] sdlStick(float x, float y, float deadzone) {
    return radial(x, -y, deadzone);
  }

  public static float[] radial(float x, float y, float deadzone) {
    float length = (float) Math.sqrt(x * x + y * y);
    if (length <= deadzone || length == 0) return new float[] {0, 0};
    float scale = Math.min(1, (length - deadzone) / (1 - deadzone)) / length;
    return new float[] {x * scale, y * scale};
  }

  public static float clamp(float value, float low, float high) {
    return Math.max(low, Math.min(high, value));
  }
}
