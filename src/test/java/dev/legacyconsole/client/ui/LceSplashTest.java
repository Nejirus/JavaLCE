package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import java.util.*;
import org.junit.Test;

public class LceSplashTest {
  @Test
  public void allFourLceHolidayOverridesUseTheOriginalTextIndexes() {
    int[][] dates = {{11, 9}, {6, 1}, {12, 24}, {1, 1}};
    for (int i = 0; i < dates.length; i++) {
      Calendar date = new GregorianCalendar(2026, dates[i][0] - 1, dates[i][1]);
      assertEquals(i, LceSplash.index(date, new Random(1), 300));
    }
  }

  @Test
  public void randomSelectionSkipsBirthdayAndExcludedMessage() {
    Calendar date = new GregorianCalendar(2026, Calendar.NOVEMBER, 12);
    for (int seed = 0; seed < 100; seed++) {
      int index = LceSplash.index(date, new Random(seed), 300);
      assertTrue(index >= 5 && index < 300);
    }
  }
}
