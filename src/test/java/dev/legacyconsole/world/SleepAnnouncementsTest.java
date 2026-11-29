package dev.legacyconsole.world;

import static org.junit.Assert.*;

import java.util.*;
import org.junit.Test;

/** The 1.17.1 announcement rules and original message strings, on Java 8 collections. */
public class SleepAnnouncementsTest {
  private final UUID first = new UUID(0, 1), second = new UUID(0, 2);

  private static Set<UUID> ids(UUID... values) {
    return new HashSet<>(Arrays.asList(values));
  }

  @Test
  public void onlyNewSleepersAnnounceWhileOthersAreAwake() {
    assertEquals(ids(first), LceSleepAnnouncements.newSleepers(ids(), ids(first), 2));
    assertEquals(ids(), LceSleepAnnouncements.newSleepers(ids(first), ids(first), 2));
    assertEquals(ids(second), LceSleepAnnouncements.newSleepers(ids(first), ids(first, second), 3));
  }

  @Test
  public void allAsleepAndWakeChangesDoNotCreateCounterOrSkippingAnnouncements() {
    assertTrue(LceSleepAnnouncements.newSleepers(ids(first), ids(first, second), 2).isEmpty());
    assertTrue(LceSleepAnnouncements.newSleepers(ids(first), ids(), 2).isEmpty());
  }

  @Test
  public void sourceMessagesDistinguishTheSleeperAndOtherRecipients() {
    assertEquals(
        "You are sleeping in a bed. To skip to dawn, all players need to sleep in beds at the same time.",
        LceSleepAnnouncements.message(true, "Alex"));
    assertEquals(
        "Alex is sleeping in a bed. To skip to dawn, all players need to sleep in beds at the same time.",
        LceSleepAnnouncements.message(false, "Alex"));
  }

  @Test
  public void wakeThenSleepCanAnnounceAgainWithoutModifyingInputSets() {
    Set<UUID> now = ids(first), before = ids();
    assertEquals(ids(first), LceSleepAnnouncements.newSleepers(before, now, 2));
    assertTrue(before.isEmpty());
    assertEquals(ids(first), now);
    assertTrue(LceSleepAnnouncements.newSleepers(null, ids(first), 1).isEmpty());
  }
}
