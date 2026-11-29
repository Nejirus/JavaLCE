package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.ClientConfig;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.potion.PotionEffect;

/** 1.17.1's original PS4 HUD effect tiles; inventory bars retain the same shared media. */
public final class Ps4Effects {
  private Ps4Effects() {}

  public static void hud(int width, int height) {
    Minecraft mc = Minecraft.getMinecraft();
    if (!ClientConfig.consoleHud
        || mc.player == null
        || mc.currentScreen != null
        || mc.gameSettings.hideGUI) return;
    List<PotionEffect> effects = new ArrayList<>();
    for (PotionEffect e : mc.player.getActivePotionEffects())
      if (e.getPotion().shouldRenderHUD(e)) effects.add(e);
    effects.sort(Comparator.comparingInt(PotionEffect::getDuration).reversed());
    float scale = Math.min(width / 1920f, height / 1080f) * Ps4UiScale.factor(ClientConfig.hudSize),
        edgeX = width * .05f,
        edgeY = height * .05f;
    int good = 0, bad = 0;
    for (PotionEffect e : effects) {
      boolean beneficial = e.getPotion().isBeneficial();
      int col = beneficial ? good++ : bad++;
      float x = width - edgeX - (col + 1) * 70 * scale, y = edgeY + (beneficial ? 0 : 70 * scale);
      Ps4UiArt art = new Ps4UiArt(x, y, scale);
      art.panel("FJ_PointerTextPanel", 0, 0, 70f / 36, 70f / 36);
      String symbol =
          Ps4Information.DATA.effect_icons.get(Integer.toString(Ps4InventoryEffects.nativeId(e)));
      float alpha = Ps4InformationLayout.effectAlpha(e.getDuration());
      if (symbol != null) {
        Ps4UiArt.Sprite sprite = Ps4UiArt.DATA.sprites.get(symbol);
        ConsoleTheme.regionSprite(
            "ps4/workstations/" + sprite.texture,
            x + 6 * scale,
            y + 6 * scale,
            sprite.size[0] * 3 * scale,
            sprite.size[1] * 3 * scale,
            0,
            0,
            1,
            1,
            alpha);
      } else {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 6 * scale, y + 6 * scale, 0);
        GlStateManager.scale(3 * scale, 3 * scale, 1);
        e.getPotion().renderHUDEffect(0, 0, e, mc, alpha);
        GlStateManager.popMatrix();
      }
    }
    GlStateManager.color(1, 1, 1, 1);
  }
}
