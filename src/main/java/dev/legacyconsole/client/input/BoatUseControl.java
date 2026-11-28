package dev.legacyconsole.client.input;

/** LCE uses a fresh Use press for boat/minecart Exit; holding Sail/Ride cannot immediately exit. */
public final class BoatUseControl {
  private boolean previousUse, requested, riding;

  public void tick(boolean riding, boolean held, boolean allowed) {
    this.riding = riding;
    if (riding && held && !previousUse && allowed) requested = true;
    if (!riding && !held) requested = false;
    previousUse = held;
  }

  public boolean dismount() {
    return riding && requested;
  }

  public boolean blocksUse() {
    return riding || requested && previousUse;
  }

  public void clear() {
    previousUse = requested = riding = false;
  }
}
