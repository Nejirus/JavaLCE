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

  @Test public void arrowsOnlyAppearWhenThereAreRowsBeyondTheViewport() {
    Ps4PlayNavigation nav=new Ps4PlayNavigation(0);
    for(int count:new int[]{0,1,6}) {
      nav.update(count,1,0);assertFalse(nav.canScrollUp());assertFalse(nav.canScrollDown());
    }
    nav.update(15,1,15);
    assertFalse(nav.canScrollUp());assertTrue(nav.canScrollDown());
    nav.select(7);assertTrue(nav.canScrollUp());assertTrue(nav.canScrollDown());
    nav.select(14);assertTrue(nav.canScrollUp());assertFalse(nav.canScrollDown());
    nav.switchTab(1);assertFalse(nav.canScrollUp());assertFalse(nav.canScrollDown());
    nav.switchTab(1);assertFalse(nav.canScrollUp());assertTrue(nav.canScrollDown());
    nav.select(14);nav.update(15,1,2);assertFalse(nav.canScrollUp());assertFalse(nav.canScrollDown());
  }

  @Test public void bothArrowsStayInsideTheListAtEveryMenuSize() {
    for(float scale:new float[]{.14814815f,.22222222f,.2962963f,1f}) {
      float[] list={555*scale,247*scale,812*scale,620*scale};
      float[] down=Ps4PlayNavigation.arrowBounds(list,scale,false),up=Ps4PlayNavigation.arrowBounds(list,scale,true);
      assertEquals(down[1],up[1],.001f);assertEquals(down[0]+down[2],up[0],.001f);
      for(float[] r:new float[][]{down,up}) {
        assertTrue(r[0]>=list[0]);assertTrue(r[1]>=list[1]+6*90*scale);
        assertTrue(r[0]+r[2]<=list[0]+list[2]+.001f);
        assertEquals(list[1]+list[3],r[1]+r[3],.001f);
      }
    }
  }
}
