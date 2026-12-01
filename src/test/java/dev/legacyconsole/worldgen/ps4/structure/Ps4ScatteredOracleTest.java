package dev.legacyconsole.worldgen.ps4.structure;
import com.google.gson.*;import java.util.*;import net.minecraft.core.*;import net.minecraft.world.level.block.*;import net.minecraft.world.level.levelgen.structure.*;
import org.junit.*;import static org.junit.Assert.*;
public class Ps4ScatteredOracleTest {
 @BeforeClass public static void boot(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();Ps4PieceTypes.initialize();}
 @Test public void hutsAndTempleConstructorsMatchNativeOrientationBoundsAndRng()throws Exception{
  for(var v:Ps4VillageGraphOracleTest.cases("ps4-scattered-start-vectors.json")){
   var c=v.getAsJsonObject();String kind=c.get("kind").getAsString();if(kind.equals("igloo"))continue;var random=new Random(c.get("seed").getAsLong());int x=c.get("x").getAsInt(),z=c.get("z").getAsInt();StructurePiece piece=switch(kind){case "hut"->new Ps4SwamplandHutPiece(random,x,z);case "desert"->new Ps4DesertPyramidPiece(random,x,z);case "jungle"->new Ps4JunglePyramidPiece(random,x,z);default->throw new AssertionError(kind);};var b=piece.getBoundingBox();int[] bounds={b.minX(),b.minY(),b.minZ(),b.maxX(),b.maxY(),b.maxZ()};for(int j=0;j<6;j++)assertEquals(c.toString(),c.getAsJsonArray("box").get(j).getAsInt(),bounds[j]);assertEquals(c.toString(),Direction.from3DDataValue(c.get("direction").getAsInt()),piece.getOrientation());assertEquals(c.toString(),c.get("after").getAsLong(),random.nextLong());
  }
 }
 @Test public void nativeGroundAverageClampsSeaLevelAndHonorsPartialClips()throws Exception {
  for(var v:Ps4VillageGraphOracleTest.cases("ps4-scattered-ground-vectors.json")){
   var c=v.getAsJsonObject();var random=new Random(c.get("seed").getAsLong());Ps4ScatteredFeaturePiece piece=c.get("kind").getAsString().equals("hut")?new Ps4SwamplandHutPiece(random,-160,992):new Ps4JunglePyramidPiece(random,-160,992);int profile=c.get("profile").getAsInt();int[] count={0};
   var world=(net.minecraft.world.level.LevelAccessor)java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(),new Class[]{net.minecraft.world.level.LevelAccessor.class},(proxy,method,args)->{
    if(method.getName().equals("getHeightmapPos")){count[0]++;var pos=(BlockPos)args[1];int y=profile==0?50:profile==1?70:58+Math.floorMod(pos.getX()*13+pos.getZ()*7,19);return pos.atY(y);}throw new AssertionError(method.toString());
   });int[] b=new int[6];for(int i=0;i<6;i++)b[i]=c.getAsJsonArray("clip").get(i).getAsInt();assertEquals(c.get("accepted").getAsBoolean(),piece.updateAverageGroundHeight(world,new BoundingBox(b[0],b[1],b[2],b[3],b[4],b[5]),0));assertEquals(c.get("height").getAsInt(),piece.heightPosition);assertEquals(c.get("queries").getAsInt(),count[0]);var box=piece.getBoundingBox();int[] actual={box.minX(),box.minY(),box.minZ(),box.maxX(),box.maxY(),box.maxZ()};for(int i=0;i<6;i++)assertEquals(c.toString(),c.getAsJsonArray("box").get(i).getAsInt(),actual[i]);
  }
 }
 @Test public void iglooTopShaftAndBasementOriginsMatchOriginalPostProcess()throws Exception{
  Map<Long,JsonObject> constructors=new HashMap<>();for(var v:Ps4VillageGraphOracleTest.cases("ps4-scattered-start-vectors.json")){var c=v.getAsJsonObject();if(c.get("kind").getAsString().equals("igloo"))constructors.put(c.get("seed").getAsLong(),c);}
  for(var v:Ps4VillageGraphOracleTest.cases("ps4-igloo-placement-vectors.json")){
   var c=v.getAsJsonObject();var start=constructors.get(c.get("seed").getAsLong());int[] b=new int[6];for(int i=0;i<6;i++)b[i]=start.getAsJsonArray("box").get(i).getAsInt();var box=new BoundingBox(b[0],b[1],b[2],b[3],b[4],b[5]);var direction=Direction.from3DDataValue(start.get("direction").getAsInt());var random=new Random(c.get("seed").getAsLong());assertEquals(direction,Ps4ScatteredFeaturePiece.getRandomHorizontalDirection(random));assertEquals(c.get("basement").getAsBoolean(),random.nextDouble()<.5);assertEquals(c.get("sections").getAsInt(),random.nextInt(8)+4);
   var pieces=new ArrayList<StructurePiece>();Ps4TemplateStructures.iglooPieces(box,direction,c.get("height").getAsInt(),true,c.get("sections").getAsInt(),pieces);var expected=c.getAsJsonArray("placements");assertEquals(expected.size(),pieces.size());
   for(int i=0;i<pieces.size();i++){var e=expected.get(i).getAsJsonObject();var p=(Ps4TemplatePiece)pieces.get(i);var pos=e.getAsJsonArray("position");assertEquals(c+" part "+i,new BlockPos(pos.get(0).getAsInt(),pos.get(1).getAsInt(),pos.get(2).getAsInt()),p.position());assertEquals(Rotation.values()[e.get("rotation").getAsInt()],p.getRotation());assertEquals("igloo/igloo_"+new String[]{"top","middle","bottom"}[e.get("template").getAsInt()],p.templateName());}
  }
 }
}
