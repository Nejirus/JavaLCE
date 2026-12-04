package dev.legacyconsole.client;
import static org.junit.Assert.*;
import java.util.List;
import org.junit.Test;
public class PlasticOptifineTest {
  static class OptifineOptions {public boolean ofAlternateBlocks=true;}
  static class DerivedOptions extends OptifineOptions {}
  @Test public void selectedPlasticDisablesVariantsWithoutChangingOtherPacks() {
    var options=new DerivedOptions();assertFalse(PlasticOptifine.apply(options,List.of("file/other.zip")));assertTrue(options.ofAlternateBlocks);
    assertTrue(PlasticOptifine.apply(options,List.of(PlasticOptifine.PACK_ID,"file/overlay.zip")));assertFalse(options.ofAlternateBlocks);
    assertFalse(PlasticOptifine.apply(options,List.of(PlasticOptifine.PACK_ID)));
  }
  @Test public void vanillaOptionsAndDeselectionPreserveExistingValues() {
    assertFalse(PlasticOptifine.apply(new Object(),List.of(PlasticOptifine.PACK_ID)));
    var options=new OptifineOptions();options.ofAlternateBlocks=false;assertFalse(PlasticOptifine.apply(options,List.of()));assertFalse(options.ofAlternateBlocks);
  }
  @Test public void previousPlasticFilenameStillDisablesVariants() {
    var options=new OptifineOptions();assertTrue(PlasticOptifine.apply(options,List.of("file/LegacyConsole-Plastic-1.17.1-v1.zip")));assertFalse(options.ofAlternateBlocks);
  }
}
