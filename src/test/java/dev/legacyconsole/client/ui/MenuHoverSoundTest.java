package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import org.junit.Test;

public class MenuHoverSoundTest {
  @Test
  public void firstHighlightAndSubmenuEntryAreSilent() {
    MenuHoverSound sounds = new MenuHoverSound();
    Object pause = new Object(), settings = new Object();
    assertFalse(sounds.observe(pause, 4, true));
    assertTrue(sounds.observe(pause, 246, true));
    assertFalse(sounds.observe(settings, 0, true));
    assertFalse(sounds.observe(pause, 4, true));
    assertTrue(sounds.observe(pause, 246, true));
    sounds.reset();
    assertFalse(sounds.observe(pause, 4, true));
  }

  @Test
  public void redrawAndRebuiltWidgetWithTheSameIdAreSilent() {
    MenuHoverSound sounds = new MenuHoverSound();
    Object pause = new Object();
    assertFalse(sounds.observe(pause, 4, true));
    for (int i = 0; i < 100; i++) assertFalse(sounds.observe(pause, 4, true));
    assertTrue(sounds.observe(pause, 246, true));
    assertFalse(sounds.observe(pause, 246, true));
  }

  @Test
  public void controllerNavigationIsNotReplayedByTheMouseObserver() {
    MenuHoverSound sounds = new MenuHoverSound();
    Object pause = new Object();
    assertFalse(sounds.observe(pause, 4, false));
    assertFalse(sounds.observe(pause, 246, false));
    assertFalse(sounds.observe(pause, 246, true));
    assertTrue(sounds.observe(pause, 4, true));
    assertFalse(sounds.observe(pause, MenuHoverSound.NONE, true));
    assertTrue(sounds.observe(pause, 4, true));
  }
}
