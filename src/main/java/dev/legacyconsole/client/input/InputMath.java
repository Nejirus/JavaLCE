package dev.legacyconsole.client.input;

public final class InputMath {
  private InputMath() {}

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

  public static float strafe(float strafe, boolean sprinting, boolean enabled) {
    return enabled && sprinting ? 0 : strafe;
  }

  public static float clamp(float value, float low, float high) {
    return Math.max(low, Math.min(high, value));
  }
}
