package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import java.util.Arrays;
import net.minecraft.client.gui.*;
import org.junit.Test;

public final class MenuFocusTest {
  @Test
  public void startsAtTopEnabledVisibleButtonRegardlessOfNativeListOrder() {
    GuiScreen screen = new GuiScreen() {};
    GuiButton bottom = new GuiButton(1, 0, 90, "Bottom"),
        top = new GuiButton(2, 0, 20, "Top"),
        disabled = new GuiButton(3, 0, 0, "Disabled");
    disabled.enabled = false;
    MenuFocus.enter(screen, Arrays.asList(bottom, disabled, top));
    assertEquals(2, MenuFocus.id(screen));
  }

  @Test
  public void openingAnotherScreenDiscardsThePreviousSelection() {
    GuiScreen a = new GuiScreen() {}, b = new GuiScreen() {};
    MenuFocus.enter(a, Arrays.asList(new GuiButton(4, 0, 20, "Top")));
    MenuFocus.set(a, 8);
    MenuFocus.enter(b, Arrays.asList(new GuiButton(1, 0, 20, "First")));
    assertEquals(1, MenuFocus.id(b));
    assertEquals(Integer.MIN_VALUE, MenuFocus.id(a));
  }

  @Test
  public void verticalNavigationWrapsPastBothEndsAndSkipsUnavailableButtons() {
    GuiButton top = new GuiButton(1, 0, 20, "First"),
        middle = new GuiButton(2, 0, 50, "Middle"),
        bottom = new GuiButton(3, 0, 80, "Last"),
        disabled = new GuiButton(4, 0, 100, "Disabled"),
        hidden = new GuiButton(5, 0, 0, "Hidden");
    disabled.enabled = false;
    hidden.visible = false;
    java.util.List<GuiButton> buttons = Arrays.asList(disabled, middle, hidden, bottom, top);
    assertSame(top, MenuFocus.vertical(buttons, bottom.id, 1));
    assertSame(bottom, MenuFocus.vertical(buttons, top.id, -1));
    assertSame(middle, MenuFocus.vertical(buttons, top.id, 1));
    assertSame(top, MenuFocus.vertical(buttons, Integer.MIN_VALUE, 1));
    assertNull(MenuFocus.vertical(Arrays.asList(disabled, hidden), 4, 1));
  }

  @Test
  public void wrappingKeepsTheNearestColumnAndUsesTheActualFocusedRow() {
    GuiButton topLeft = new GuiButton(1, 0, 20, "A"),
        topRight = new GuiButton(2, 220, 20, "B"),
        bottomLeft = new GuiButton(3, 0, 80, "C"),
        bottomRight = new GuiButton(4, 220, 80, "D");
    java.util.List<GuiButton> buttons = Arrays.asList(topLeft, bottomLeft, topRight, bottomRight);
    assertSame(topRight, MenuFocus.vertical(buttons, bottomRight.id, 1));
    assertSame(bottomRight, MenuFocus.vertical(buttons, topRight.id, -1));
    assertSame(bottomLeft, MenuFocus.vertical(buttons, topLeft.id, 1));
  }
}
