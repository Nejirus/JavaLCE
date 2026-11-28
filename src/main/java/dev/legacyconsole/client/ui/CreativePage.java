package dev.legacyconsole.client.ui;

/** Java translation of LCE TabSpec's 5x10 grid and UIScene_CreativeMenu::ScrollBar. */
public final class CreativePage {
  public static final int ROWS = 5, COLUMNS = 10, SIZE = ROWS * COLUMNS;

  private CreativePage() {}

  public static int count(int items) {
    return Math.max(1, (items + SIZE - 1) / SIZE);
  }

  public static int at(float position, int items) {
    return Math.round(Math.max(0, Math.min(1, position)) * (count(items) - 1));
  }
}
