package dev.legacyconsole.client.ui;

import java.util.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.resources.Language;

public final class ConsoleLanguageScreen extends ConsoleVerticalList {
  private List<Language> languages;

  public ConsoleLanguageScreen(GuiScreen parent) {
    super(parent, "Language");
    panelW = 284;
  }

  @Override
  public void initGui() {
    languages = new ArrayList<>(mc.getLanguageManager().getLanguages());
    super.initGui();
  }

  @Override
  protected int itemCount() {
    return languages.size();
  }

  @Override
  protected String itemLabel(int index) {
    return languages.get(index).toString();
  }

  @Override
  protected void activateItem(int index) {
    Language language = languages.get(index);
    mc.getLanguageManager().setCurrentLanguage(language);
    mc.gameSettings.language = language.getLanguageCode();
    mc.refreshResources();
    fontRendererObj.setUnicodeFlag(
        mc.getLanguageManager().isCurrentLocaleUnicode() || mc.gameSettings.forceUnicodeFont);
    fontRendererObj.setBidiFlag(mc.getLanguageManager().isCurrentLanguageBidirectional());
    mc.gameSettings.saveOptions();
    rebuildList();
  }
}
