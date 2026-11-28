package dev.legacyconsole.client.ui;

import java.util.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;

/** IUIScene_TradingMenu::GetItemDescription uses native hover-text details without a cursor. */
final class TradeDescription {
  private TradeDescription() {}

  static List<String> details(ItemStack item, EntityPlayer player) {
    List<String> lines = new ArrayList<>();
    List<String> tooltip = item.getTooltip(player, false);
    for (int i = 1; i < tooltip.size(); i++) {
      String line = TextFormatting.getTextWithoutFormattingCodes(tooltip.get(i));
      if (line != null && !line.trim().isEmpty()) lines.add(line);
    }
    return lines;
  }
}
