package dev.legacyconsole.client.ui;

/** UIScene_TradingMenu 0xad2560/0xad4960; trading is distinct from crafting's faded row. */
public final class Ps4TradeVisuals {
  private Ps4TradeVisuals() {}
  public record Slot(boolean warning,float opacity) {}
  public static Slot selector(boolean present,boolean funded,boolean exhausted) {
    return new Slot(present&&!funded&&!exhausted,exhausted?.5f:1f);
  }
  public static boolean resultWarning(boolean present,boolean funded,boolean exhausted) {
    return present&&(!funded||exhausted);
  }
}
