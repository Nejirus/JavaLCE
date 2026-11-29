package dev.legacyconsole.client.ui;

/** FJ_TradingMenu::positionOfferDescription, mcps4155 0x67cb40. */
final class Ps4TradingLayout {
  private Ps4TradingLayout() {}

  /** FJ_TradingMenu::bind / moveSelection, 0x67bf70 / 0x67c790. */
  static float[] selection(
      float rowX, float rowY, int cellSize, float width, float height, int column) {
    return new float[] {
      rowX - round((width - cellSize) * .5f) + cellSize * column,
      rowY - round((height - cellSize) * .5f)
    };
  }

  /** Native Mth::round, 0x32a2e0: promote to double, add 0.5, floor. */
  private static float round(float value) {
    return (float) Math.floor((double) value + .5);
  }

  static float[] description(
      float x,
      float y,
      float selectorWidth,
      float selectorHeight,
      int column,
      int columns,
      float width,
      float height) {
    return new float[] {
      round(column < columns / 2 ? x + selectorWidth * 1.1f : x - width - selectorWidth * .1f),
      round(y + selectorHeight * .5f - height * .5f)
    };
  }
}
