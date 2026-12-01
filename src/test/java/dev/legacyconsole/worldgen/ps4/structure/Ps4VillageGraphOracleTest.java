package dev.legacyconsole.worldgen.ps4.structure;
import com.google.gson.*;
import dev.legacyconsole.worldgen.*;
import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;
import net.minecraft.core.*;import net.minecraft.world.level.ChunkPos;import net.minecraft.world.level.block.Rotation;
import org.junit.*;import static org.junit.Assert.*;
/** Original 0x754540/0x5579a0/0x558130 with the same target terrain/biome inputs. */
public class Ps4VillageGraphOracleTest {
 @BeforeClass public static void boot(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();Ps4PieceTypes.initialize();}
 static JsonArray cases(String name)throws IOException{try(var in=Objects.requireNonNull(Ps4VillageGraphOracleTest.class.getResourceAsStream("/worldgen/"+name))){return new JsonParser().parse(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray();}}
 @Test public void everyPieceInEightNativeVillagesMatchesIncludingAllCoordinatesAndRotation()throws Exception{
  var registry=RegistryAccess.builtin().registryOrThrow(Registry.BIOME_REGISTRY);Map<Long,LegacyChunkGenerator> generators=new HashMap<>();int count=0;
  for(var value:cases("ps4-village-graph-vectors.json")){
   var c=value.getAsJsonObject();long seed=c.get("seed").getAsLong();var generator=generators.computeIfAbsent(seed,s->new LegacyChunkGenerator(registry,s,Ps4WorldSize.LARGE,true));var chunk=c.getAsJsonArray("chunk");int x=chunk.get(0).getAsInt(),z=chunk.get(1).getAsInt();assertTrue(generator.ps4Structures().eligible(Ps4Structures.Kind.VILLAGE,x,z));
   var random=Ps4StructureRandom.start(seed,x,z);var pieces=Ps4Village.generate(generator,Ps4Structures.HEIGHT,random,x,z);var expected=c.getAsJsonArray("pieces");assertEquals("seed "+seed+" chunk "+chunk,expected.size(),pieces.size());
   for(int i=0;i<pieces.size();i++){
    var e=expected.get(i).getAsJsonObject();var p=pieces.get(i);String context="seed "+seed+" "+chunk+" piece "+i;
    assertEquals(context,e.get("template").getAsString(),p.templateName());var pos=e.getAsJsonArray("position");assertEquals(context,new BlockPos(pos.get(0).getAsInt(),pos.get(1).getAsInt(),pos.get(2).getAsInt()),p.position());assertEquals(context,Rotation.values()[e.get("rotation").getAsInt()],p.getRotation());var b=p.getBoundingBox();int[] bounds={b.minX(),b.minY(),b.minZ(),b.maxX(),b.maxY(),b.maxZ()};for(int j=0;j<6;j++)assertEquals(context+" bounds "+j,e.getAsJsonArray("box").get(j).getAsInt(),bounds[j]);
    var restored=new Ps4TemplatePiece(null,p.createTag(null));assertEquals(context,p.position(),restored.position());assertEquals(context,p.getRotation(),restored.getRotation());assertEquals(context,p.templateName(),restored.templateName());count++;
   }
   assertEquals("following RNG "+chunk,c.get("after").getAsLong(),random.nextLong());
  }
  assertEquals(553,count);
 }
 @Test public void originalCandidateGridMatchesAllFourWorldSizesAndSignedCells()throws Exception{
  var registry=RegistryAccess.builtin().registryOrThrow(Registry.BIOME_REGISTRY);
  for(var value:cases("ps4-village-grid-vectors.json")){
   var c=value.getAsJsonObject();int chunks=c.get("worldChunks").getAsInt();Ps4WorldSize size=Arrays.stream(Ps4WorldSize.values()).filter(s->s.blocks/16==chunks).findFirst().orElseThrow();var placement=new Ps4StructurePlacement(new LegacyChunkGenerator(registry,c.get("seed").getAsLong(),size,true));var expected=new HashSet<ChunkPos>();for(var v:c.getAsJsonArray("matches")){var p=v.getAsJsonArray();expected.add(new ChunkPos(p.get(0).getAsInt(),p.get(1).getAsInt()));}
   int spacing=Ps4StructurePlacement.villageSpacing(chunks);
   for(int x=c.get("min").getAsInt();x<=c.get("max").getAsInt();x++)for(int z=c.get("min").getAsInt();z<=c.get("max").getAsInt();z++){var p=new ChunkPos(x,z);assertEquals(c.get("seed")+" "+size+" "+p,expected.contains(p),placement.grid(x,z,spacing,7,10387312).equals(p));}
  }
 }
}
