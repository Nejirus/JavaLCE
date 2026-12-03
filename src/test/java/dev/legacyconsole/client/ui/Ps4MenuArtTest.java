package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;
import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipFile;
import net.minecraft.client.resources.*;
import org.junit.Test;

public class Ps4MenuArtTest {
  @Test public void loadingUsesTheRecoveredFullscreenProgressAndTimer() throws Exception {
    Ps4MenuArt.Data original;
    try(InputStream in=getClass().getResourceAsStream("/assets/legacyconsole/ps4_menus155.json")) {
      original=new com.google.gson.Gson().fromJson(new InputStreamReader(in,StandardCharsets.UTF_8),Ps4MenuArt.Data.class);
    }
    Ps4MenuArt.Scene scene=original.scenes.get("FullscreenProgress1080");
    assertArrayEquals(new float[]{0,0,1920,1080},scene.bounds,0);
    assertArrayEquals(new float[]{1,0,0,1,480,585},scene.controls.get("ProgressBarBackground").matrix,0);
    assertArrayEquals(new float[]{1,0,0,1,483,588},scene.controls.get("ProgressBarFiller").matrix,0);
    assertEquals(30,original.loading_timer.fps);assertEquals(80,original.loading_timer.frames.length);
    assertArrayEquals(new float[]{0,81,42,42,169f/256},original.loading_timer.frames[0][0],0);
    assertArrayEquals(new float[]{0,0,42,42,1},original.loading_timer.frames[0][1],0);
  }

  @Test public void anOlderPackManifestCanFallBackToNewDefaultScenes() throws Exception {
    byte[] old="{\"widgets\":{},\"scenes\":{}}".getBytes(StandardCharsets.UTF_8),base;
    try(InputStream in=getClass().getResourceAsStream("/assets/legacyconsole/ps4_menus155.json")) {
      base=com.google.common.io.ByteStreams.toByteArray(in);
    }
    Ps4MenuArt listener=new Ps4MenuArt();
    try {
      listener.onResourceManagerReload(resources(old));
      assertNotNull(skin().scenes.get("FullscreenProgress1080"));
      assertNotNull(skin().scenes.get("JoinMenu1080"));
      assertNotNull(skin().widgets.get("skinHDGraphics:ProgressbarBG"));
      assertEquals(80,skin().loading_timer.frames.length);
    } finally {listener.onResourceManagerReload(resources(base));}
  }

  @Test public void compressedTabGridsNeverReverseTheirCenterSlices() {
    for(float extent:new float[]{.1f,10,30,76,94,102,159,310}) {
      float[] cuts=Ps4MenuArt.gridCuts(extent,53,53);
      assertEquals(0,cuts[0],0);assertEquals(extent,cuts[3],.0001f);
      for(int i=0;i<3;i++)assertTrue(cuts[i]<=cuts[i+1]+.0001f);
    }
  }

  @Test public void playTabsUseTheNativeLeftMiddleAndRightTimelineFrames() throws Exception {
    byte[] base;
    try(InputStream in=getClass().getResourceAsStream("/assets/legacyconsole/ps4_menus155.json")) {
      base=com.google.common.io.ByteStreams.toByteArray(in);
    }
    new Ps4MenuArt().onResourceManagerReload(resources(base));
    String[] groups={"LoadGame","NewGame","JoinGame"},frames={"TabOnLeft","TabOnMiddle","TabOnRight"};
    for(String scene:new String[]{"LoadCreateJoinMenu1080","SuperFlatMenu1080"}) {
      String[] panels=scene.startsWith("SuperFlat")?new String[]{"Layers","Biomes","Properties"}:groups;
      for(int i=0;i<3;i++) {
        java.util.List<Ps4MenuArt.Node> nodes=skin().scenes.get(scene).groups.get(panels[i]);
        final String suffix=":LargeTab_"+frames[i];
        assertTrue(scene+" "+panels[i],nodes.stream().anyMatch(n->n.widget.endsWith(suffix)));
      }
    }
  }

  private IResourceManager resources(final byte[] bytes) {
    return (IResourceManager) Proxy.newProxyInstance(getClass().getClassLoader(),
        new Class<?>[]{IResourceManager.class}, (proxy, method, args) -> {
          if(method.getName().equals("getResource"))return Proxy.newProxyInstance(
              getClass().getClassLoader(),new Class<?>[]{IResource.class},(p,m,a)->{
                if(m.getName().equals("getInputStream"))return new ByteArrayInputStream(bytes);
                if(m.getName().equals("close"))return null;
                throw new UnsupportedOperationException(m.getName());
              });
          throw new UnsupportedOperationException(method.getName());
        });
  }

  private Ps4MenuArt.Data skin() throws Exception {
    Field field=Ps4MenuArt.class.getDeclaredField("data");field.setAccessible(true);
    return (Ps4MenuArt.Data) field.get(null);
  }

  @Test public void plasticCanReplaceASolidBackgroundWithItsNativeBitmapAndResetToDefault() throws Exception {
    byte[] base;
    try(InputStream in=getClass().getResourceAsStream("/assets/legacyconsole/ps4_menus155.json")) {
      base=com.google.common.io.ByteStreams.toByteArray(in);
    }
    byte[] plastic;
    try(InputStream in=getClass().getResourceAsStream("/assets/legacyconsole/packs/plastic-1.11.2-v7.zip");
        java.util.zip.ZipInputStream zip=new java.util.zip.ZipInputStream(in)) {
      plastic=null;
      for(java.util.zip.ZipEntry entry;(entry=zip.getNextEntry())!=null;)
        if(entry.getName().equals("assets/legacyconsole/ps4_menus155.json"))plastic=com.google.common.io.ByteStreams.toByteArray(zip);
    }
    assertNotNull(plastic);
    Ps4MenuArt listener=new Ps4MenuArt();
    String background="skinHDGraphics:MenuBackground720";
    try {
      listener.onResourceManagerReload(resources(base));
      assertEquals(Long.valueOf(0xc0000000L),skin().widgets.get(background).pieces.get(0).color);
      java.util.Set<String> original=new java.util.HashSet<>(skin().widgets.keySet());
      listener.onResourceManagerReload(resources(plastic));
      assertNull(skin().widgets.get(background).pieces.get(0).color);
      assertNotNull(skin().widgets.get(background).pieces.get(0).texture);
      assertTrue(skin().widgets.keySet().containsAll(original));
      for(String scene:new String[]{"LoadCreateJoinMenu1080","CreateWorldMenu1080","LoadMenu1080",
          "LaunchMoreOptionsMenu1080","CreativeMenu1080","SuperFlatMenu1080","SuperFlatEditLayerMenu1080","SuperFlatPresets1080","JoinMenu1080"})
        assertNotNull(scene,skin().scenes.get(scene));
      listener.onResourceManagerReload(resources(base));
      assertEquals(Long.valueOf(0xc0000000L),skin().widgets.get(background).pieces.get(0).color);
    } finally {listener.onResourceManagerReload(resources(base));}
  }
}
