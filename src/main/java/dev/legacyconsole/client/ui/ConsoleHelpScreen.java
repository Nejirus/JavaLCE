package dev.legacyconsole.client.ui;

import net.minecraft.client.gui.*;

public final class ConsoleHelpScreen extends ConsolePanelScreen {
  private int page;
  private static final String[][][] PAGES = {
    {
      {"left_stick", "Move / inventory cursor", "right_stick", "Look / menu pointer"},
      {"cross", "Jump / Select", "circle", "Drop / Back"},
      {"square", "Craft / Creative", "triangle", "Inventory"},
      {"left_trigger", "Use Item", "right_trigger", "Attack / Mine"},
      {"left_bumper", "Previous hotbar", "right_bumper", "Next hotbar"}
    },
    {
      {"left_stick_button", "Change View", "right_stick_button", "Toggle Crouch"},
      {"dpad_up", "Navigate menus", "start_button", "Pause / Resume"},
      {"cross", "Create", "square", "Change recipe panel"},
      {"left_trigger", "Special recipes", "right_stick_button", "Hold: Fly Down"},
      {"left_bumper", "Previous category", "right_bumper", "Next category"}
    },
    {
      {"left_stick", "Move minecart", "right_stick", "Look around"},
      {"left_trigger", "Ride / Exit cart", "right_trigger", "Mine cart"},
      {"left_trigger", "Open chest cart", "left_trigger", "Fuel furnace cart"},
      {"left_trigger", "Sail / Exit boat", "left_stick", "Steer boat"},
      {"triangle", "Inventory", "start_button", "Pause / Resume"}
    },
    {
      {"cross", "Take / Place", "square", "Split / Place One"},
      {"triangle", "Quick Move", "circle", "Back"},
      {"left_stick", "Inventory cursor", "dpad_up", "Select slot"}
    }
  };

  public ConsoleHelpScreen(GuiScreen parent) {
    super(parent, "How to Play");
    panelW = 400;
    panelH = 258;
  }

  @Override
  public void initGui() {
    super.initGui();
    buttonList.add(
        new ConsoleButton(
            0,
            panelX + 16,
            panelY + 229,
            panelW / 2 - 20,
            20,
            "Page " + (page + 1) + " / " + PAGES.length));
    buttonList.add(
        new ConsoleButton(1, panelX + panelW / 2 + 4, panelY + 229, panelW / 2 - 20, 20, "Back"));
  }

  @Override
  protected void actionPerformed(GuiButton b) {
    if (b.id == 1) back();
    else {
      page = (page + 1) % PAGES.length;
      initGui();
    }
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    super.drawScreen(mx, my, partial);
    String[][] rows = PAGES[page];
    for (int i = 0; i < rows.length; i++) {
      int y = panelY + 37 + i * 36;
      for (int col = 0; col < 2; col++) {
        int x = panelX + 17 + col * (panelW / 2 - 4);
        String glyph = rows[i][col * 2];
        LceGlyphLayout.Family family = ConsoleTheme.glyphFamily();
        LcePromptFont font = LcePromptFont.INSTANCE;
        String label =
            font.fit(rows[i][col * 2 + 1], (int) (panelW / 2 - family.labelX(glyph) - 22));
        float[] shape = family.glyph(glyph).bounds;
        float originY = y + 3.5f - (shape[2] + shape[3]) / (2 * family.units);
        ConsoleTheme.glyph(glyph, x, originY);
        ConsoleTheme.promptLabel(
            label,
            x + family.labelX(glyph),
            originY + family.labelY(glyph, label),
            ConsoleTheme.DARK,
            false);
      }
    }
    ConsoleTheme.centered(
        "Keyboard: C Crafting   •   F8 Settings", width / 2, panelY + 215, ConsoleTheme.DARK);
  }
}
