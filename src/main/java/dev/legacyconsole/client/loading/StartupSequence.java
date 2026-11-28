package dev.legacyconsole.client.loading;

/** Intro720's PC/PS4 labels: ESRB 1..261, Mojang 262..355, 4J 356..455, at 30 fps. */
public final class StartupSequence {
  public static final int[] LENGTHS = {261, 94, 100};
  public static final String[] LOGOS = {"rating", "mojang", "4j"};
  public static final long DURATION_MS = (455000L + 29) / 30;

  private StartupSequence() {}

  public static int stage(long milliseconds) {
    long frame = Math.max(0, milliseconds) * 30 / 1000;
    for (int i = 0; i < LENGTHS.length; i++) {
      if (frame < LENGTHS[i]) return i;
      frame -= LENGTHS[i];
    }
    return 3;
  }

  public static float opacity(long milliseconds) {
    long frame = Math.max(0, milliseconds) * 30 / 1000;
    for (int i = 0; i < LENGTHS.length; i++) {
      int length = LENGTHS[i];
      if (frame < length)
        return Math.max(
            0,
            Math.min(
                1,
                i == LENGTHS.length - 1
                    ? frame / 9f
                    : Math.min(frame / 9f, (length - 1 - frame) / 9f)));
      frame -= length;
    }
    return 1;
  }

  /** Retain 4J at full opacity after the timed intro or when the intro is skipped. */
  public static int logoStage(long milliseconds, boolean skipped) {
    return skipped ? LOGOS.length - 1 : Math.min(LOGOS.length - 1, stage(milliseconds));
  }
}
