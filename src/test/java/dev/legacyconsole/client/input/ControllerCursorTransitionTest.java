package dev.legacyconsole.client.input;

import static org.junit.Assert.*;

import org.junit.After;
import org.junit.Test;

public final class ControllerCursorTransitionTest {
  @After
  public void restoreMouse() {
    ControllerCursor.mouse();
    ControllerCursor.screenChanged();
  }

  @Test
  public void leavingAnInventoryClearsItsPointerBeforeTheNextControllerTick() {
    ControllerCursor.controller(true);
    assertTrue(ControllerCursor.pointerMode());
    // GuiOpenEvent runs immediately, including when closing the container to gameplay.
    ControllerCursor.screenChanged();
    assertFalse(ControllerCursor.pointerMode());
    assertTrue(ControllerCursor.active());
  }

  @Test
  public void openingPauseDoesNotRestoreAnEarlierInventoryPointer() {
    ControllerCursor.controller(true);
    ControllerCursor.screenChanged();
    ControllerCursor.screenChanged();
    assertFalse(ControllerCursor.pointerMode());
    assertTrue(ControllerCursor.active());
  }

  @Test
  public void mouseNavigationRemainsMouseNavigation() {
    ControllerCursor.mouse();
    ControllerCursor.screenChanged();
    assertFalse(ControllerCursor.active());
    assertFalse(ControllerCursor.pointerMode());
  }
}
