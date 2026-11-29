package dev.legacyconsole.client.ui;

/** 0x9ace20 hides Create for an unavailable selection. Mouse focus is a Java adapter. */
public final class Ps4CraftingPrompts {
  private Ps4CraftingPrompts() {}

  public static final class Actions {
    private final boolean create, information;

    Actions(boolean create, boolean information) {
      this.create = create;
      this.information = information;
    }

    public boolean create() {
      return create;
    }

    public boolean information() {
      return information;
    }
  }

  public static Actions actions(boolean focus, boolean selection, boolean craftable) {
    return new Actions(focus && selection && craftable, focus && selection);
  }
}
