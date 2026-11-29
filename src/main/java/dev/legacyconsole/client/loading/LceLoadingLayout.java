package dev.legacyconsole.client.loading;

/** FullscreenProgress720 and skin.swf::FJ_ProgressBar_Loading coordinates. */
public final class LceLoadingLayout {
  public static final long TIP_INTERVAL_MS = 7000;

  public static final class Bounds {
    public final float x;

    public float x() {
      return x;
    }

    public final float y;

    public float y() {
      return y;
    }

    public final float width;

    public float width() {
      return width;
    }

    public final float height;

    public float height() {
      return height;
    }

    public Bounds(float x, float y, float width, float height) {
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
    }

    @Override
    public boolean equals(Object value) {
      if (!(value instanceof Bounds)) return false;
      Bounds other = (Bounds) value;
      return java.util.Objects.equals(x, other.x)
          && java.util.Objects.equals(y, other.y)
          && java.util.Objects.equals(width, other.width)
          && java.util.Objects.equals(height, other.height);
    }

    @Override
    public int hashCode() {
      return java.util.Objects.hash(x, y, width, height);
    }
  }

  private LceLoadingLayout() {}

  public static float progress(float value) {
    return Float.isFinite(value) ? Math.max(0, Math.min(1, value)) : 0;
  }

  public static Bounds bar(int width, int height) {
    return project(width, height, 320, 390, 640, 20);
  }

  public static Bounds fill(int width, int height, float progress) {
    return project(width, height, 322, 392, 636 * progress(progress), 16);
  }

  public static Bounds tips(int width, int height) {
    return project(width, height, 240, 510, 800, 110);
  }

  public static Bounds project(int width, int height, float x, float y, float w, float h) {
    float scale = dev.legacyconsole.client.ui.LceViewport.scale(width, height);
    return new Bounds(
        dev.legacyconsole.client.ui.LceViewport.x(width, height, x),
        dev.legacyconsole.client.ui.LceViewport.y(width, height, y),
        w * scale,
        h * scale);
  }
}
