package dev.legacyconsole.client;

import com.google.gson.*;
import dev.legacyconsole.client.ui.Ps4ItemGeometry;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Ps4Visual115Test {
  private JsonObject data()throws Exception {
    try(var in=getClass().getResourceAsStream("/ps4/visual115-native.json")){
      return new Gson().fromJson(new InputStreamReader(in,StandardCharsets.UTF_8),JsonObject.class);
    }
  }
  @Test public void allPlayerColorsFollowNativeOnMapAndOffMapTypeSelection()throws Exception {
    int[] images={0,1,2,3,8,9,10,11};
    for(var value:data().getAsJsonArray("map_cases")){
      var row=value.getAsJsonObject();String type=row.get("java_type").getAsString();
      if(type.equals("REMOVED"))continue;
      int slot=java.util.Arrays.binarySearch(images,row.get("player_image").getAsInt());
      assertEquals(row.toString(),row.get("native_image").getAsInt(),Ps4MapMarkers.image(slot,MapDecoration.Type.valueOf(type)));
    }
    for(var type:MapDecoration.Type.values()){
      assertEquals(-1,Ps4MapMarkers.image(-1,type));
      assertEquals(-1,Ps4MapMarkers.image(8,type));
      if(type!=MapDecoration.Type.PLAYER&&type!=MapDecoration.Type.PLAYER_OFF_MAP&&type!=MapDecoration.Type.PLAYER_OFF_LIMITS)
        assertEquals(-1,Ps4MapMarkers.image(1,type));
    }
  }
  @Test public void offMapAtlasUsesTheSameCellCoordinatesInItsOwnTextureBank() {
    for(int slot=0;slot<8;slot++){
      int on=Ps4MapMarkers.image(slot),off=Ps4MapMarkers.image(slot,MapDecoration.Type.PLAYER_OFF_MAP);
      assertEquals(on+16,off);
      for(float edge:new float[]{0,1/16f}){
        assertEquals(Ps4MapMarkers.u(on,edge),Ps4MapMarkers.u(off,edge),0);
        assertEquals(Ps4MapMarkers.v(on,edge),Ps4MapMarkers.v(off,edge),0);
      }
    }
  }
  @Test public void coloredOffMapAtlasIsAnUnmodifiedPs4Asset()throws Exception {
    try(var in=getClass().getResourceAsStream("/assets/legacyconsole/textures/ps4/maps/additionalmapicons.png")){
      var hash=new StringBuilder();for(byte b:MessageDigest.getInstance("SHA-256").digest(in.readAllBytes()))hash.append(String.format("%02x",b&255));
      assertEquals(data().getAsJsonObject("inputs").get("additionalmapicons.png").getAsString(),hash.toString());
    }
  }
  @Test public void creativeCarriedSizeAndAnchorMatchItsImportedPs4Cursor()throws Exception {
    var c=data().getAsJsonObject("creative");var list=c.getAsJsonArray("container_matrix");
    var m=c.getAsJsonArray("pointer_matrix");var bounds=c.getAsJsonArray("pointer_bounds");
    float sourceCell=50*list.get(0).getAsFloat()/c.get("columns").getAsInt();
    for(float holder:new float[]{22,27})for(float zoom:new float[]{2f/3,1,4f/3}){
      float scale=holder/sourceCell;
      float[] r=Ps4ItemGeometry.creativeCarried(100,200,holder);
      assertEquals((100+m.get(4).getAsFloat()*scale)*zoom,r[0]*zoom,.0001f);
      assertEquals((200+m.get(5).getAsFloat()*scale)*zoom,r[1]*zoom,.0001f);
      assertEquals((bounds.get(1).getAsFloat()-bounds.get(0).getAsFloat())*m.get(0).getAsFloat()*scale*zoom,r[2]*zoom,.0001f);
      assertEquals((bounds.get(3).getAsFloat()-bounds.get(2).getAsFloat())*m.get(3).getAsFloat()*scale*zoom,r[3]*zoom,.0001f);
      assertTrue(r[2]>16);assertTrue(r[2]<holder);
    }
  }
}
