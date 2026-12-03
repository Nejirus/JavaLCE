package dev.legacyconsole.worldgen.ps4;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import dev.legacyconsole.worldgen.ps4.Ps4PassiveSpawning.Category;

/** Original biome constructor spawn tables, before the 1.11 entity availability filter. */
public final class Ps4PassiveSpawnLists {
  private Ps4PassiveSpawnLists() {}
  public static final class Entry {
    public final String entity;
    public final int weight,min,max;
    Entry(JsonObject json) {
      entity=json.get("entity").getAsString();weight=json.get("weight").getAsInt();
      min=json.get("min").getAsInt();max=json.get("max").getAsInt();
    }
  }
  private static final Map<String,Map<Category,List<Entry>>> TABLES=read();
  private static Map<String,Map<Category,List<Entry>>> read() {
    String path="/assets/legacyconsole/worldgen/ps4_155_passive_spawns.json";
    try(InputStream input=Ps4PassiveSpawnLists.class.getResourceAsStream(path)) {
      if(input==null)throw new IOException("Missing "+path);
      JsonObject profiles=new JsonParser().parse(new InputStreamReader(input,StandardCharsets.UTF_8))
          .getAsJsonObject().getAsJsonObject("profiles");
      Map<String,Map<Category,List<Entry>>> tables=new HashMap<>();
      for(Map.Entry<String,JsonElement> profile:profiles.entrySet()) {
        Map<Category,List<Entry>> lists=new EnumMap<>(Category.class);
        for(Category category:Category.values()) {
          List<Entry> entries=new ArrayList<>();
          for(JsonElement value:profile.getValue().getAsJsonObject().getAsJsonArray(category.name()))
            entries.add(new Entry(value.getAsJsonObject()));
          lists.put(category,Collections.unmodifiableList(entries));
        }
        tables.put(profile.getKey(),Collections.unmodifiableMap(lists));
      }
      return Collections.unmodifiableMap(tables);
    } catch(IOException error) {throw new ExceptionInInitializerError(error);}
  }
  public static List<Entry> forBiome(int biome,Category category) {
    if(biome==127 || biome==8 || biome==9)return Collections.emptyList();
    return TABLES.get(profile(biome)).get(category);
  }
  public static String profile(int biome) {
    if(biome==132)return "flower_forest";
    switch(biome>=128?biome-128:biome) {
      case 0:case 10:case 24:return "ocean";
      case 1:return "plains";
      case 2:case 17:return "desert";
      case 3:case 20:case 34:return "hills";
      case 4:case 18:return "forest";
      case 5:case 19:case 30:case 31:case 32:case 33:return "taiga";
      case 6:return "swamp";
      case 7:case 11:return "river";
      case 12:case 13:return "ice";
      case 14:case 15:return "mushroom";
      case 16:case 26:return "beach";
      case 21:case 22:return "jungle";
      case 23:return "jungle_edge";
      case 25:return "stone_beach";
      case 27:case 28:return "birch";
      case 29:return "roofed";
      case 35:return "savanna";
      case 36:return "savanna_plateau";
      case 37:case 38:case 39:return "mesa";
      default:return "base";
    }
  }
}
