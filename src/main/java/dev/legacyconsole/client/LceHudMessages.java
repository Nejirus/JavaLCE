package dev.legacyconsole.client;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;

/** Routes failed sleep messages to chat, as in the 1.17.1 port. */
public final class LceHudMessages {
  private static final byte ACTION_BAR = 2;

  private LceHudMessages() {}

  static ITextComponent bedNoticeInChat(byte messageType, ITextComponent message) {
    if (messageType != ACTION_BAR || !(message instanceof TextComponentTranslation)) return null;
    String key = ((TextComponentTranslation) message).getKey();
    switch (key) {
      case "tile.bed.noSleep":
        return new TextComponentTranslation("legacyconsole.bed.no_sleep");
      case "tile.bed.notSafe":
        return message;
      default:
        return null;
    }
  }
}
