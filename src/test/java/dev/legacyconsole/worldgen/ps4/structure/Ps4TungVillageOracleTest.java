package dev.legacyconsole.worldgen.ps4.structure;
import com.google.gson.*;import dev.legacyconsole.worldgen.*;import java.util.*;
import net.minecraft.core.*;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.block.Rotation;
import org.junit.*;import static org.junit.Assert.*;
/** Original grid + biome eligibility + assembled finite validity for tung / Classic / Small. */
public class Ps4TungVillageOracleTest {
 @BeforeClass public static void boot(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();Ps4PieceTypes.initialize();}
 @Test public void noExtraVillageInAnyClassicChunkAndEveryAcceptedPieceMatches()throws Exception{
  var generator=new LegacyChunkGenerator(RegistryAccess.builtin().registryOrThrow(Registry.BIOME_REGISTRY),"tung".hashCode(),Ps4WorldSize.CLASSIC,true,Ps4BiomeScale.SMALL);
  Map<ChunkPos,JsonObject> expected=new HashMap<>();for(var v:Ps4VillageGraphOracleTest.cases("ps4-tung-village-vectors.json")){var c=v.getAsJsonObject();var p=c.getAsJsonArray("chunk");expected.put(new ChunkPos(p.get(0).getAsInt(),p.get(1).getAsInt()),c);}
  int eligibleCount=0,validCount=0,pieceCount=0;
  for(int x=-27;x<27;x++)for(int z=-27;z<27;z++){
   var pos=new ChunkPos(x,z);var c=expected.get(pos);boolean eligible=c!=null&&c.get("eligible").getAsBoolean(),valid=eligible&&c.get("valid").getAsBoolean();assertEquals("eligibility "+pos,eligible,generator.ps4Structures().eligible(Ps4Structures.Kind.VILLAGE,x,z));var start=generator.ps4Structures().plan(Ps4Structures.Kind.VILLAGE,x,z);assertEquals("false positive/negative "+pos,valid,start.isValid());if(!eligible)continue;eligibleCount++;
   var random=Ps4StructureRandom.start(generator.seed(),x,z);var pieces=Ps4Village.generate(generator,Ps4Structures.HEIGHT,random,x,z);assertEquals("RNG "+pos,c.get("after").getAsLong(),random.nextLong());if(!valid){assertTrue(pieces.isEmpty());continue;}validCount++;var wanted=c.getAsJsonArray("pieces");assertEquals(wanted.size(),pieces.size());
   for(int i=0;i<pieces.size();i++){var p=pieces.get(i);var e=wanted.get(i).getAsJsonObject();String context=pos+" piece "+i;assertEquals(context,e.get("template").getAsString(),p.templateName());var q=e.getAsJsonArray("position");assertEquals(context,new BlockPos(q.get(0).getAsInt(),q.get(1).getAsInt(),q.get(2).getAsInt()),p.position());assertEquals(context,Rotation.values()[e.get("rotation").getAsInt()],p.getRotation());var b=p.getBoundingBox();int[] box={b.minX(),b.minY(),b.minZ(),b.maxX(),b.maxY(),b.maxZ()};for(int j=0;j<6;j++)assertEquals(context,e.getAsJsonArray("box").get(j).getAsInt(),box[j]);pieceCount++;}
  }
  assertEquals(9,eligibleCount);assertEquals(7,validCount);assertEquals(418,pieceCount);
 }
}
