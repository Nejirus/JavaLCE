package dev.legacyconsole.client.ui;

/** Native PS4 information rules, separated from the Minecraft rendering adapter. */
public final class Ps4InformationLayout {
  private Ps4InformationLayout() {}

  public static final int SELECTED_TICKS = 60, FADE_TICKS = 20, MAX_SELECTED_LINES = 5;

  public static final class Hotbar {
    public final float x;

    public float x() {
      return x;
    }

    public final float y;

    public float y() {
      return y;
    }

    public final float scale;

    public float scale() {
      return scale;
    }

    public final float width;

    public float width() {
      return width;
    }

    public final float height;

    public float height() {
      return height;
    }

    public Hotbar(float x, float y, float scale, float width, float height) {
      this.x = x;
      this.y = y;
      this.scale = scale;
      this.width = width;
      this.height = height;
    }

    @Override
    public boolean equals(Object value) {
      if (!(value instanceof Hotbar)) return false;
      Hotbar other = (Hotbar) value;
      return java.util.Objects.equals(x, other.x)
          && java.util.Objects.equals(y, other.y)
          && java.util.Objects.equals(scale, other.scale)
          && java.util.Objects.equals(width, other.width)
          && java.util.Objects.equals(height, other.height);
    }

    @Override
    public int hashCode() {
      return java.util.Objects.hash(x, y, scale, width, height);
    }
  }

  /** SelectedLabel is outside the HUD's three size frames in HUD1080.fui. */
  public static float selectedScale(int width, int height) {
    return Ps4Information.DATA.selected_label.font_size
        / 10
        * Math.min(width / 1920f, height / 1080f);
  }

  /** 0x81dfa0: stack upward from Effect1; compress after seven normal bars. */
  public static float effectY(int index, int count, float first, float second, float seventh) {
    first = (int) first;
    second = (int) second;
    seventh = (int) seventh;
    float step = count > 7 ? Math.round((first - seventh) / (count - 1)) : first - second;
    return first - index * step;
  }

  public static float effectAlpha(int ticks) {
    if (ticks >= 200) return 1;
    return net.minecraft.util.math.MathHelper.clamp(ticks / 10f / 5f * .5f, 0, .5f)
        + net.minecraft.util.math.MathHelper.cos(ticks * (float) Math.PI / 5f)
            * net.minecraft.util.math.MathHelper.clamp((10 - ticks / 20) / 10f * .25f, 0, .25f);
  }
  /** Java viewport adapter: reserve the crosshair's rendered area. */
  public static float crosshairClearance(int displayHeight, int size) {
    int index = Math.max(0, Math.min(2, size));
    boolean hd = displayHeight >= 1080;
    return (hd ? new float[] {44, 68, 102} : new float[] {30, 45, 68})[index] / (hd ? 6f : 4f)
        + 16 * Ps4UiScale.factor(index);
  }

  public static Hotbar hotbar(
      int width,
      int height,
      float bottom,
      float desiredScale,
      int textWidth,
      int lines,
      float clearance) {
    float safe = clearance + 3 * Math.min(width / 1920f, height / 1080f), top = height / 2f + safe;
    float textHeight = Math.max(1, lines) * 10;
    // FJ_Label's normal SetText path restores its label properties and the
    // authored text scale. HUD spacing does not reduce its font size.
    // Retain the Java width safeguard for unusually long custom item names.
    float scale = Math.min(desiredScale, (width * .9f) / Math.max(1, textWidth));
    scale = Math.max(.01f, scale);
    float w = textWidth * scale, h = textHeight * scale;
    if (h > bottom - top) bottom = Math.min(bottom, height / 2f - safe);
    return new Hotbar((width - w) / 2, bottom - h, scale, w, h);
  }

  public static String duration(int ticks) {
    int seconds = Math.max(0, ticks / 20);
    return Math.min(99, seconds / 60) + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
  }
}
