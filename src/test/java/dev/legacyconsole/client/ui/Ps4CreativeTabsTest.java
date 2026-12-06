package dev.legacyconsole.client.ui;
import com.google.gson.*;import java.io.*;import java.nio.charset.StandardCharsets;import org.junit.Test;import static org.junit.Assert.*;
public class Ps4CreativeTabsTest {
 @Test public void allEightSelectedFramesAndIconsMatchTheOriginalTimeline()throws Exception{
  var gson=new Gson();var data=gson.fromJson(new InputStreamReader(getClass().getResourceAsStream("/assets/legacyconsole/ps4_pack_menus.json"),StandardCharsets.UTF_8),Ps4MenuArt.Data.class);var scene=data.scenes.get("CreativeMenu1080");
  var source=new JsonParser().parse(new InputStreamReader(getClass().getResourceAsStream("/ps4/creative-tabs128-native.json"),StandardCharsets.UTF_8)).getAsJsonObject();
  for(var row:source.getAsJsonArray("selected_tabs")){
   var expected=row.getAsJsonObject();int tab=expected.get("tab").getAsInt();var actual=Ps4CreativeTabs.selected(scene,tab);var nodes=expected.getAsJsonArray("nodes");
   for(int n=0;n<2;n++){var m=nodes.get(n).getAsJsonObject().getAsJsonArray("matrix");assertEquals("tab "+tab+" node "+n+" X",m.get(4).getAsFloat(),actual[n*2],0);assertEquals("tab "+tab+" node "+n+" Y",m.get(5).getAsFloat(),actual[n*2+1],0);}
  }
 }
}
