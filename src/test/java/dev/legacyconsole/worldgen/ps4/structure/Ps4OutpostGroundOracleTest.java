package dev.legacyconsole.worldgen.ps4.structure;
import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
/** Original 0x532d70 with controlled preview heights and fluid predicates. */
public class Ps4OutpostGroundOracleTest {
 @Test public void accessoryCandidateOffsetsAndFollowingRngMatch()throws Exception {
  for(var v:Ps4VillageGraphOracleTest.cases("ps4-outpost-offset-vectors.json")){var c=v.getAsJsonObject();var random=new java.util.Random(c.get("seed").getAsLong());var offsets=Ps4TemplateStructures.outpostCandidates(random,new net.minecraft.core.BlockPos(0,90,0));for(int i=0;i<4;i++){var p=c.getAsJsonArray("offsets").get(i).getAsJsonArray();assertEquals(new net.minecraft.core.BlockPos(p.get(0).getAsInt(),p.get(1).getAsInt(),p.get(2).getAsInt()),offsets.get(i));}assertEquals(c.get("after").getAsLong(),random.nextLong());}
 }
 @Test public void towerAndAccessoryHeightsAndRejectionsMatchTheNativeRoutine() throws Exception {
  try(var in=getClass().getResourceAsStream("/worldgen/ps4-outpost-ground-vectors.json")){
   JsonArray cases=new JsonParser().parse(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray();assertEquals(72,cases.size());
   for(var value:cases){var c=value.getAsJsonObject();int[] heights=new int[5];for(int i=0;i<5;i++)heights[i]=c.getAsJsonArray("heights").get(i).getAsInt();
    int result=Ps4TemplateStructures.outpostHeight(heights,c.get("accessory").getAsBoolean(),c.get("wet").getAsInt()!=0);
    if(c.get("accepted").getAsBoolean())assertEquals(c.toString(),c.get("y").getAsInt(),result);else assertEquals(c.toString(),Integer.MIN_VALUE,result);
   }
  }
 }
}
