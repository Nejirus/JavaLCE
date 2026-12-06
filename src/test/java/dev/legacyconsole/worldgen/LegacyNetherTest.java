package dev.legacyconsole.worldgen;
import com.google.gson.*;
import dev.legacyconsole.worldgen.ps4.*;
import java.io.*;import java.nio.charset.StandardCharsets;import java.security.*;import java.util.*;import java.util.zip.GZIPInputStream;
import net.minecraft.core.*;import net.minecraft.world.level.*;import net.minecraft.world.level.biome.*;import net.minecraft.world.level.block.Blocks;import net.minecraft.world.level.levelgen.*;
import org.junit.*;import static org.junit.Assert.*;
public class LegacyNetherTest {
 @BeforeClass public static void boot(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();}
 private static String hash(byte[] a)throws Exception{StringBuilder s=new StringBuilder();for(byte b:MessageDigest.getInstance("SHA-256").digest(a))s.append(String.format("%02x",b&255));return s.toString();}
 @Test public void nativeTerrainSurfaceAndCavesMatch192OriginalChunks()throws Exception{
  JsonArray cases=new JsonParser().parse(new InputStreamReader(new GZIPInputStream(getClass().getResourceAsStream("/worldgen/ps4-nether195.json.gz")),StandardCharsets.UTF_8)).getAsJsonArray();int wart=0;assertEquals(192,cases.size());
  for(var entry:cases){var c=entry.getAsJsonObject();long seed=c.get("seed").getAsLong();int width=c.get("width").getAsInt(),x=c.get("x").getAsInt(),z=c.get("z").getAsInt();
   var t=new Ps4NetherTerrain(seed,width);byte[] b=t.baseChunk(x,z);assertEquals(c.toString(),c.get("base").getAsString(),hash(b));t.buildSurfaces(x,z,b);assertEquals(c.toString(),c.get("surface").getAsString(),hash(b));for(byte v:b)if((v&255)==115)wart++;
   new Ps4NetherCaves().carve(seed,x,z,b);assertEquals(c.toString(),c.get("caves").getAsString(),hash(b));
  }assertTrue("Natural soul-sand wart must be represented",wart>0);
 }
 @Test public void wallsSealAllFourSidesAtEverySize(){
  int[] widths={288,352,512,640};
  for(Ps4WorldSize size:Ps4WorldSize.values()){
   assertEquals(widths[size.ordinal()],size.netherBlocks());int h=size.netherChunks()/2;
   for(int[] corner:new int[][]{{-h,-h},{-h,h-1},{h-1,-h},{h-1,h-1}}){byte[] b=new Ps4NetherTerrain(12345,size.netherChunks()).baseChunk(corner[0],corner[1]);new Ps4NetherTerrain(12345,size.netherChunks()).buildSurfaces(corner[0],corner[1],b);
    int edgeX=corner[0]<0?0:15,edgeZ=corner[1]<0?0:15;
    for(int y=0;y<128;y++)for(int a=0;a<16;a++){assertEquals(7,b[(edgeX*16+a)*128+y]);assertEquals(7,b[(a*16+edgeZ)*128+y]);}
   }
   assertNull(LegacyNetherBorder.mask(size,0,0));assertNull(LegacyNetherBorder.mask(size,h,0));assertNotNull(LegacyNetherBorder.mask(size,-h,0));
  }
 }
 @Test public void largeNetherBiomeScaleEqualsUnmodifiedJavaAcrossSeeds(){
  var registry=RegistryAccess.builtin().registryOrThrow(Registry.BIOME_REGISTRY);
  for(long seed:new long[]{0,1,-1,12345,82944867}){
   BiomeSource vanilla=MultiNoiseBiomeSource.Preset.NETHER.biomeSource(registry,seed);var large=new LegacyNetherBiomeSource(registry,seed,Ps4BiomeScale.LARGE);var medium=new LegacyNetherBiomeSource(registry,seed,Ps4BiomeScale.MEDIUM);var small=new LegacyNetherBiomeSource(registry,seed,Ps4BiomeScale.SMALL);
   Set<Biome> sampled=new HashSet<>();for(int x=-128;x<=128;x+=7)for(int z=-128;z<=128;z+=7){assertSame(vanilla.getNoiseBiome(x,0,z),large.getNoiseBiome(x,0,z));assertSame(vanilla.getNoiseBiome(x*2,0,z*2),medium.getNoiseBiome(x,0,z));assertSame(vanilla.getNoiseBiome(x*4,0,z*4),small.getNoiseBiome(x,0,z));sampled.add(small.getNoiseBiome(x,0,z));}assertEquals(5,sampled.size());
  }
 }
 @Test public void newNetherGeneratorKeepsWorldPositionAndLights(){
  var registry=RegistryAccess.builtin().registryOrThrow(Registry.BIOME_REGISTRY);var g=new LegacyNetherChunkGenerator(registry,12345,Ps4WorldSize.SMALL,true,Ps4BiomeScale.MEDIUM);var h=dev.legacyconsole.worldgen.ps4.structure.Ps4Structures.HEIGHT;
  var c=new net.minecraft.world.level.chunk.ProtoChunk(new ChunkPos(-4,6),net.minecraft.world.level.chunk.UpgradeData.EMPTY,h);g.fillFromNoise(Runnable::run,null,c).join();
  assertTrue(c.getLights().count()>0);c.getLights().forEach(p->{assertEquals(-4,p.getX()>>4);assertEquals(6,p.getZ()>>4);});
  for(int x=0;x<16;x+=5)for(int z=0;z<16;z+=5){var column=g.getBaseColumn(-64+x,96+z,h);for(int y=0;y<128;y++)assertEquals(column.getBlockState(new BlockPos(-64+x,y,96+z)),c.getBlockState(new BlockPos(-64+x,y,96+z)));}
  assertEquals(Ps4BiomeScale.MEDIUM,g.withSeed(23).scale());assertEquals(Ps4WorldSize.SMALL,g.withSeed(23).size());assertEquals(23,g.withSeed(23).seed());
 }
 @Test public void fortressPlacementMatches16CompleteNativeGrids()throws Exception{
  JsonArray cases=new JsonParser().parse(new InputStreamReader(new GZIPInputStream(getClass().getResourceAsStream("/worldgen/ps4-nether-grid195.json.gz")),StandardCharsets.UTF_8)).getAsJsonArray();
  for(var entry:cases){var c=entry.getAsJsonObject();Ps4WorldSize size=Arrays.stream(Ps4WorldSize.values()).filter(v->v.blocks/16==c.get("width").getAsInt()).findFirst().orElseThrow();Set<String> expected=new HashSet<>();for(var hit:c.getAsJsonArray("hits"))expected.add(hit.toString());int half=size.netherChunks()/2;
   for(int x=-half;x<half;x++)for(int z=-half;z<half;z++)assertEquals(c+":"+x+","+z,expected.contains("["+x+","+z+"]"),LegacyNetherPlacement.candidate(c.get("seed").getAsLong(),size,x,z));
  }
 }
 @Test public void fortressPiecesMatch48NativeAssembliesIncludingXYZAndRotation()throws Exception{
  JsonArray cases=new JsonParser().parse(new InputStreamReader(new GZIPInputStream(getClass().getResourceAsStream("/worldgen/ps4-nether-fortresses195.json.gz")),StandardCharsets.UTF_8)).getAsJsonArray();var registry=RegistryAccess.builtin().registryOrThrow(Registry.BIOME_REGISTRY);
  for(var entry:cases){var c=entry.getAsJsonObject();Ps4WorldSize size=Arrays.stream(Ps4WorldSize.values()).filter(v->v.blocks/16==c.get("width").getAsInt()).findFirst().orElseThrow();
   var generator=new LegacyNetherChunkGenerator(registry,c.get("seed").getAsLong(),size,true,Ps4BiomeScale.SMALL);var start=new LegacyNetherStructures.Fortress(generator,new ChunkPos(c.get("x").getAsInt(),c.get("z").getAsInt()));start.build();JsonArray pieces=c.getAsJsonArray("pieces");assertEquals(c.toString(),pieces.size(),start.getPieces().size());
   for(int i=0;i<pieces.size();i++){var expected=pieces.get(i).getAsJsonObject();var actual=start.getPieces().get(i);var box=actual.getBoundingBox();String label="seed="+c.get("seed")+" size="+size+" piece="+i;
    String type=actual.getClass().getSimpleName().equals("StartPiece")?"StartPiece":actual.getClass().getSimpleName();assertTrue(label,expected.get("type").getAsString().endsWith(type.length()+type+"E"));
    int[] coordinates={box.minX(),box.minY(),box.minZ(),box.maxX(),box.maxY(),box.maxZ()};for(int a=0;a<6;a++)assertEquals(label+" axis="+a,expected.getAsJsonArray("box").get(a).getAsInt(),coordinates[a]);
    assertEquals(label,expected.get("direction").getAsInt(),actual.getOrientation()==null?-1:actual.getOrientation().get3DDataValue());assertEquals(label,expected.get("depth").getAsInt(),actual.getGenDepth());
   }
  }
 }
}
