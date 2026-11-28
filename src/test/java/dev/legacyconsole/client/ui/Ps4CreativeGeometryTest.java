package dev.legacyconsole.client.ui;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class Ps4CreativeGeometryTest {
  private JsonObject data()throws Exception {
    try(var in=getClass().getResourceAsStream("/ps4/creative116-native.json")) {
      return new Gson().fromJson(new InputStreamReader(in,StandardCharsets.UTF_8),JsonObject.class);
    }
  }
  @Test public void catalogueAndQuickSelectUseOriginalRoundedSlotRectangles()throws Exception {
    var data=data();float cell=data.getAsJsonArray("slot_cases").get(0).getAsJsonObject().get("width").getAsFloat();
    for(var value:data.getAsJsonArray("slot_cases")) {
      var row=value.getAsJsonObject();var rect=row.getAsJsonArray("rectangle");
      float scale=27/cell;boolean hotbar=row.get("control").getAsString().equals("hotbarList");
      float[] actual=Ps4ItemGeometry.creativeViewport(10,20,27,hotbar);
      assertEquals(10+rect.get(0).getAsFloat()*scale,actual[0],.0001f);
      assertEquals(20+rect.get(2).getAsFloat()*scale,actual[1],.0001f);
      assertEquals((rect.get(1).getAsFloat()-rect.get(0).getAsFloat())*scale,actual[2],.0001f);
      assertEquals((rect.get(3).getAsFloat()-rect.get(2).getAsFloat())*scale,actual[3],.0001f);
    }
  }
  @Test public void screenSpaceSlotAndCursorSizesFollowPs4AtEveryAspectAndGuiScale()throws Exception {
    var data=data();var reference=data.getAsJsonArray("reference");var cursor=data.getAsJsonObject("cursor");
    var matrix=cursor.getAsJsonArray("matrix");var bounds=cursor.getAsJsonArray("bounds");
    int[][] windows={{640,360},{720,540},{720,450},{756,491},{427,240},{320,240},{480,270}};
    for(int[] window:windows)for(int size=0;size<3;size++) {
      float nativeScale=Math.min(window[0]/reference.get(0).getAsFloat(),window[1]/reference.get(1).getAsFloat());
      float zoom=Ps4UiScale.factor(size),bridge=Ps4ItemGeometry.creativeReferenceScale(window[0],window[1],27);
      for(var value:data.getAsJsonArray("slot_cases")) {
        var row=value.getAsJsonObject();var rect=row.getAsJsonArray("rectangle");
        var actual=Ps4ItemGeometry.creativeViewport(0,0,27,row.get("control").getAsString().equals("hotbarList"));
        assertEquals((rect.get(1).getAsFloat()-rect.get(0).getAsFloat())*nativeScale*zoom,actual[2]*bridge*zoom,.0001f);
        assertEquals((rect.get(3).getAsFloat()-rect.get(2).getAsFloat())*nativeScale*zoom,actual[3]*bridge*zoom,.0001f);
      }
      var carried=Ps4ItemGeometry.creativeCarried(100,200,27);
      assertEquals((bounds.get(1).getAsFloat()-bounds.get(0).getAsFloat())*matrix.get(0).getAsFloat()*nativeScale*zoom,carried[2]*bridge*zoom,.0001f);
      assertEquals((bounds.get(3).getAsFloat()-bounds.get(2).getAsFloat())*matrix.get(3).getAsFloat()*nativeScale*zoom,carried[3]*bridge*zoom,.0001f);
      var fit=ConsoleContainerScale.fitScale(window[0],window[1],0,0,321,248,window[1]-39,bridge*zoom);
      var panel=fit.rectangle(0,0,321,248);
      assertTrue(panel[0]>=window[0]*.05f-.001);
      assertTrue(panel[1]>=window[1]*.05f-.001);
      assertTrue(panel[0]+panel[2]<=window[0]*.95f+.001);
      assertTrue(panel[1]+panel[3]<=window[1]-39+.001);
    }
  }
}
