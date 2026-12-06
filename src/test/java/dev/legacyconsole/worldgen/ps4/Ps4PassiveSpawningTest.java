package dev.legacyconsole.worldgen.ps4;
import com.google.gson.*;import java.util.*;import java.io.*;import java.util.zip.GZIPInputStream;import java.nio.charset.StandardCharsets;
import dev.legacyconsole.worldgen.ps4.Ps4PassiveSpawning.*;import org.junit.Test;import static org.junit.Assert.*;
public class Ps4PassiveSpawningTest {
 private JsonArray data(String name)throws Exception{try(var in=getClass().getResourceAsStream("/worldgen/ps4-"+name+".json.gz")){return new JsonParser().parse(new InputStreamReader(new GZIPInputStream(in),StandardCharsets.UTF_8)).getAsJsonArray();}}
 @Test public void finitePollingOrderMatchesAllFiveOriginal195Cases()throws Exception{
  for(var item:data("poll195")){var c=item.getAsJsonObject();List<int[]> players=new ArrayList<>();for(var value:c.getAsJsonArray("players")){var p=value.getAsJsonArray();if(!p.get(2).getAsBoolean())players.add(new int[]{p.get(0).getAsInt(),p.get(1).getAsInt()});}
   var actual=Ps4PassiveSpawning.chunks(c.get("world_chunks").getAsInt(),players,(x,z)->true);var expected=c.getAsJsonArray("chunks");assertEquals(expected.size(),actual.size());
   for(int i=0;i<actual.size();i++){var p=expected.get(i).getAsJsonArray();var a=actual.get(i);assertEquals(p.get(0).getAsInt(),a.x);assertEquals(p.get(1).getAsInt(),a.z);assertEquals(p.get(2).getAsInt()!=0,a.edge);}
  }
 }
 static class World implements Access<String> {
  final Random random;final List<int[]> queries=new ArrayList<>();final Map<Category,Integer> counts=new EnumMap<>(Category.class);boolean populate;
  World(long seed){random=new Random(seed);}
  public Random random(){return random;}public boolean loaded(int x,int z){return true;}public int height(int x,int z){return 63;}public boolean normalCube(int x,int y,int z){return false;}
  public int count(Category c){return counts.getOrDefault(c,0);}public int countType(String e){return counts.getOrDefault(Category.valueOf(e),0);}
  public String choose(Category c,int x,int y,int z){queries.add(new int[]{c.ordinal()+1,x,y,z});return populate?c.name():null;}
  public boolean permitted(Category c,String e,int x,int y,int z){return true;}public boolean distant(int x,int y,int z){return true;}public boolean valid(String e,int x,int y,int z){return true;}
  public Result spawn(String e,int x,int y,int z,float yaw,Object group){counts.merge(Category.valueOf(e),1,Integer::sum);return new Result(true,4,group);}
 }
 @Test public void candidateWalkMatches14175OriginalQueries()throws Exception{
  int total=0;var cells=Ps4PassiveSpawning.chunks(54,List.of(new int[]{0,0}),(x,z)->true);
  for(var item:data("candidates195")){var c=item.getAsJsonObject();var world=new World(c.get("seed").getAsLong());Ps4PassiveSpawning.tick(world,cells,80);var expected=c.getAsJsonArray("positions");assertEquals(expected.size(),world.queries.size());total+=world.queries.size();
   for(int i=0;i<expected.size();i++){var p=expected.get(i).getAsJsonArray();int[] actual=world.queries.get(i);for(int a=0;a<4;a++)assertEquals("query "+i+" axis "+a,p.get(a).getAsInt(),actual[a]);}
  }assertEquals(14175,total);
 }
 @Test public void nativeCapsAndFortyEightyTickIntervalsAreStrict(){
  var cells=Ps4PassiveSpawning.chunks(54,List.of(new int[]{0,0}),(x,z)->true);var w=new World(0);w.populate=true;Ps4PassiveSpawning.tick(w,cells,40);
  for(var c:Category.values())assertEquals(c.due(40)?c.limit:0,w.count(c));
  Ps4PassiveSpawning.tick(w,cells,80);for(var c:Category.values())assertEquals(c.limit,w.count(c));
  assertEquals(0,Ps4PassiveSpawning.tick(w,cells,160));w.counts.put(Category.ANIMAL,80);Ps4PassiveSpawning.tick(w,cells,240);assertEquals(80,w.count(Category.ANIMAL));
 }
}
