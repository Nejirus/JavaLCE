package dev.legacyconsole.client;

import static org.junit.Assert.*;
import java.io.*;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.zip.*;
import net.minecraft.client.resources.*;
import org.junit.Test;

public class Ps4PackMusicTest {
  private IResourceManager resources(byte[] data) {
    return (IResourceManager)Proxy.newProxyInstance(getClass().getClassLoader(),
        new Class<?>[]{IResourceManager.class},(p,m,a)-> {
          if(data==null)throw new FileNotFoundException();
          return Proxy.newProxyInstance(getClass().getClassLoader(),new Class<?>[]{IResource.class},
              (p2,m2,a2)->m2.getName().equals("getInputStream")?new ByteArrayInputStream(data):null);
        });
  }
  private byte[] information(String slug) throws Exception {
    try(ZipInputStream zip=new ZipInputStream(getClass().getResourceAsStream(
        "/assets/legacyconsole/packs/"+slug+"-1.11.2-v"+(slug.equals("littlebigplanet")?3:2)+".zip"))) {
      ZipEntry entry;
      while((entry=zip.getNextEntry())!=null)if(entry.getName().equals("assets/legacyconsole/pack_information.json")) {
        ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;
        while((n=zip.read(buf))!=-1)out.write(buf,0,n);return out.toByteArray();
      }
    }
    throw new AssertionError("Missing native pack information");
  }
  @Test public void nativeCatalogsKeepMenuAndDimensionsSeparateAndExcludeBattle() throws Exception {
    Ps4PackMusic listener=new Ps4PackMusic();
    try {
      for(String slug:Arrays.asList("littlebigplanet","halloween2015")) {
        listener.onResourceManagerReload(resources(information(slug)));
        assertEquals(slug,Ps4PackMusic.id());assertEquals(4,Ps4PackMusic.pool(true,0));
        assertEquals(0,Ps4PackMusic.pool(false,0));assertEquals(1,Ps4PackMusic.pool(false,-1));
        assertEquals(2,Ps4PackMusic.pool(false,1));assertNull(Ps4PackMusic.tracks(5));
        assertEquals("packmusic."+slug+".4_0",Ps4PackMusic.tracks(4)[0]);
      }
      listener.onResourceManagerReload(resources(information("festive")));
      assertEquals(0,Ps4PackMusic.pool(true,0));assertNull(Ps4PackMusic.tracks(4));
      assertEquals(2,Ps4PackMusic.tracks(0).length);assertEquals(2,Ps4PackMusic.tracks(1).length);
      assertEquals(1,Ps4PackMusic.tracks(2).length);assertNull(Ps4PackMusic.tracks(5));
      listener.onResourceManagerReload(resources(information("candy")));
      assertEquals("",Ps4PackMusic.id());assertNull(Ps4PackMusic.tracks(0));
      listener.onResourceManagerReload(resources(information("littlebigplanet")));
      assertEquals(11,Ps4PackMusic.tracks(0).length);
      listener.onResourceManagerReload(resources(null));
      assertEquals("",Ps4PackMusic.id());assertNull(Ps4PackMusic.tracks(0));
    } finally {listener.onResourceManagerReload(resources(null));}
  }
}
