package dev.legacyconsole.worldgen.ps4;

import static org.junit.Assert.*;
import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.Test;
import dev.legacyconsole.worldgen.ps4.Ps4PassiveSpawning.*;

public class Ps4PassiveSpawningTest {
  private JsonObject vectors() {
    return new JsonParser().parse(new InputStreamReader(getClass().getResourceAsStream(
        "/ps4/passive-spawn-native.json"),StandardCharsets.UTF_8)).getAsJsonObject();
  }
  private List<int[]> players(JsonArray array) {
    List<int[]> result=new ArrayList<>();
    for(JsonElement e:array) {JsonArray p=e.getAsJsonArray();
      if(!p.get(2).getAsBoolean())result.add(new int[]{p.get(0).getAsInt(),p.get(1).getAsInt()});}
    return result;
  }
  @Test public void chunkOrderMatchesTheOriginalBinaryForOverlapsEdgesAndWorldSizes() {
    for(JsonElement value:vectors().getAsJsonArray("cases")) {
      JsonObject c=value.getAsJsonObject();
      List<Cell> actual=Ps4PassiveSpawning.chunks(c.get("world_chunks").getAsInt(),
          players(c.getAsJsonArray("players")),(x,z)->true);
      JsonArray expected=c.getAsJsonArray("chunks");assertEquals(expected.size(),actual.size());
      for(int i=0;i<actual.size();i++) {
        JsonArray p=expected.get(i).getAsJsonArray();Cell q=actual.get(i);
        assertEquals(p.get(0).getAsInt(),q.x);assertEquals(p.get(1).getAsInt(),q.z);
        assertEquals(p.get(2).getAsInt()!=0,q.edge);
      }
    }
  }
  @Test public void candidateDrawsAndAttemptBudgetsMatch1800OriginalNativeQueries() {
    int total=0;
    for(JsonElement value:vectors().getAsJsonArray("traces")) {
      JsonObject c=value.getAsJsonObject();List<int[]> queries=new ArrayList<>();
      Fake access=new Fake(Category.ANIMAL,c.get("seed").getAsLong()) {
        @Override public int height(int x,int z){return 63;}
        @Override public String choose(Category category,int x,int y,int z){queries.add(new int[]{x,y,z});return null;}
      };
      List<Cell> cells=Ps4PassiveSpawning.chunks(c.get("world_chunks").getAsInt(),
          players(c.getAsJsonArray("players")),(x,z)->true);
      assertEquals(0,Ps4PassiveSpawning.tick(access,cells,80));JsonArray expected=c.getAsJsonArray("positions");
      assertEquals(expected.size(),queries.size());total+=queries.size();
      for(int i=0;i<queries.size();i++)for(int axis=0;axis<3;axis++)
        assertEquals(expected.get(i).getAsJsonArray().get(axis).getAsInt(),queries.get(i)[axis]);
    }
    assertEquals(1800,total);
  }
  @Test public void sourceCategoryCapsAndCadencesDoNotUseJavas400TickGate() {
    JsonArray rows=vectors().getAsJsonArray("categories");
    for(Category category:Category.values()) {
      JsonObject row=rows.get(category.ordinal()+1).getAsJsonObject();
      assertEquals(row.get("world_cap").getAsInt(),category.limit);
      assertEquals(row.get("animal").getAsInt()!=0,category.animal);
      assertEquals(row.get("single").getAsInt()!=0,category.single);
      assertTrue(category.due(80));assertEquals(!category.animal,category.due(40));
      assertFalse(category.due(1));assertFalse(category.due(399));assertTrue(category.due(400));
    }
  }
  @Test public void speciesCapsAreStrictAndKilledAnimalsCanBeReplaced() {
    List<Cell> cells=Collections.singletonList(new Cell(3,0,false));
    for(Category category:Category.values()) {
      Fake world=new Fake(category,0);
      // More than one cell pass allows the natural per-chunk pack limit to reset.
      for(int i=0;i<20;i++)Ps4PassiveSpawning.tick(world,cells,80L*i);
      assertEquals(category.speciesLimit(),world.added);
      int removed=world.added/2;world.added-=removed;
      int before=world.added;
      for(int i=0;i<20;i++)Ps4PassiveSpawning.tick(world,cells,80L*i);
      assertEquals(before+removed,world.added);
    }
  }
  @Test public void totalCapCannotOvershootAndFlagsLocationsAndChunkLoadingAreRespected() {
    List<Cell> cells=Collections.singletonList(new Cell(3,0,false));
    Fake full=new Fake(Category.ANIMAL,0) {
      @Override public int count(Category c){return c==active?49:c.limit;}
      @Override public int countType(String e){return 0;}
    };
    assertEquals(1,Ps4PassiveSpawning.tick(full,cells,80));assertEquals(1,full.added);
    Fake near=new Fake(Category.ANIMAL,0) {@Override public boolean distant(int x,int y,int z){return false;}};
    assertEquals(0,Ps4PassiveSpawning.tick(near,cells,80));
    Fake bad=new Fake(Category.ANIMAL,0) {@Override public boolean valid(String e,int x,int y,int z){return false;}};
    assertEquals(0,Ps4PassiveSpawning.tick(bad,cells,80));
    Fake unloaded=new Fake(Category.ANIMAL,0) {@Override public boolean loaded(int x,int z){return false;}};
    assertEquals(0,Ps4PassiveSpawning.tick(unloaded,cells,80));
    assertEquals(0,Ps4PassiveSpawning.tick(new Fake(Category.ANIMAL,0),cells,40));
    List<Cell> filtered=Ps4PassiveSpawning.chunks(54,Collections.singletonList(new int[]{26,26}),
        (x,z)->(x+z)%2==0);
    for(Cell c:filtered){assertTrue(c.x>=-27&&c.x<27&&c.z>=-27&&c.z<27);assertEquals(0,(c.x+c.z)%2);}
  }
  @Test public void sourceBiomeListsKeepSeparateCategoriesAndOriginalWeights() {
    assertEquals(3,Ps4PassiveSpawnLists.forBiome(4,Category.ANIMAL).size());
    assertEquals("wolf",Ps4PassiveSpawnLists.forBiome(4,Category.WOLF).get(0).entity);
    assertTrue(Ps4PassiveSpawnLists.forBiome(27,Category.WOLF).isEmpty());
    assertEquals(4,Ps4PassiveSpawnLists.forBiome(132,Category.ANIMAL).size());
    assertEquals(10,Ps4PassiveSpawnLists.forBiome(25,Category.CHICKEN).get(0).weight);
    assertTrue(Ps4PassiveSpawnLists.forBiome(14,Category.ANIMAL).isEmpty());
    assertEquals("mooshroom",Ps4PassiveSpawnLists.forBiome(14,Category.MOOSHROOM).get(0).entity);
    assertTrue(Ps4PassiveSpawnLists.forBiome(2,Category.CHICKEN).isEmpty());
    assertEquals("rabbit",Ps4PassiveSpawnLists.forBiome(2,Category.ANIMAL).get(0).entity);
    assertEquals("llama",Ps4PassiveSpawnLists.forBiome(36,Category.ANIMAL).get(5).entity);
  }
  private static class Fake implements Access<String> {
    final Category active;final Random random;int added;
    Fake(Category category,long seed){active=category;random=new Ps4Random(seed);}
    public Random random(){return random;}
    public boolean loaded(int x,int z){return true;}
    public int height(int x,int z){return 0;}
    public boolean normalCube(int x,int y,int z){return false;}
    public int count(Category c){return c==active?added:c.limit;}
    public int countType(String e){return added;}
    public String choose(Category c,int x,int y,int z){return "one";}
    public boolean permitted(Category c,String e,int x,int y,int z){return true;}
    public boolean distant(int x,int y,int z){return true;}
    public boolean valid(String e,int x,int y,int z){return true;}
    public Result spawn(String e,int x,int y,int z,float yaw,Object data){added++;return new Result(true,4,data);}
  }
}
