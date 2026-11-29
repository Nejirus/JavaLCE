package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import org.junit.Test;

public class Ps4PanoramaTest {
  @Test
  public void titleUsesOriginalThirtyFpsDayAndNightTimelines() {
    for (boolean night : new boolean[] {false, true}) {
      assertEquals(0, Ps4Panorama.offset(0, night), 0);
      assertEquals(-1.5f, Ps4Panorama.offset(1.0 / 30, night), 0);
      assertEquals(-6150f, Ps4Panorama.offset(4099.0 / 30, night), 0);
      assertEquals(0, Ps4Panorama.offset(4100.0 / 30, night), 0);
    }
  }
}
