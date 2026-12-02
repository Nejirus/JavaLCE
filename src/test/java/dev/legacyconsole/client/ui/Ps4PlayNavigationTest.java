package dev.legacyconsole.client.ui;
import org.junit.Test;
import static org.junit.Assert.*;

public class Ps4PlayNavigationTest {
  @Test public void tabsRetainIndependentSelectionsAndCanOpenAnEmptyList() {
    Ps4PlayNavigation nav=new Ps4PlayNavigation(0);
    nav.update(9,3,8);
    assertTrue(nav.select(7));assertEquals(2,nav.first[0]);
    nav.switchTab(1);assertEquals(1,nav.tab);assertEquals(0,nav.selected[1]);
    nav.select(2);nav.switchTab(1);nav.select(6);
    nav.switchTab(1);assertEquals(0,nav.tab);assertEquals(7,nav.selected[0]);
    nav.update(9,3,0);nav.switchTab(-1);assertEquals(2,nav.tab);
    assertEquals(0,nav.selected[2]);assertFalse(nav.move(1));
  }
  @Test public void scrollingExposesEverySavedServerAndLanRow() {
    Ps4PlayNavigation nav=new Ps4PlayNavigation(2);nav.rows=7;
    nav.update(0,1,13);
    for(int i=0;i<13;i++) {
      nav.select(i);
      assertTrue(nav.selected[2]>=nav.first[2]);
      assertTrue(nav.selected[2]<nav.first[2]+nav.rows);
    }
    nav.update(0,1,2);
    assertEquals(1,nav.selected[2]);assertEquals(0,nav.first[2]);
  }
}
