package dev.legacyconsole.client.ui;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;

final class Ps4DescriptionPopup {
  static void draw(int width, int height, ItemStack item) {
    Minecraft mc = Minecraft.getMinecraft();
    List<String> lines =
        Ps4DescriptionText.wrap(item.getDisplayName() + "\n\n" + Ps4Descriptions.get(item), 224);
    float h = Math.max(315, 60 + lines.size() * 30 + 60);
    Ps4UiArt art = new Ps4UiArt("TutorialPopup", width, height, h);
    GlStateManager.pushMatrix();
    GlStateManager.translate(0, 0, 600);
    GlStateManager.disableDepth();
    art.panel("FJ_PointerTextPanel", 1080, 75, 20.834045f, h / 36);
    for (int i = 0; i < lines.size(); i++) {
      GlStateManager.pushMatrix();
      GlStateManager.translate(art.x + 1118 * art.scale, art.y + (105 + i * 30) * art.scale, 0);
      GlStateManager.scale(art.scale * 3, art.scale * 3, 1);
      Ps4DescriptionText.draw(lines.get(i), 0, 0, 0xffffffff);
      GlStateManager.popMatrix();
    }
    art.item(item, art.rect(1407, 264 + h - 315, 50, 50));
    GlStateManager.popMatrix();
  }
}
