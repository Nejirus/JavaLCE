package dev.legacyconsole.client;

import java.util.Random;

/** Common/Audio/SoundEngine.cpp: shared PS3/PS4 overworld range and GetRandomishTrack. */
public final class LceMusicPlaylist {
  static final String[] TRACKS = {
    "calm1",
    "calm2",
    "calm3",
    "hal1",
    "hal2",
    "hal3",
    "hal4",
    "nuance1",
    "nuance2",
    "creative1",
    "creative2",
    "creative3",
    "creative4",
    "creative5",
    "creative6",
    "menu1",
    "menu2",
    "menu3",
    "menu4",
    "piano1",
    "piano2",
    "piano3",
    "nether1",
    "nether2",
    "nether3",
    "nether4",
    "the_end_dragon_alive"
  };
  private final boolean[] heard = new boolean[TRACKS.length];
  private final Random random;
  private int delay;

  public LceMusicPlaylist(Random random) {
    this.random = random;
  }

  public String next(int dimension) {
    if (dimension == 1) return TRACKS[26];
    int first = dimension == -1 ? 22 : 0;
    int last = dimension == -1 ? 25 : 21;
    boolean all = true;
    for (int i = first; i <= last; i++)
      if (!heard[i]) {
        all = false;
        break;
      }
    if (all) for (int i = first; i <= last; i++) heard[i] = false;
    int track = first;
    // Keep the source's bounded retry, including occasional repeats.
    for (int i = 0; i <= (last - first) / 2; i++) {
      track = first + random.nextInt(last - first + 1);
      if (!heard[track]) {
        heard[track] = true;
        break;
      }
    }
    return TRACKS[track];
  }

  public void changedDimension() {
    delay = 0;
  }

  public void completed() {
    delay = random.nextInt(20 * 60 * 3);
  }

  public boolean ready() {
    return ready(1);
  }

  public boolean ready(int sourceFrames) {
    if (delay > 0) {
      delay = Math.max(0, delay - sourceFrames);
      return false;
    }
    return true;
  }

  public static String asset(String track) {
    if (track.startsWith("creative")) return "music/game/creative/" + track;
    if (track.startsWith("menu")) return "music/menu/" + track;
    if (track.startsWith("nether")) return "music/game/nether/" + track;
    if (track.equals("the_end_dragon_alive")) return "music/game/end/boss";
    return "music/game/" + track;
  }
}
