package dev.legacyconsole.client.ui;

import java.util.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.resources.ResourcePackRepository;

/** One active texture pack, as in LCE, using installed Java resource packs. */
public final class ConsolePackScreen extends ConsoleVerticalList {
  private List<ResourcePackRepository.Entry> packs;

  public ConsolePackScreen(GuiScreen parent) {
    super(parent, "Texture Packs");
    panelH = 202;
    panelW = 300;
  }

  @Override
  public void initGui() {
    dev.legacyconsole.client.ConsoleBuiltinPacks.install();
    mc.getResourcePackRepository().updateRepositoryEntriesAll();
    packs = new ArrayList<>(mc.getResourcePackRepository().getRepositoryEntriesAll());
    packs.removeIf(dev.legacyconsole.client.ConsoleBuiltinPacks::superseded);
    super.initGui();
  }

  @Override
  protected int itemCount() {
    return packs.size() + 1;
  }

  @Override
  protected String itemLabel(int index) {
    return index == 0
        ? "Default"
        : dev.legacyconsole.client.ConsoleBuiltinPacks.name(packs.get(index - 1));
  }

  @Override
  protected void activateItem(int index) {
    Runnable apply =
        () -> {
          List<ResourcePackRepository.Entry> active =
              index == 0
                  ? Collections.emptyList()
                  : Collections.singletonList(packs.get(index - 1));
          mc.getResourcePackRepository().setRepositories(active);
          mc.gameSettings.resourcePacks.clear();
          mc.gameSettings.incompatibleResourcePacks.clear();
          for (ResourcePackRepository.Entry entry : active) {
            mc.gameSettings.resourcePacks.add(entry.getResourcePackName());
            if (entry.getPackFormat() != 3)
              mc.gameSettings.incompatibleResourcePacks.add(entry.getResourcePackName());
          }
          mc.gameSettings.saveOptions();
          mc.refreshResources();
          mc.displayGuiScreen(parent);
        };
    if (index > 0 && packs.get(index - 1).getPackFormat() != 3)
      mc.displayGuiScreen(
          new ConsoleConfirmScreen(
              this,
              "Texture Pack Version",
              "This pack targets another Minecraft resource format. Apply it?",
              apply));
    else apply.run();
  }
}
