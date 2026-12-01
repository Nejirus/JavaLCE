package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;
import org.junit.Test;

public class Ps4PotionLevelTest {
  @Test public void goldenAppleEffectsUseTheConsoleRomanLevels() {
    assertEquals("II", Ps4InventoryEffects.potency(1));
    assertEquals("IV", Ps4InventoryEffects.potency(3));
    assertEquals("V", Ps4InventoryEffects.potency(4));
    assertEquals("X", Ps4InventoryEffects.potency(9));
    assertEquals("256", Ps4InventoryEffects.potency(255));
  }
}
