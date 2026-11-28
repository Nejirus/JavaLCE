package dev.legacyconsole.client.ui;

import static org.junit.Assert.*;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import net.minecraft.init.*;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import org.junit.*;

public class CreativeFireworksTest {
  @BeforeClass
  public static void bootstrap() {
    Bootstrap.register();
  }

  @Test
  public void allFiveReferenceRocketsKeepColorsFlightAndShapeInOneElevenNbt() throws Exception {
    int found = 0;
    try (Reader reader =
        new InputStreamReader(
            getClass().getResourceAsStream("/assets/legacyconsole/creative_legacy4j.json"),
            StandardCharsets.UTF_8)) {
      for (java.util.Map.Entry<String, JsonElement> group :
          new JsonParser().parse(reader).getAsJsonObject().entrySet())
        for (JsonElement element : group.getValue().getAsJsonObject().getAsJsonArray("listing"))
          if (element.isJsonObject()
              && element.getAsJsonObject().get("item").getAsString().endsWith("firework_rocket")) {
            ItemStack stack = ConsoleItemNames.resolve(element);
            assertFalse(stack.isEmpty());
            assertEquals(Items.FIREWORKS, stack.getItem());
            NBTTagCompound tag = stack.getTagCompound().getCompoundTag("Fireworks");
            assertTrue(tag.getByte("Flight") >= 1 && tag.getByte("Flight") <= 3);
            NBTTagCompound explosion = tag.getTagList("Explosions", 10).getCompoundTagAt(0);
            assertEquals(1, explosion.getIntArray("Colors").length);
            assertTrue(explosion.getByte("Type") >= 0 && explosion.getByte("Type") <= 4);
            found++;
          }
    }
    assertEquals(5, found);
  }

  @Test
  public void ominousBannerIsExcludedWhileOrdinaryBannersRemain() throws Exception {
    try (Reader reader =
        new InputStreamReader(
            getClass().getResourceAsStream("/assets/legacyconsole/creative_legacy4j.json"),
            StandardCharsets.UTF_8)) {
      int removed = 0, ordinary = 0;
      for (java.util.Map.Entry<String, JsonElement> group :
          new JsonParser().parse(reader).getAsJsonObject().entrySet())
        for (JsonElement element : group.getValue().getAsJsonObject().getAsJsonArray("listing")) {
          if (element.toString().contains("block.minecraft.ominous_banner")) {
            assertTrue(ConsoleItemNames.resolve(element).isEmpty());
            removed++;
          } else if (element.isJsonPrimitive() && element.getAsString().endsWith("_banner")) {
            assertEquals(Items.BANNER, ConsoleItemNames.resolve(element).getItem());
            ordinary++;
          }
        }
      assertEquals(1, removed);
      assertEquals(16, ordinary);
    }
  }
}
