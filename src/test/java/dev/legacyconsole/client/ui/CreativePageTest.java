package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import org.junit.Test;

public final class CreativePageTest {
  @Test
  public void fiftyItemPagesDoNotLoseTheTenthColumnOrCreateAnEmptyTrailingPage() {
    assertEquals(1, CreativePage.count(0));
    assertEquals(1, CreativePage.count(50));
    assertEquals(2, CreativePage.count(51));
    assertEquals(2, CreativePage.count(100));
    assertEquals(3, CreativePage.count(101));
    assertEquals(50, CreativePage.ROWS * CreativePage.COLUMNS);
  }

  @Test
  public void sliderUsesLceRoundingAndClampsBothEnds() {
    assertEquals(0, CreativePage.at(-1, 151));
    assertEquals(3, CreativePage.at(2, 151));
    assertEquals(0, CreativePage.at(.16f, 151));
    assertEquals(1, CreativePage.at(.17f, 151));
    assertEquals(2, CreativePage.at(.5f, 151));
    assertEquals(0, CreativePage.at(1, 50));
  }
}
