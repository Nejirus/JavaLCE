package dev.legacyconsole.client.ui;

/** Bridge PS4's persistent controller selection to Java's mouse/keyboard input. */
public final class Ps4MenuInputFocus {
  private boolean keyboard, observed;
  private int mouseX, mouseY;

  public void observe(int x, int y) {
    if (observed && (mouseX != x || mouseY != y)) keyboard = false;
    mouseX = x;
    mouseY = y;
    observed = true;
  }

  public void keyboard() {
    keyboard = true;
  }

  public void mouse() {
    keyboard = false;
  }

  public boolean focused(boolean controller, boolean hovered) {
    return controller || keyboard || hovered;
  }
}
