package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import java.io.*;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.resources.*;
import org.junit.Test;

public class ConsolePackPaletteTest {
  @Test public void bundledLabelClassesUseTheirImportedStyleInsteadOfSimilarLiteralNames() throws Exception {
    String[] packs={"festive","littlebigplanet","halloween2015"};
    int[] expected={0xffb9c6e8,0xff92d143,0xff0f0f0f};
    ConsolePackPalette listener=new ConsolePackPalette();
    try {
      for(int i=0;i<packs.length;i++) {
        String json=null;
        try(java.util.zip.ZipInputStream zip=new java.util.zip.ZipInputStream(getClass().getResourceAsStream(
            "/assets/legacyconsole/packs/"+packs[i]+"-1.11.2-v"+(packs[i].equals("littlebigplanet")?3:2)+".zip"))) {
          java.util.zip.ZipEntry entry;
          while((entry=zip.getNextEntry())!=null)if(entry.getName().equals("assets/legacyconsole/plastic_ui_style.json")) {
            ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;
            while((n=zip.read(buf))!=-1)out.write(buf,0,n);json=new String(out.toByteArray(),StandardCharsets.UTF_8);break;
          }
        }
        assertNotNull(json);listener.onResourceManagerReload(resources(json));
        assertEquals(packs[i],expected[i],ConsolePackPalette.color("FJ_Label_Black",0));
        if(packs[i].equals("littlebigplanet")) {
          assertEquals(0xff94d143,ConsolePackPalette.color("FJ_Label_White",0));
          assertEquals(0xff333333,ConsolePackPalette.loadingTipText());
          assertEquals(0xff92d143,ConsolePackPalette.confirmationText());
        }
        if(packs[i].equals("festive")) {
          assertEquals(0xffffffff,ConsolePackPalette.loadingTipText());
          assertEquals(0xffb9c6e8,ConsolePackPalette.confirmationText());
        }
      }
    } finally {listener.onResourceManagerReload(resources(null));}
  }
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
      assertEquals(0xffffffff,ConsolePackPalette.loadingTipText());
      assertEquals(ConsoleTheme.DARK,ConsolePackPalette.confirmationText());
      assertEquals(123, ConsolePackPalette.color("FJ_LabelBlack", 123));
      assertEquals(321, ConsolePackPalette.color("v155:FJ_LabelBlack", 321));
    } finally {
      palette.onResourceManagerReload(resources(null));
    }
  }
}
