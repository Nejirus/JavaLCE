package dev.legacyconsole.client.input;

/** UIController.h / UIController::Tick: 300 ms before repeating, then every 100 ms. */
public final class MenuRepeater {
  private int held;
  private long next;

  public boolean tick(long now, int direction) {
    if (direction == 0) {
      clear();
      return false;
    }
    if (direction != held) {
      held = direction;
      next = now + 300_000_000L;
      return true;
    }
    if (now < next) return false;
    next = now + 100_000_000L;
    return true;
  }

  public void clear() {
    held = 0;
    next = 0;
  }
}
