package dev.legacyconsole.client.input;

import static org.junit.Assert.*;
import static dev.legacyconsole.client.input.ControllerGlyphs.Style.*;
import org.junit.Test;

public class ControllerGlyphsTest {
  @Test public void detectsCanonicalSdlControllerFamilies() {
    assertEquals(XBOX_360, ControllerGlyphs.detect("Xbox 360 Controller"));
    assertEquals(XBOX_360, ControllerGlyphs.detect("XInput Controller"));
    assertEquals(XBOX_ONE, ControllerGlyphs.detect("Xbox One Wireless Controller"));
    assertEquals(PLAYSTATION_3, ControllerGlyphs.detect("Sony PLAYSTATION(R)3 Controller"));
    assertEquals(PLAYSTATION_3, ControllerGlyphs.detect("PS3 Controller"));
    assertEquals(PLAYSTATION_4, ControllerGlyphs.detect("PS4 Controller"));
    assertEquals(PLAYSTATION_4, ControllerGlyphs.detect("DualSense Wireless Controller"));
  }
}
