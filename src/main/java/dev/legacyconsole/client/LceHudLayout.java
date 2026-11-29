package dev.legacyconsole.client;

/** HUD720/HUD1080 ScaleSmall/ScaleNormal/ScaleLarge display lists and 5% safe zone. */
public final class LceHudLayout {
  public static final float PIXEL = 1.5f, WIDTH = 182 * PIXEL;
  public final float x, rootY, hotbarY, factor, width;

  public LceHudLayout(int width, int height, int displayHeight, int scale, int extraLift) {
    this(width, height, displayHeight, scale, extraLift, 1);
  }

  public LceHudLayout(
      int width, int height, int displayHeight, int scale, int extraLift, int size) {
    int index = Math.max(0, Math.min(2, size));
    // A manually enlarged Java GUI can be narrower than the source HUD preset.
    // Keep the original preset when it fits, and fit its geometry inside LCE's 5% safe zone.
    factor = Math.min(factor(index), width * .9f / WIDTH);
    float sourceHeight = displayHeight >= 1080 ? 1080 : 720;
    float sourceY =
        (sourceHeight == 1080 ? new float[] {851, 775, 698} : new float[] {567, 516, 476.3f})
            [index];
    rootY =
        Math.min((sourceY / sourceHeight - .05f) * height, height * .95f - 73.5f * factor)
            - extraLift;
    this.width = WIDTH * factor;
    x = (width - this.width) / 2f;
    hotbarY = rootY + 42 * factor;
  }

  public float slotX(int slot) {
    return x + (slot * 30 + 4.5f) * factor;
  }

  public float slotY() {
    return hotbarY + 4.5f * factor;
  }

  public static float factor(int size) {
    return new float[] {2f / 3, 1, 4f / 3}[Math.max(0, Math.min(2, size))];
  }
}
