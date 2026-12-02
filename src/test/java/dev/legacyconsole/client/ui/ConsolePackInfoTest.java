package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;
import net.minecraft.client.resources.FileResourcePack;
import org.junit.Test;

public class ConsolePackInfoTest {
  @Test public void plasticCatalogUsesNativeLocalizedDescriptionAndOriginalComparison() throws Exception {
    Path file=Files.createTempFile("plastic-catalog-", ".zip");
    try(InputStream in=getClass().getResourceAsStream("/assets/legacyconsole/packs/plastic-1.11.2-v3.zip")) {
      Files.copy(in,file,StandardCopyOption.REPLACE_EXISTING);
      FileResourcePack pack=new FileResourcePack(file.toFile());
      try {
        ConsolePackInfo info=ConsolePackInfo.read(pack);
        assertEquals("Plastic Texture Pack",info.text("en_us","IDS_DISPLAY_NAME","fallback"));
        assertEquals("A brightly colored, simple texture pack with chocolate block highlighting and simple icons.",
            info.text("en_us","IDS_TP_DESCRIPTION","fallback"));
        assertTrue(info.text("en_gb","IDS_TP_DESCRIPTION","").contains("coloured"));
        assertNotNull(info.comparison);
        assertEquals(290,info.comparison.getWidth());assertEquals(144,info.comparison.getHeight());
        assertEquals("fallback",info.text("en_us","MISSING","fallback"));
      } finally {pack.close();}
    } finally {Files.deleteIfExists(file);}
  }
}
