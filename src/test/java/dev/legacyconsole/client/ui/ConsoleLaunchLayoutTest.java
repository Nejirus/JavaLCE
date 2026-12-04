package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;
import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import dev.legacyconsole.port.GuiButton;
import org.junit.Test;

public class ConsoleLaunchLayoutTest {
  @Test public void controlsFollowPinnedNativeFuiMatricesAtEveryUiSize() throws Exception {
    JsonObject source;
    try(Reader reader=new InputStreamReader(getClass().getResourceAsStream(
        "/assets/legacyconsole/ps4_pack_menus.json"),StandardCharsets.UTF_8)) {
      source=new JsonParser().parse(reader).getAsJsonObject();
    }
    int previous=dev.legacyconsole.client.ClientConfig.consoleUiSize;
    try {
      for(int size:new int[]{0,1,2})for(boolean create:new boolean[]{true,false}) {
        dev.legacyconsole.client.ClientConfig.consoleUiSize=size;
        ConsoleLaunchLayout layout=new ConsoleLaunchLayout(854,480,create);
        JsonObject controls=source.getAsJsonObject("scenes").getAsJsonObject(create?"CreateWorldMenu1080":"LoadMenu1080").getAsJsonObject("controls");
        String[][] pairs={{"mode","GameModeToggle"},{"difficulty","Difficulty"},{"packs","TexturePackSelector"},{"more","MoreOptions"},{"launch",create?"NewWorld":"LoadSettings"}};
        for(String[] pair:pairs) {
          float[] rect=LceWidgets.exact(layout.place(new GuiButton(0,0,0,""),pair[0]));
          JsonArray matrix=controls.getAsJsonObject(pair[1]).getAsJsonArray("matrix");
          assertEquals(layout.x+matrix.get(4).getAsFloat()*layout.art.scale,rect[0],.001f);
          assertEquals(layout.y+matrix.get(5).getAsFloat()*layout.art.scale,rect[1],.001f);
          if(pair[0].equals("difficulty"))assertEquals(matrix.get(0).getAsFloat()*900*layout.art.scale,rect[2],.001f);
        }
        assertTrue(layout.sidebarX+layout.sidebarW<854);
        assertTrue(layout.sidebarY+layout.sidebarH<480);
      }
    } finally {dev.legacyconsole.client.ClientConfig.consoleUiSize=previous;}
  }
}
