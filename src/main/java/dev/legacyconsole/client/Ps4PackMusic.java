package dev.legacyconsole.client;

import com.google.gson.Gson;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.server.packs.resources.*;
import net.minecraft.resources.ResourceLocation;

/** Original DLCAudioFile catalog pools, reloaded with the active visual pack. */
public final class Ps4PackMusic implements ResourceManagerReloadListener {
  static final class Information { Catalog music; }
  static final class Catalog { String id; Map<String,String[]> pools; }
  private static Catalog catalog;

  @Override public void onResourceManagerReload(ResourceManager resources) {
    catalog=null;
    try(InputStream in=resources.getResource(new ResourceLocation("legacyconsole","pack_information.json")).getInputStream()) {
      catalog=new Gson().fromJson(new InputStreamReader(in,StandardCharsets.UTF_8),Information.class).music;
    } catch(IOException | com.google.gson.JsonParseException absent) {
      // Default, older packs and unrelated overlays keep standard music.
    }
  }

  public static String id() { return catalog==null || catalog.id==null || catalog.pools==null || catalog.pools.isEmpty() ? "" : catalog.id; }

  /** Source pool 4 is title music; missing title pools share the Overworld. */
  public static int pool(boolean menu,int dimension) {
    int ordinary=dimension==-1?1:dimension==1?2:0;
    return menu && tracks(4)!=null ? 4 : ordinary;
  }

  public static String[] tracks(int pool) {
    if(catalog==null || catalog.pools==null)return null;
    String[] tracks=catalog.pools.get(Integer.toString(pool));
    return tracks==null || tracks.length==0?null:tracks;
  }
}
