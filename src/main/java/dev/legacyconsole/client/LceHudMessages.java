package dev.legacyconsole.client;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;

/** Routes the daytime bed warning to chat, as in the 1.17.1 port. */
public final class LceHudMessages {
  private static final byte ACTION_BAR = 2;
  private static final String VANILLA_DAYTIME_BED = "tile.bed.noSleep";

  private LceHudMessages() {}

  static boolean isDaytimeBedNotice(byte messageType, ITextComponent message) {
    return messageType == ACTION_BAR
        && message instanceof TextComponentTranslation
        && VANILLA_DAYTIME_BED.equals(((TextComponentTranslation) message).getKey());
  }

  static ITextComponent daytimeBedMessage() {
    return new TextComponentTranslation("legacyconsole.bed.no_sleep");
  }
}
