package dev.legacyconsole.client;

import static org.junit.Assert.*;

import dev.legacyconsole.world.Ps4PlayerColors;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.world.storage.MapDecoration;
import org.junit.Test;

public class PlayerColorsTest {
  @Test
  public void slotsStayStableAndLeavingReleasesOnlyThatPlayersSlot() {
    Ps4PlayerColors.Slots slots = new Ps4PlayerColors.Slots();
    UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
    assertEquals(0, slots.join(a));
    assertEquals(1, slots.join(b));
    assertEquals(0, slots.join(a));
    Map<UUID, Integer> snapshot = slots.snapshot();
    slots.leave(a);
    assertEquals(0, slots.join(c));
    assertEquals(1, slots.index(b));
    assertTrue(snapshot.containsKey(a));
  }

  @Test
  public void offMapAndOffLimitsArrowsKeepEveryNativePlayerColor() {
    for (int i = 0; i < 8; i++) {
      int image = Ps4MapMarkers.image(i);
      assertTrue(image >= 0);
      assertEquals(image, Ps4MapMarkers.image(i, MapDecoration.Type.PLAYER));
      assertEquals(16 + image, Ps4MapMarkers.image(i, MapDecoration.Type.PLAYER_OFF_MAP));
      assertEquals(image, Ps4MapMarkers.image(i, MapDecoration.Type.PLAYER_OFF_LIMITS));
    }
    assertEquals(-1, Ps4MapMarkers.image(1, MapDecoration.Type.FRAME));
  }

  @Test
  public void markerSnapshotsDoNotAliasIncomingPacketsAndAreCleared() {
    byte[] slots = {0, 1, -1, 2};
    ClientMapPlayers.receive(4, slots);
    slots[1] = 7;
    assertEquals(1, ClientMapPlayers.slot(4, 1));
    assertEquals(-1, ClientMapPlayers.slot(4, 4));
    ClientMapPlayers.clear();
    assertEquals(-1, ClientMapPlayers.slot(4, 0));
  }

  @Test
  public void clientNameTagColorsIgnoreInvalidSlotsAndClearAtDisconnect() {
    UUID id = UUID.randomUUID();
    NBTTagCompound state = new NBTTagCompound(), p = new NBTTagCompound();
    NBTTagList list = new NBTTagList();
    p.setUniqueId("uuid", id);
    p.setInteger("index", 2);
    list.appendTag(p);
    state.setTag("players", list);
    ClientPlayerColors.receive(state);
    assertEquals(2, ClientPlayerColors.index(id));
    p.setInteger("index", -1);
    ClientPlayerColors.receive(state);
    assertEquals(-1, ClientPlayerColors.index(id));
    ClientPlayerColors.clear();
    assertEquals(-1, ClientPlayerColors.index(id));
    assertEquals(0xffcc3333, Ps4PlayerColors.nameTagColor(2));
  }

  @Test
  public void oddAndEvenNameWidthsKeepTheBackgroundInsideTheBorder() {
    for (int width = 1; width < 150; width++) {
      int[] b = Ps4NameTagBorder.bounds(width, 0);
      assertEquals(-width / 2 - 1, b[0]);
      assertEquals(width / 2 + 1, b[2]);
      assertEquals(-1, b[1]);
      assertEquals(9, b[3]);
    }
  }

  @Test
  public void markerDepthUsesTheSameFloatAdditionAtEachLayer() {
    float depth = -.04f;
    for (int i = 0; i < 64; i++) {
      float next = Ps4MapDraw.nextLayer(depth);
      assertTrue(next < depth);
      assertEquals(Float.floatToIntBits(depth - .01f), Float.floatToIntBits(next));
      depth = next;
    }
  }
}
