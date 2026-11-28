package dev.legacyconsole.client;

import com.google.gson.*;
import dev.legacyconsole.network.MapPlayerState;
import io.netty.buffer.Unpooled;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.Test;
import static org.junit.Assert.*;

public class Ps4MenuPlayerTest {
  private JsonObject nativeData()throws Exception {
    try(var input=getClass().getResourceAsStream("/ps4/menu-player-native.json")){
      return new Gson().fromJson(new InputStreamReader(input,StandardCharsets.UTF_8),JsonObject.class);
    }
  }
  @Test public void mapPacketPreservesDecorationOrderAndUnownedMarkers(){
    byte[] slots={0,-1,1,7,-1};var bytes=new FriendlyByteBuf(Unpooled.buffer());
    try{
      new MapPlayerState(91,slots).encode(bytes);var decoded=new MapPlayerState(bytes);
      assertEquals(91,decoded.mapId());assertArrayEquals(slots,decoded.slots());
      ClientMapPlayers.receive(decoded.mapId(),decoded.slots());decoded.slots()[0]=7;
      assertEquals(0,ClientMapPlayers.slot(91,0));assertEquals(-1,ClientMapPlayers.slot(91,1));
      assertEquals(1,ClientMapPlayers.slot(91,2));assertEquals(7,ClientMapPlayers.slot(91,3));
    }finally{bytes.release();ClientMapPlayers.clear();}
  }
  @Test public void distinctMapsAndWorldReloadsDoNotReuseStalePlayerMappings(){
    ClientMapPlayers.receive(1,new byte[]{0,1});ClientMapPlayers.receive(2,new byte[]{1,0});
    assertEquals(0,ClientMapPlayers.slot(1,0));assertEquals(1,ClientMapPlayers.slot(2,0));
    assertEquals(-1,ClientMapPlayers.slot(1,2));ClientMapPlayers.clear();
    assertEquals(-1,ClientMapPlayers.slot(1,0));assertEquals(-1,ClientMapPlayers.slot(2,0));
  }
  @Test public void playerArrowCellsUseTheOriginalFourColumnAtlas()throws Exception {
    var map=nativeData().getAsJsonObject("map");int columns=map.get("atlas_columns").getAsInt();
    var cells=map.getAsJsonArray("player_images");
    for(int slot=0;slot<cells.size();slot++){
      int image=cells.get(slot).getAsInt();assertEquals(image,Ps4MapMarkers.image(slot));
      assertEquals((image%columns)/(float)columns,Ps4MapMarkers.u(image,0),0);
      assertEquals((image%columns+1)/(float)columns,Ps4MapMarkers.u(image,1/16f),0);
      assertEquals((image/columns)/(float)columns,Ps4MapMarkers.v(image,0),0);
      assertEquals((image/columns+1)/(float)columns,Ps4MapMarkers.v(image,1/16f),0);
    }
    assertEquals(-1,Ps4MapMarkers.image(-1));assertEquals(-1,Ps4MapMarkers.image(8));
  }
  @Test public void allBedColorsAndBothPassesMatchThePs4Palette()throws Exception {
    for(var row:nativeData().getAsJsonObject("bed").getAsJsonArray("colors")){
      var c=row.getAsJsonObject();int id=c.get("id").getAsInt();
      assertEquals(c.get("rgb").getAsInt(),Ps4BedItems.color(id,0));
      assertEquals(-1,Ps4BedItems.color(id,1));
    }
    assertEquals(Ps4BedItems.color(0,0),Ps4BedItems.color(16,0));
  }
  @Test public void unavailableSelectorOpacityMatchesTheOriginalIntegerDrawState()throws Exception {
    var data=nativeData().getAsJsonObject("crafting");float divisor=data.get("divisor").getAsFloat();
    assertEquals(data.get("unavailable").getAsFloat()/divisor,Ps4GuiItemOpacity.UNAVAILABLE,0);
    assertEquals(1,data.get("available").getAsFloat()/divisor,0);
  }
  @Test public void warningPositionMatchesTheOriginalRedSlotRoutineAtEverySceneScale()throws Exception {
    var nativeWarning=nativeData().getAsJsonObject("crafting").getAsJsonObject("warning_positions");
    for(var row:nativeWarning.getAsJsonArray("cases"))for(float scale:new float[]{.25f,.5f,2f/3,1,2}){
      var c=row.getAsJsonObject();var rect=dev.legacyconsole.client.ui.Ps4ItemGeometry.warning(
          c.get("x").getAsFloat()*scale,c.get("y").getAsFloat()*scale,
          c.get("width").getAsFloat()*scale,c.get("height").getAsFloat()*scale,scale);
      assertEquals(c.get("warning_x").getAsFloat()*scale,rect[0],.0001f);
      assertEquals(c.get("warning_y").getAsFloat()*scale,rect[1],.0001f);
      assertEquals(nativeWarning.getAsJsonArray("size").get(0).getAsFloat()*scale,rect[2],0);
      assertEquals(nativeWarning.getAsJsonArray("size").get(1).getAsFloat()*scale,rect[3],0);
    }
  }
  @Test public void shippedBedLayersMapAtlasAndWarningAreTheExportedPs4Images()throws Exception {
    var data=nativeData();
    for(var row:data.getAsJsonObject("bed").getAsJsonArray("layers")){
      var layer=row.getAsJsonObject();assertResource("textures/item/ps4_"+layer.get("name").getAsString()+".png",layer.get("sha256").getAsString());
    }
    assertResource("textures/ps4/maps/mapicons.png",data.getAsJsonObject("inputs").get("mapicons.png").getAsString());
    assertResource("textures/lce/ps4/crafting/warning.png",data.getAsJsonObject("crafting").getAsJsonObject("warning").get("sha256").getAsString());
  }
  private void assertResource(String path,String hash)throws Exception {
    try(var input=getClass().getResourceAsStream("/assets/legacyconsole/"+path)){
      assertNotNull(path,input);StringBuilder hex=new StringBuilder();
      for(byte value:MessageDigest.getInstance("SHA-256").digest(input.readAllBytes()))hex.append(String.format("%02x",value&255));
      assertEquals(path,hash,hex.toString());
    }
  }
}
