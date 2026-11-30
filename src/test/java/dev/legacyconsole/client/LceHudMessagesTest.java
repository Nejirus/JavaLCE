package dev.legacyconsole.client;

import static org.junit.Assert.*;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import org.junit.Test;

public class LceHudMessagesTest {
  @Test
  public void movesTheNativeDaytimeBedActionBarToChat() {
    TextComponentTranslation warning = new TextComponentTranslation("tile.bed.noSleep");
    ITextComponent notice = LceHudMessages.bedNoticeInChat((byte) 2, warning);
    assertTrue(notice instanceof TextComponentTranslation);
    assertEquals("legacyconsole.bed.no_sleep", ((TextComponentTranslation) notice).getKey());
    assertNull(LceHudMessages.bedNoticeInChat((byte) 0, warning));
    assertNull(LceHudMessages.bedNoticeInChat((byte) 1, warning));
  }

  @Test
  public void movesTheNearbyMonsterWarningWithoutReplacingItsTranslation() {
    TextComponentTranslation warning = new TextComponentTranslation("tile.bed.notSafe");
    assertSame(warning, LceHudMessages.bedNoticeInChat((byte) 2, warning));
    assertNull(LceHudMessages.bedNoticeInChat((byte) 0, warning));
    assertNull(LceHudMessages.bedNoticeInChat((byte) 1, warning));
  }

  @Test
  public void ignoresOtherActionBarsAndMessagesContainingTheBedText() {
    assertNull(LceHudMessages.bedNoticeInChat(
        (byte) 2, new TextComponentTranslation("tile.bed.occupied")));
    assertNull(LceHudMessages.bedNoticeInChat(
        (byte) 2, new TextComponentTranslation("record.nowPlaying", "Cat")));
    assertNull(LceHudMessages.bedNoticeInChat(
        (byte) 2, new TextComponentString("tile.bed.notSafe")));
    assertNull(LceHudMessages.bedNoticeInChat(
        (byte) 2, new TextComponentTranslation(
            "chat.type.text", "Steve", new TextComponentTranslation("tile.bed.notSafe"))));
  }
}
