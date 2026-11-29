package dev.legacyconsole.world;

import static org.junit.Assert.*;

import net.minecraft.nbt.*;
import org.junit.Test;

public class HostOptionsTest {
  @Test
  public void unprivilegedWorldsOnlyPermitTheReadOnlyList() {
    for (int id = -1; id <= 201; id++)
      assertEquals(id == -1, HostOptions.mayRequest(false, true, true, true, id));
  }

  @Test
  public void clientsCannotPromoteThemselvesOrModifyOtherPlayers() {
    for (int id = 0; id <= 201; id++)
      if (id != 200 && id != 201) assertFalse(HostOptions.mayRequest(true, false, false, true, id));
    assertFalse(HostOptions.mayRequest(true, false, true, true, 105));
  }

  @Test
  public void grantsOnlyAllowTheirSpecificSelfActions() {
    for (int id = 100; id <= 112; id++) {
      assertEquals(
          id == 107 || id == 108 || id == 109, HostOptions.mayRequest(true, false, true, true, id));
      assertFalse(HostOptions.mayRequest(true, false, true, false, id));
    }
    assertTrue(HostOptions.mayRequest(true, false, false, true, 200));
    assertTrue(HostOptions.mayRequest(true, false, false, true, 201));
  }

  @Test
  public void moderatorsCanRequestTheNativeOptionsButNotUnknownActions() {
    for (int id = 0; id <= 18; id++)
      assertTrue(HostOptions.mayRequest(true, true, false, false, id));
    for (int id = 100; id <= 112; id++)
      assertTrue(HostOptions.mayRequest(true, true, false, false, id));
    assertFalse(HostOptions.mayRequest(true, true, true, true, 999));
  }

  @Test
  public void playerPermissionsTntAndRespawnSurviveSerialization() {
    NBTTagCompound saved = new NBTTagCompound(),
        players = new NBTTagCompound(),
        flags = new NBTTagCompound();
    flags.setBoolean("build", false);
    flags.setBoolean("allowFly", true);
    players.setTag("test", flags);
    saved.setTag("Players", players);
    saved.setBoolean("TNTExplodes", false);
    saved.setBoolean("ImmediateRespawn", true);
    HostOptions first = new HostOptions();
    first.readFromNBT(saved);
    HostOptions loaded = new HostOptions();
    loaded.readFromNBT(first.writeToNBT(new NBTTagCompound()));
    NBTTagCompound out = loaded.writeToNBT(new NBTTagCompound());
    assertFalse(out.getBoolean("TNTExplodes"));
    assertTrue(out.getBoolean("ImmediateRespawn"));
    assertEquals(players, out.getCompoundTag("Players"));
  }
}
