package dev.legacyconsole.bootstrap;

import java.util.Map;
import net.minecraftforge.fml.relauncher.FMLLaunchHandler;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

@IFMLLoadingPlugin.Name("LegacyConsoleStartup")
@IFMLLoadingPlugin.MCVersion("1.11.2")
@IFMLLoadingPlugin.SortingIndex(1001)
@IFMLLoadingPlugin.TransformerExclusions({"dev.legacyconsole.bootstrap."})
public final class ConsoleLoadingPlugin implements IFMLLoadingPlugin {
  @Override
  public String[] getASMTransformerClass() {
    return FMLLaunchHandler.side().isClient()
        ? new String[] {"dev.legacyconsole.bootstrap.ConsoleTransformer",
            "dev.legacyconsole.bootstrap.LegacyStructureTransformer"}
        : new String[] {"dev.legacyconsole.bootstrap.LegacyStructureTransformer"};
  }

  @Override
  public String getModContainerClass() {
    return null;
  }

  @Override
  public String getSetupClass() {
    return null;
  }

  @Override
  public void injectData(Map<String, Object> data) {}

  @Override
  public String getAccessTransformerClass() {
    return null;
  }
}
