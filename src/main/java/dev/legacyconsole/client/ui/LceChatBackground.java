package dev.legacyconsole.client.ui;

/** 1.17.1 HUD720/1080 Label1Background: full viewport width and authored RGB 51. */
public final class LceChatBackground {
  public static final class Span {
    private final int left, right;

    public Span(int left, int right) {
      this.left = left;
      this.right = right;
    }

    public int left() {
      return left;
    }

    public int right() {
      return right;
    }

    @Override
    public boolean equals(Object other) {
      return other instanceof Span && left == ((Span) other).left && right == ((Span) other).right;
    }

    @Override
    public int hashCode() {
      return java.util.Objects.hash(left, right);
    }
  }

  private LceChatBackground() {}

  public static Span span(int screenWidth, float translatedX, float scale) {
    return new Span(
        (int) Math.floor(-translatedX / scale),
        (int) Math.ceil((screenWidth - translatedX) / scale));
  }

  public static int color(int nativeColor) {
    return (nativeColor & 0xff000000) | 0x333333;
  }
}
