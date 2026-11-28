package dev.legacyconsole.client;

/** Gui.cpp's per-render animated-character display timer (30 frames, 5 when flying). */
public final class LcePaperDollState {
  private int remaining;

  public boolean frame(boolean gui, boolean sneaking, boolean sprinting, boolean flying) {
    if (!gui) remaining = 0;
    else if (sneaking || sprinting) remaining = 30;
    else if (flying) remaining = 5;
    else if (remaining > 0) --remaining;
    return gui && (sneaking || sprinting || flying || remaining > 0);
  }
}
