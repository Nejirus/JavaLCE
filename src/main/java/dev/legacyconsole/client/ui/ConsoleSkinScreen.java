package dev.legacyconsole.client.ui;

import net.minecraft.client.gui.*;
import net.minecraft.entity.player.EnumPlayerModelParts;

public final class ConsoleSkinScreen extends ConsoleVerticalList {

  public ConsoleSkinScreen(GuiScreen parent) {
    super(parent, "Skin Parts");
  }

  @Override
  protected int itemCount() {
    return EnumPlayerModelParts.values().length;
  }

  @Override
  protected String itemLabel(int index) {
    EnumPlayerModelParts part = EnumPlayerModelParts.values()[index];
    return part.getName().getUnformattedText()
        + ": "
        + (mc.gameSettings.getModelParts().contains(part) ? "On" : "Off");
  }

  @Override protected boolean itemIsToggle(int index) {return true;}

  @Override
  protected void activateItem(int index) {
    mc.gameSettings.switchModelPartEnabled(EnumPlayerModelParts.values()[index]);
    mc.gameSettings.saveOptions();
    rebuildList();
  }
}
