package dev.legacyconsole.client.ui;
import com.google.gson.Gson;import java.io.*;import java.nio.charset.StandardCharsets;import org.junit.Test;import static org.junit.Assert.*;
public class Ps4CreativeTabsTest {
 @Test public void everySelectedTabUsesTheNativeBaselineAndIconInset()throws Exception{
  var data=new Gson().fromJson(new InputStreamReader(getClass().getResourceAsStream("/assets/legacyconsole/ps4_pack_menus.json"),StandardCharsets.UTF_8),Ps4MenuArt.Data.class);var scene=data.scenes.get("CreativeMenu1080");
  for(int tab=0;tab<8;tab++){
   var p=Ps4CreativeTabs.selected(scene,tab);assertEquals(477+tab*120,p[0],0);assertEquals(170,p[1],0);assertEquals(502+tab*120,p[2],0);assertEquals(196,p[3],0);
  }
 }
}
