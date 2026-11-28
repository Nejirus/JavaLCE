package dev.legacyconsole.client.input;

/** Orbis_Minecraft.cpp: SetKeyRepeatRate(0.3f, 0.2f); Minecraft.cpp prefers Left Scroll. */
public final class HotbarRepeater {
  private static final long DELAY = 300_000_000L, INTERVAL = 200_000_000L;
  private final boolean[] held = new boolean[2];
  private final long[] next = {Long.MAX_VALUE, Long.MAX_VALUE};

  /** Native wheel direction: positive selects left, negative selects right. */
  public int tick(long now, boolean left, boolean right, boolean gameplay) {
    boolean previous = pulse(0, now, left, gameplay);
    boolean following = pulse(1, now, right, gameplay);
    return previous ? 1 : following ? -1 : 0;
  }

  private boolean pulse(int button, long now, boolean down, boolean gameplay) {
    if (!down || !gameplay) {
      held[button] = down;
      next[button] = Long.MAX_VALUE;
      return false;
    }
    if (!held[button]) {
      held[button] = true;
      next[button] = now + DELAY;
      return true;
    }
    if (now < next[button]) return false;
    next[button] = now + INTERVAL;
    return true;
  }

  public void clear() {
    held[0] = held[1] = false;
    next[0] = next[1] = Long.MAX_VALUE;
  }
}
