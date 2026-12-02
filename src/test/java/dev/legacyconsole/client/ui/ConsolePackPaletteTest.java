package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import java.io.*;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.resources.*;
import org.junit.Test;

public class ConsolePackPaletteTest {
  private IResourceManager resources(String json) {
    return (IResourceManager)
        Proxy.newProxyInstance(
            getClass().getClassLoader(),
            new Class<?>[] {IResourceManager.class},
            (proxy, method, args) -> {
              if (!method.getName().equals("getResource")) throw new AssertionError(method);
              if (json == null) throw new FileNotFoundException("Default pack");
              return Proxy.newProxyInstance(
                  getClass().getClassLoader(),
                  new Class<?>[] {IResource.class},
                  (p, m, a) -> {
                    if (m.getName().equals("getInputStream"))
                      return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
                    if (m.getName().equals("close")) return null;
                    throw new AssertionError(m);
                  });
            });
  }

  @Test
  public void switchingToDefaultClearsPackColorsIncludingOldTradingNamespace() {
    ConsolePackPalette palette = new ConsolePackPalette();
    try {
      palette.onResourceManagerReload(resources("{\"FJ_LabelBlack\":4288539627}"));
      assertEquals(0xff9debeb, ConsolePackPalette.color("FJ_LabelBlack", 123));
      assertEquals(
          ConsolePackPalette.color("FJ_LabelBlack", 123),
          ConsolePackPalette.color("v155:FJ_LabelBlack", 123));
      assertEquals(321, ConsolePackPalette.color("Unspecified", 321));
      palette.onResourceManagerReload(resources(null));
      assertEquals(123, ConsolePackPalette.color("FJ_LabelBlack", 123));
      assertEquals(321, ConsolePackPalette.color("v155:FJ_LabelBlack", 321));
    } finally {
      palette.onResourceManagerReload(resources(null));
    }
  }
}
