package dev.legacyconsole.worldgen.ps4;
import com.google.gson.*;import java.util.*;import java.io.*;import java.nio.charset.StandardCharsets;
import dev.legacyconsole.worldgen.ps4.Ps4PassiveSpawning.Category;
/** Original 1.95 biome constructors; modern entity additions are supplied by the runtime adapter. */
public final class Ps4PassiveSpawnLists {
 private Ps4PassiveSpawnLists(){}
 public record Entry(String entity,int weight,int min,int max){}
 private static final Map<Integer,Map<Category,List<Entry>>> TABLES=read();
 public static List<Entry> forBiome(int biome,Category category){return TABLES.getOrDefault(biome,Map.of()).getOrDefault(category,List.of());}
 public static Set<String> nativeTypes(){Set<String> types=new HashSet<>();for(var lists:TABLES.values())for(var entries:lists.values())for(var e:entries)types.add(e.entity());return Collections.unmodifiableSet(types);}
 private static Map<Integer,Map<Category,List<Entry>>> read(){
  try(var stream=Ps4PassiveSpawnLists.class.getResourceAsStream("/assets/legacyconsole/worldgen/ps4_195_passive_spawns.json")){
   var data=new JsonParser().parse(new InputStreamReader(Objects.requireNonNull(stream),StandardCharsets.UTF_8)).getAsJsonObject();Map<Integer,Map<Category,List<Entry>>> result=new HashMap<>();
   for(var item:data.getAsJsonArray("biomes")){var row=item.getAsJsonObject();Map<Category,List<Entry>> lists=new EnumMap<>(Category.class);
    for(var c:Category.values()){List<Entry> values=new ArrayList<>();for(var entry:row.getAsJsonObject("lists").getAsJsonArray(c.name())){var e=entry.getAsJsonObject();values.add(new Entry(e.get("entity").getAsString(),e.get("weight").getAsInt(),e.get("min").getAsInt(),e.get("max").getAsInt()));}lists.put(c,List.copyOf(values));}
    result.put(row.get("id").getAsInt(),Collections.unmodifiableMap(lists));
   }return Collections.unmodifiableMap(result);
  }catch(IOException error){throw new ExceptionInInitializerError(error);}
 }
}
