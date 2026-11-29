package dev.legacyconsole.client.ui;
/** Native pointer/HTML panel sizing; glyph height is the first character's rendered extent. */
public final class Ps4PointerPanelLayout {
  private Ps4PointerPanelLayout() {}

  public static final class Panel {
    final float width, height, textX, textY;

    Panel(float width, float height, float textX, float textY) {
      this.width = width;
      this.height = height;
      this.textX = textX;
      this.textY = textY;
    }
  }

  public static Panel layout(
      float textWidth, float textHeight, float glyphHeight, boolean trading) {
    int glyph = (int) glyphHeight;
    return new Panel(
        Math.round(textWidth + glyph * .8f),
        textHeight + glyph,
        Math.round(glyph * .35f),
        trading ? glyph / 2 : Math.round(glyph * .5f));
  }
}
