package dev.legacyconsole.client.ui;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.*;

/** 0xa65460/0x81dfa0: original inventory effect widgets and seven-bar compression. */
final class Ps4InventoryEffects {
  private static final int[] JAVA_IDS = {
    0, 15, 12, 3, 17, 14, 8, 4, 9, 16, 19, 10, 11, 2, 1, 5, 13, 18, 20, 22, 21, 24, 25, 26, 27
  };

  static String potency(int amplifier) {
    int level = amplifier + 1;
    String[] roman = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    return level >= 1 && level <= roman.length ? roman[level - 1] : Integer.toString(level);
  }

  static int nativeId(PotionEffect e) {
    int id = Potion.getIdFromPotion(e.getPotion());
    for (int i = 1; i < JAVA_IDS.length; i++) if (JAVA_IDS[i] == id) return i;
    return 30 + id;
  }

  static void draw(Ps4UiArt menu, int width) {
    Minecraft mc = Minecraft.getMinecraft();
    List<PotionEffect> effects = new ArrayList<>(mc.player.getActivePotionEffects());
    if (effects.isEmpty()) return;
    Ps4Information data = Ps4Information.DATA;
    effects.sort(
        Comparator.comparingInt(
            e -> data.effect_order.getOrDefault(Integer.toString(nativeId(e)), nativeId(e))));
    float dx = data.inventory_offset[0],
        dy = data.inventory_offset[1],
        available = (width - menu.x) / menu.scale - dx;
    boolean small = available < 390;
    float scale = menu.scale * Math.min(1, available / (390 * (small ? 2f / 3 : 1)));
    if (scale <= 0) return;
    Ps4UiArt art = new Ps4UiArt(menu.x + dx * menu.scale, menu.y + dy * menu.scale, scale);
    float first = (int) data.inventory_anchors.get("Effect1")[5],
        second = (int) data.inventory_anchors.get("Effect2")[5],
        seventh = (int) data.inventory_anchors.get("Effect7")[5];
    for (int i = 0; i < effects.size(); i++) {
      PotionEffect effect = effects.get(i);
      float
          step =
              effects.size() > 7
                  ? Math.round((first - seventh) / (effects.size() - 1))
                  : first - second,
          y = first - i * step;
      Map<String, float[]> widget = small ? data.small : data.normal;
      float[] panel = widget.get("PointerTextPanel");
      art.panel("FJ_PointerTextPanel", 0, y, 16.583419799804688f * panel[0], 2.625f * panel[3]);
      String symbol = data.effect_icons.get(Integer.toString(nativeId(effect)));
      float[] icon = widget.get("Icon");
      if (symbol != null) {
        Ps4UiArt.Sprite sprite = Ps4UiArt.DATA.sprites.get(symbol);
        art.image(
            symbol,
            art.rect(icon[4], y + icon[5], sprite.size[0] * icon[0], sprite.size[1] * icon[3]));
      }
      String name = I18n.format(effect.getPotion().getName());
      if (effect.getAmplifier() > 0) name += " " + potency(effect.getAmplifier());
      float[] n = widget.get("EffectName"), t = widget.get("EffectDuration");
      Ps4UiArt.Label
          ns =
              data.effect_labels.get(
                  small ? "FJ_Label_MobEffectNameSmall" : "FJ_Label_MobEffectName"),
          ts =
              data.effect_labels.get(
                  small ? "FJ_Label_MobEffectTimeSmall" : "FJ_Label_MobEffectTime");
      art.text(
          name,
          art.rect(n[4], y + n[5], small ? 260 : 315, 24),
          ConsolePackPalette.color(
              small ? "FJ_Label_MobEffectNameSmall" : "FJ_Label_MobEffectName",
              Integer.rotateRight((int) ns.color, 8)),
          false,
          ns.font_size / 10);
      int seconds = Math.max(0, effect.getDuration() / 20);
      String time =
          Math.min(99, seconds / 60) + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
      art.text(
          effect.getIsPotionDurationMax() ? "**:**" : time,
          art.rect(t[4], y + t[5], 300, 24),
          ConsolePackPalette.color(
              small ? "FJ_Label_MobEffectTimeSmall" : "FJ_Label_MobEffectTime",
              Integer.rotateRight((int) ts.color, 8)),
          false,
          ts.font_size / 10);
    }
  }

  private Ps4InventoryEffects() {}
}
