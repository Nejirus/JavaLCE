package dev.legacyconsole.world;

import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.file.*;
import org.junit.*;
import org.junit.rules.TemporaryFolder;

public class WorldOnlineGameTest {
  @Rule public TemporaryFolder files = new TemporaryFolder();

  @Test
  public void launchPreferencesAreIndependentPerWorldAndSurviveReload() throws Exception {
    Path a = files.newFolder().toPath(), b = files.newFolder().toPath();
    assertFalse(WorldOnlineGame.read(a));
    WorldOnlineGame.write(a, true);
    assertTrue(WorldOnlineGame.read(a));
    assertFalse(WorldOnlineGame.read(b));
    WorldOnlineGame.write(b, true);
    WorldOnlineGame.write(a, false);
    assertFalse(WorldOnlineGame.read(a));
    assertTrue(WorldOnlineGame.read(b));
    assertEquals(1, Files.list(a.resolve("data")).count());
  }

  @Test
  public void corruptPreferencesAreNotSilentlyReset() throws Exception {
    Path world = files.newFolder().toPath();
    Files.createDirectories(world.resolve("data"));
    Files.write(world.resolve("data/legacyconsole_online.dat"), new byte[] {1, 2, 3});
    try {
      WorldOnlineGame.read(world);
      fail();
    } catch (IllegalStateException expected) {
      assertTrue(expected.getCause() instanceof IOException);
    }
  }
}
