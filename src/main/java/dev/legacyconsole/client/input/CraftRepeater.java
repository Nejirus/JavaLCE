package dev.legacyconsole.client.input;

/** Delayed repeats are bound to the recipe that received the initial press. */
public final class CraftRepeater {
  public static final int DELAY = 8, INTERVAL = 2;
  private boolean armed;
  private long recipe;
  private int next;

  public void press(long recipe, int tick) {
    this.recipe = recipe;
    next = tick + DELAY;
    armed = true;
  }

  public void cancel() {
    armed = false;
  }

  public boolean repeat(boolean held, long recipe, int tick) {
    if (!held || this.recipe != recipe) {
      cancel();
      return false;
    }
    if (!armed || tick < next) return false;
    next = tick + INTERVAL;
    return true;
  }
}
