package dev.legacyconsole.client.input;

/** UIController counts presented frames, not the 20-Hz world ticks. */
public final class MenuInputBuffer {
  private int remaining;
  private boolean confirmHeld, pending;

  public void arm(boolean confirm) {
    remaining = 10;
    pending = true;
    confirmHeld = confirm;
  }

  public boolean tick(boolean confirm) {
    if (!confirm) confirmHeld = false;
    return pending;
  }

  /** CheckMenuDisplayed clears on the frame after its countdown reaches zero. */
  public void framePresented() {
    if (!pending) return;
    if (remaining > 0) remaining--;
    else pending = false;
  }

  public boolean blocksActions() {
    return pending;
  }

  public boolean blocksJump() {
    return pending || confirmHeld;
  }

  public void clear() {
    remaining = 0;
    pending = false;
    confirmHeld = false;
  }
}
