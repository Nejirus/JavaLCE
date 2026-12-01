package dev.legacyconsole.worldgen.ps4.structure;
import com.google.gson.*;
import dev.legacyconsole.worldgen.ps4.Ps4Random;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import java.util.*;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.junit.*;
import static org.junit.Assert.*;
public class Ps4MonumentGraphOracleTest {
 @BeforeClass public static void boot(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();Ps4PieceTypes.initialize();}
 @Test public void nativeRoomGraphMatchesBeforeFitting() throws Exception {
  try(var in=Objects.requireNonNull(getClass().getResourceAsStream("/worldgen/ps4-monument-room-vectors.json"))){
   for(var value:new JsonParser().parse(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray()){
    var c=value.getAsJsonObject();var building=new Ps4OceanMonumentPieces.MonumentBuilding(new Ps4Random(0),-29,-29,Direction.SOUTH);var random=new Ps4Random(c.get("seed").getAsLong());
    var method=building.getClass().getDeclaredMethod("generateRoomGraph",Random.class);method.setAccessible(true);List<Ps4OceanMonumentPieces.RoomDefinition> rooms=(List<Ps4OceanMonumentPieces.RoomDefinition>)method.invoke(building,random);
    var expected=c.getAsJsonArray("rooms");String context="seed "+c.get("seed");assertEquals(context,expected.size(),rooms.size());
    for(int i=0;i<rooms.size();i++){
     var r=rooms.get(i);var e=expected.get(i).getAsJsonObject();assertEquals(context+" order "+i,e.get("id").getAsInt(),r.index);
     for(int d=0;d<6;d++){assertEquals(context+" room "+r.index+" open "+d,e.getAsJsonArray("open").get(d).getAsInt()!=0,r.hasOpening[d]);assertEquals(context+" room "+r.index+" connection "+d,e.getAsJsonArray("connections").get(d).getAsInt(),r.connections[d]==null?-1:r.connections[d].index);}
    }
    assertEquals(context+" RNG",c.get("after").getAsLong(),random.nextLong());
   }
  }
 }
 @Test public void nativeRoomPieceTypesBoundsFacingAndFollowingRandomMatch() throws Exception {
  try(var in=Objects.requireNonNull(getClass().getResourceAsStream("/worldgen/ps4-monument-graph-vectors.json"))){
   for(var value:new JsonParser().parse(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray()){
    var c=value.getAsJsonObject();var random=new Ps4Random(c.get("seed").getAsLong());var building=new Ps4OceanMonumentPieces.MonumentBuilding(random,-29,-29,Direction.SOUTH);
    Field field=building.getClass().getDeclaredField("childPieces");field.setAccessible(true);List<StructurePiece> pieces=(List<StructurePiece>)field.get(building);var expected=c.getAsJsonArray("pieces");
    assertEquals("seed "+c.get("seed"),expected.size(),pieces.size());
    for(int i=0;i<pieces.size();i++){
     var piece=pieces.get(i);var e=expected.get(i).getAsJsonObject();String context="seed "+c.get("seed")+" piece "+i;
     assertEquals(context,e.get("type").getAsString().replaceFirst("^N19OceanMonumentPieces[0-9]+","").replaceFirst("E$",""),piece.getClass().getSimpleName());
     var b=piece.getBoundingBox();int[] actual={b.minX(),b.minY(),b.minZ(),b.maxX(),b.maxY(),b.maxZ()};for(int axis=0;axis<6;axis++)assertEquals(context+" bound "+axis,e.getAsJsonArray("box").get(axis).getAsInt(),actual[axis]);
     assertEquals(context,e.get("direction").getAsInt(),piece.getOrientation().get3DDataValue());
    }
    assertEquals("seed "+c.get("seed")+" RNG",c.get("after").getAsLong(),random.nextLong());
   }
  }
 }
}
