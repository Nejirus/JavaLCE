package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import org.junit.Test;

public class Ps4PanoramaTest {
  @Test public void plasticPanoramasAreTheOriginalOrbisJpegBytes() throws Exception {
    java.util.Map<String,String> expected=new java.util.HashMap<>();
    expected.put("day.jpg","ae8f6ed34839c8cf62b7756f7734ee7df06d9c097855461715244437190c8985");
    expected.put("night.jpg","27a99fcef21c663d29ace69a87ccdceed779d7acd4c06416c131ae24e500cdea");
    try(java.util.zip.ZipInputStream zip=new java.util.zip.ZipInputStream(getClass()
        .getResourceAsStream("/assets/legacyconsole/packs/plastic-1.11.2-v6.zip"))) {
      int found=0;
      for(java.util.zip.ZipEntry entry;(entry=zip.getNextEntry())!=null;) {
        if(!entry.getName().startsWith("assets/legacyconsole/textures/ps4/panorama/"))continue;
        String name=entry.getName().substring(entry.getName().lastIndexOf('/')+1);
        byte[] data=com.google.common.io.ByteStreams.toByteArray(zip);
        assertEquals((byte)0xff,data[0]);assertEquals((byte)0xd8,data[1]);
        assertEquals(expected.get(name),com.google.common.hash.Hashing.sha256().hashBytes(data).toString());found++;
      }
      assertEquals(2,found);
    }
  }
  @Test
  public void pauseSceneSelectsTheOriginalOverworldNightImage() {
    assertFalse(Ps4Panorama.night(0, 14000));
    assertTrue(Ps4Panorama.night(0, 14001));
    assertFalse(Ps4Panorama.night(0, 24000));
    assertFalse(Ps4Panorama.night(-1, 18000));
    assertFalse(Ps4Panorama.night(1, 18000));
  }

  @Test
  public void titleUsesOriginalThirtyFpsDayAndNightTimelines() {
    for (boolean night : new boolean[] {false, true}) {
      assertEquals(0, Ps4Panorama.offset(0, night), 0);
      assertEquals(-1.5f, Ps4Panorama.offset(1.0 / 30, night), 0);
      assertEquals(-6150f, Ps4Panorama.offset(4099.0 / 30, night), 0);
      assertEquals(0, Ps4Panorama.offset(4100.0 / 30, night), 0);
    }
  }
}
