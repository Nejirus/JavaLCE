package dev.legacyconsole.client.ui;

/** Track semantic selection, not rebuilt widget objects or their first draw. */
public final class MenuHoverSound {
  public static final int NONE = Integer.MIN_VALUE;
  private Object screen;
  private int selected = NONE;

  public void reset() {
    screen = null;
    selected = NONE;
  }

  public boolean observe(Object owner, int next, boolean pointerInput) {
    if (screen != owner) {
      screen = owner;
      selected = next;
      return false; // UIScene::_handleInitFocus is silent.
    }
    boolean changed = next != selected;
    selected = next;
    return pointerInput && next != NONE && changed;
  }
}
