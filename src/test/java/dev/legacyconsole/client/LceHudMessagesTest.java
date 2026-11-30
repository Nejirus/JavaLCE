package dev.legacyconsole.client;

import static org.junit.Assert.*;

import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import org.junit.Test;

public class LceHudMessagesTest {
  @Test
  public void movesTheNativeDaytimeBedActionBarToChat() {
    TextComponentTranslation warning = new TextComponentTranslation("tile.bed.noSleep");
    assertTrue(LceHudMessages.isDaytimeBedNotice((byte) 2, warning));
    assertFalse(LceHudMessages.isDaytimeBedNotice((byte) 0, warning));
    assertFalse(LceHudMessages.isDaytimeBedNotice((byte) 1, warning));
  }

  @Test
  public void ignoresOtherActionBarsAndMessagesContainingTheBedText() {
    assertFalse(LceHudMessages.isDaytimeBedNotice(
        (byte) 2, new TextComponentTranslation("tile.bed.notSafe")));
    assertFalse(LceHudMessages.isDaytimeBedNotice(
        (byte) 2, new TextComponentTranslation("record.nowPlaying", "Cat")));
    assertFalse(LceHudMessages.isDaytimeBedNotice(
        (byte) 2, new TextComponentString("tile.bed.noSleep")));
    assertFalse(LceHudMessages.isDaytimeBedNotice(
        (byte) 2, new TextComponentTranslation(
            "chat.type.text", "Steve", new TextComponentTranslation("tile.bed.noSleep"))));
  }
}
