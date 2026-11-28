package dev.legacyconsole.client.ui;

import static org.junit.Assert.assertEquals;

import dev.legacyconsole.client.ConsoleMapRenderer;
import org.junit.Test;

public class MapCoordinatesTest {
  @Test
  public void lceFloorsNegativePositionsAndUsesFeetHeight() {
    assertEquals("X: -1, Y: 64, Z: -11", ConsoleMapRenderer.coordinates(-.25, 64.9, -10.01));
  }

  @Test
  public void coordinatesKeepLargeSignedValues() {
    assertEquals(
        "X: -1025, Y: 255, Z: 2050", ConsoleMapRenderer.coordinates(-1024.25, 255.75, 2050.9));
  }
}
