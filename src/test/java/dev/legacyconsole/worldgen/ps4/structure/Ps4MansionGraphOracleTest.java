package dev.legacyconsole.worldgen.ps4.structure;

import com.google.gson.*;
import dev.legacyconsole.worldgen.ps4.Ps4Random;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import org.junit.*;
import static org.junit.Assert.*;

/** Original mcps4 0x79e450 runs with the same uniform RNG and direction inputs. */
public class Ps4MansionGraphOracleTest {
 @BeforeClass public static void boot(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();Ps4PieceTypes.initialize();}
 private JsonArray cases() throws IOException {
  try(var in=Objects.requireNonNull(getClass().getResourceAsStream("/worldgen/ps4-mansion-grid-vectors.json"))){return new JsonParser().parse(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray();}
 }
 private static void grid(String name,JsonArray expected,Ps4WoodlandMansionPieces.SimpleGrid actual){
  for(int x=0;x<expected.size();x++)for(int z=0;z<expected.get(x).getAsJsonArray().size();z++)assertEquals(name+" "+x+","+z,expected.get(x).getAsJsonArray().get(z).getAsInt(),actual.get(x,z));
 }
 @Test public void fiveNativeFloorGridsAndFollowingRandomValuesMatch() throws Exception {
  for(var entry:cases()){
   var c=entry.getAsJsonObject();var source=new Ps4Random(c.get("seed").getAsLong());var copy=source.copy();var layout=new Ps4WoodlandMansionPieces.MansionGrid(copy);
   grid("base "+c.get("seed"),c.getAsJsonArray("base"),layout.baseGrid);grid("third "+c.get("seed"),c.getAsJsonArray("third"),layout.thirdFloorGrid);
   for(int floor=0;floor<3;floor++)grid("rooms "+floor+" "+c.get("seed"),c.getAsJsonArray("rooms").get(floor).getAsJsonArray(),layout.floorRooms[floor]);
   assertEquals("original stream",c.get("source_after").getAsLong(),source.nextLong());assertEquals("grid stream",c.get("grid_after").getAsLong(),copy.nextLong());
  }
 }
 @Test public void completeMansionAssemblyRetainsTheNativeSourceStream() throws Exception {
  for(var entry:cases())for(var rotation:Rotation.values()){
   var c=entry.getAsJsonObject();var source=new Ps4Random(c.get("seed").getAsLong());var pieces=new ArrayList<Ps4WoodlandMansionPieces.WoodlandMansionPiece>();
   Ps4WoodlandMansionPieces.generateMansion(null,new BlockPos(0,64,0),rotation,pieces,source);
   assertTrue("mansion pieces",pieces.size()>100);assertEquals(c.get("source_after").getAsLong(),source.nextLong());
  }
 }
}
