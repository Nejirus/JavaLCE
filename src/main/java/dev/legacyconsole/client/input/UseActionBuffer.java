package dev.legacyconsole.client.input;

/** LCE's two-second held-use delay after waking; releasing Use permits a fresh press. */
public final class UseActionBuffer {
  private int remaining;

  public void arm() {
    remaining = 40;
  }

  public boolean tick(boolean held) {
    if (!held) {
      clear();
      return false;
    }
    if (remaining <= 0) return false;
    remaining--;
    return true;
  }

  public void clear() {
    remaining = 0;
  }
}
