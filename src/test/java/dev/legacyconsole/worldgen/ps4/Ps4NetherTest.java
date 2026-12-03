package dev.legacyconsole.worldgen.ps4;

import static org.junit.Assert.*;
import com.google.gson.*;
import java.io.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.GZIPInputStream;
import org.junit.Test;

public class Ps4NetherTest {
  private JsonArray fixture(String name) throws Exception {
    try (Reader in = new InputStreamReader(new GZIPInputStream(getClass().getResourceAsStream("/worldgen/ps4-nether-" + name + "155.json.gz")),"UTF-8")) {
      return new JsonParser().parse(in).getAsJsonArray();
    }
  }
  private static int i(JsonObject c,String key) {return c.get(key).getAsInt();}
  private static String hash(byte[] bytes) throws Exception {
    StringBuilder text = new StringBuilder();
    for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) text.append(String.format("%02x",b & 255));
    return text.toString();
  }

  @Test public void terrainSurfacesAndCavesMatchTheOriginalExecutable() throws Exception {
    JsonArray cases = fixture("terrain");assertEquals(192,cases.size());
    for (JsonElement row : cases) {
      JsonObject c = row.getAsJsonObject();long seed = c.get("seed").getAsLong();int x = i(c,"x"),z = i(c,"z");
      String label = c.get("name").getAsString();Ps4NetherTerrain terrain = new Ps4NetherTerrain(seed,i(c,"width"));
      byte[] blocks = terrain.baseChunk(x,z);assertEquals(label + " base",c.get("base").getAsString(),hash(blocks));
      terrain.buildSurfaces(x,z,blocks);assertEquals(label + " surface",c.get("surface").getAsString(),hash(blocks));
      new Ps4NetherCaves().carve(seed,x,z,blocks);assertEquals(label + " caves",c.get("caves").getAsString(),hash(blocks));
    }
  }

  @Test public void populationOrderCoordinatesAndConditionDrawsMatchTheExecutable() throws Exception {
    for (JsonElement row : fixture("population")) {
      JsonObject c = row.getAsJsonObject();JsonArray trace = new JsonArray();
      Ps4NetherPopulation.populate(c.get("seed").getAsLong(),i(c,"x"),i(c,"z"),new Ps4Random(0),new Ps4NetherPopulation.Access() {
        private void add(String name,int... values) {JsonArray call = new JsonArray();call.add(new JsonPrimitive(name));for (int v:values) call.add(new JsonPrimitive(v));trace.add(call);}
        public void fortress(Random r,int x,int z) {add("fortress");}
        public void feature(String name,Random r,int x,int y,int z) {add(name,x,y,z);for(int n=0;n<i(c,"draws");n++) r.nextInt();}
        public void decorate(Random r,int x,int z) {add("decorate");}
      });
      assertEquals(c.toString(),c.get("trace"),trace);
    }
  }

  @Test public void quartzAndMagmaVeinsMatchTheOriginalOreRoutine() throws Exception {
    for (JsonElement row : fixture("ores")) {
      JsonObject c = row.getAsJsonObject();JsonArray writes = new JsonArray();Map<String,Integer> blocks = new HashMap<>();
      new Ps4OreFeature(i(c,"target"),i(c,"size"),id -> id == 87).place(new Ps4OreFeature.Access() {
        private String key(int x,int y,int z) {return x + ":" + y + ":" + z;}
        public int block(int x,int y,int z) {return blocks.getOrDefault(key(x,y,z),87);}
        public void setBlock(int x,int y,int z,int state,int flags) {
          blocks.put(key(x,y,z),state);JsonArray p = new JsonArray();for(int v:new int[]{x,y,z,state}) p.add(new JsonPrimitive(v));writes.add(p);
        }
        public int height(int x,int z) {return 128;}
        public int seaLevel() {return 63;}
      },new Ps4Random(c.get("seed").getAsLong()),i(c,"x"),i(c,"y"),i(c,"z"));
      assertEquals(c.toString(),c.get("writes"),writes);
    }
  }
}
