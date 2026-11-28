package dev.legacyconsole.client.ui;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class Ps4Menu113Test {
  private JsonObject nativeData() throws Exception {
    try(var in=new InputStreamReader(getClass().getResourceAsStream("/ps4/menu113-native.json"),StandardCharsets.UTF_8)) {
      return new JsonParser().parse(in).getAsJsonObject();
    }
  }
  @Test public void createPromptMatchesTheOriginalFooterDecisions() throws Exception {
    var rows=nativeData().getAsJsonArray("crafting");assertEquals(24,rows.size());
    for(var node:rows){var r=node.getAsJsonObject();boolean selection=r.get("choices").getAsInt()>0;
      boolean funded=r.get("funded").getAsBoolean();
      var actions=Ps4CraftingPrompts.actions(true,selection,funded);
      assertEquals(r.toString(),r.getAsJsonArray("prompts").get(0).getAsString().equals("5f116e91"),actions.create());
      var mouseOutside=Ps4CraftingPrompts.actions(false,selection,funded);
      assertFalse(mouseOutside.create());assertFalse(mouseOutside.information());
    }
    assertTrue(Ps4CraftingPrompts.actions(true,true,false).information());
  }
  @Test public void messageLayoutMatchesNativeArithmeticIncludingNegativeHalfRounding() throws Exception {
    for(var node:nativeData().getAsJsonArray("messages")){var r=node.getAsJsonObject();
      var actual=Ps4MessageBoxLayout.reflow(r.get("content_y").getAsFloat(),r.get("content_height").getAsFloat(),
          r.get("button_y").getAsFloat(),r.get("button_height").getAsFloat());
      assertEquals(r.get("delta").getAsFloat(),actual.delta(),0);
      assertEquals(r.get("shift").getAsFloat(),actual.shift(),0);
    }
  }
  @Test public void exportedPopupAndInputStyleMatchTheOriginalFui() throws Exception {
    var n=nativeData();
    var json=new JsonParser().parse(Files.readString(Path.of("src/main/resources/assets/legacyconsole/ps4_workstations.json"))).getAsJsonObject();
    var scene=json.getAsJsonObject("scenes").getAsJsonObject("MessageBox");
    assertEquals(n.get("message_scene_sha256"),scene.get("sha256"));
    for(String control:new String[]{"Content","Title","Button3"})
      assertEquals(n.getAsJsonObject("message_controls").get(control),scene.getAsJsonObject("controls").getAsJsonObject(control).get("matrix"));
    assertEquals(n.getAsJsonObject("text_input"),json.getAsJsonObject("typography").getAsJsonObject("FJ_TextInputInGame"));
    assertEquals(0xffffffffL,n.getAsJsonObject("text_input").get("color").getAsLong());
  }
  @Test public void mouseMovementReleasesKeyboardFocusAndControllerSelectionPersists() {
    var focus=new Ps4MenuInputFocus();focus.observe(10,20);
    assertFalse(focus.focused(false,false));focus.keyboard();assertTrue(focus.focused(false,false));
    focus.observe(10,20);assertTrue(focus.focused(false,false));
    focus.observe(11,20);assertFalse(focus.focused(false,false));assertTrue(focus.focused(true,false));
    assertTrue(focus.focused(false,true));focus.keyboard();focus.mouse();assertFalse(focus.focused(false,false));
  }
  @Test public void soldOutTradesUseTheNativeHalfOpacityWithoutALevelLock() throws Exception {
    var alpha=nativeData().getAsJsonArray("trade_opacity");
    assertEquals(alpha.get(0).getAsFloat(),Ps4TradeVisuals.selector(true,true,false).opacity(),0);
    assertEquals(alpha.get(1).getAsFloat(),Ps4TradeVisuals.selector(true,false,true).opacity(),0);
    assertTrue(Ps4TradeVisuals.selector(true,false,false).warning());
    assertFalse(Ps4TradeVisuals.selector(true,false,true).warning());
    assertFalse(Ps4TradeVisuals.selector(false,false,false).warning());
    assertTrue(Ps4TradeVisuals.resultWarning(true,true,true));
    assertFalse(Ps4TradeVisuals.resultWarning(true,true,false));
  }
  @Test public void aStaticAtlasCellCannotOverrideOneDirectionOfTheCompassAnimation() throws Exception {
    var manifest=new JsonParser().parse(Files.readString(Path.of("src/main/resources/assets/legacyconsole/ps4_default_textures.json"))).getAsJsonObject();
    for(var entry:manifest.getAsJsonObject("textures").entrySet())assertFalse(entry.getKey(),entry.getKey().contains("/compass_"));
    for(int i=0;i<32;i++)assertFalse(Files.exists(Path.of(String.format("src/main/resources/assets/minecraft/textures/item/compass_%02d.png",i))));
  }
}
