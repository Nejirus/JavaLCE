package dev.legacyconsole.client;

import static org.junit.Assert.*;

import java.lang.reflect.Field;
import net.minecraft.client.audio.*;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import org.junit.Test;

public class ConsoleMusicPauseTest {
  private static final class Manager extends SoundManager {
    boolean playing = true;
    int queries;
    int reloads;

    Manager() {
      super(null, null);
    }

    @Override
    public void reloadSoundSystem() {
      reloads++;
    }

    @Override
    public boolean isSoundPlaying(ISound sound) {
      queries++;
      return playing;
    }
  }

  private ISound sound(SoundCategory category) {
    return new PositionedSoundRecord(
        new ResourceLocation("legacyconsole:music.calm1"),
        category,
        1,
        1,
        false,
        0,
        ISound.AttenuationType.NONE,
        0,
        0,
        0);
  }

  @Test
  public void onlyTheOwnedMusicStreamStaysOutsideTheWorldPause() throws Exception {
    boolean before = ClientConfig.menuMusic;
    Field current = ConsoleAudio.class.getDeclaredField("current");
    current.setAccessible(true);
    Object previous = current.get(null);
    try {
      ClientConfig.menuMusic = true;
      ConsoleAudio audio = new ConsoleAudio();
      ISound owned = sound(SoundCategory.MUSIC);
      Field music = ConsoleAudio.class.getDeclaredField("music");
      music.setAccessible(true);
      music.set(audio, owned);
      Manager manager = new Manager();
      assertFalse(ConsoleAudio.pauseWithWorld(manager, owned));
      assertEquals(0, manager.queries);
      assertTrue(
          "An unrelated stream with the same event/category still pauses",
          ConsoleAudio.pauseWithWorld(manager, sound(SoundCategory.MUSIC)));
      assertTrue(ConsoleAudio.pauseWithWorld(manager, sound(SoundCategory.BLOCKS)));
      manager.playing = false;
      assertFalse(
          "Stopped world sounds retain the native predicate",
          ConsoleAudio.pauseWithWorld(manager, sound(SoundCategory.AMBIENT)));
      assertEquals(3, manager.queries);
    } finally {
      current.set(null, previous);
      ClientConfig.menuMusic = before;
    }
  }

  @Test
  public void disabledOrUninitializedConsoleMusicUsesTheNativePausePolicy() throws Exception {
    boolean before = ClientConfig.menuMusic;
    Field current = ConsoleAudio.class.getDeclaredField("current");
    current.setAccessible(true);
    Object previous = current.get(null);
    try {
      ClientConfig.menuMusic = true;
      current.set(null, null);
      Manager manager = new Manager();
      ISound owned = sound(SoundCategory.MUSIC);
      assertTrue(ConsoleAudio.pauseWithWorld(manager, owned));
      ConsoleAudio audio = new ConsoleAudio();
      Field music = ConsoleAudio.class.getDeclaredField("music");
      music.setAccessible(true);
      music.set(audio, owned);
      ClientConfig.menuMusic = false;
      assertTrue(ConsoleAudio.pauseWithWorld(manager, owned));
      assertEquals(2, manager.queries);
    } finally {
      current.set(null, previous);
      ClientConfig.menuMusic = before;
    }
  }

  @Test
  public void onlyStartupRefreshesWithAnOwnedQueuedStreamPreserveTheEngine() throws Exception {
    boolean before = ClientConfig.menuMusic;
    Field current = ConsoleAudio.class.getDeclaredField("current");
    current.setAccessible(true);
    Object previous = current.get(null);
    Class<?> startup = dev.legacyconsole.client.loading.ConsoleStartup.class;
    Field started = startup.getDeclaredField("started"),
        finished = startup.getDeclaredField("finished");
    started.setAccessible(true);
    finished.setAccessible(true);
    long oldStarted = started.getLong(null);
    boolean oldFinished = finished.getBoolean(null);
    try {
      started.setLong(null, 1);
      finished.setBoolean(null, false);
      ClientConfig.menuMusic = true;
      ConsoleAudio audio = new ConsoleAudio();
      ISound owned = sound(SoundCategory.MUSIC);
      Field music = ConsoleAudio.class.getDeclaredField("music");
      music.setAccessible(true);
      music.set(audio, owned);
      Manager manager = new Manager();
      Field channels = SoundManager.class.getDeclaredField("playingSounds");
      channels.setAccessible(true);
      java.util.Map<String, ISound> playing = (java.util.Map<String, ISound>) channels.get(manager);
      playing.put("queued-boot-stream", owned);
      manager.playing = false; // A stream still filling its first buffer must also survive.
      ConsoleAudio.reloadForStartup(manager);
      assertEquals(0, manager.reloads);
      finished.setBoolean(null, true);
      // Bundle migration happens after the splash is dismissed. The queued
      // stream must survive even before OpenAL reports its first buffer ready.
      ConsoleAudio.refreshBuiltinPack(() -> ConsoleAudio.reloadForStartup(manager));
      assertEquals(0, manager.reloads);
      try {
        ConsoleAudio.refreshBuiltinPack(() -> {
          ConsoleAudio.refreshBuiltinPack(() -> ConsoleAudio.reloadForStartup(manager));
          throw new IllegalStateException("Synthetic failed visual reload");
        });
        fail("Expected reload failure");
      } catch (IllegalStateException expected) {
        assertEquals("Synthetic failed visual reload", expected.getMessage());
      }
      // Exception/nesting must restore the native sound reload policy.
      ConsoleAudio.reloadForStartup(manager);
      assertEquals(1, manager.reloads);
      finished.setBoolean(null, false);
      ClientConfig.menuMusic = false;
      ConsoleAudio.refreshBuiltinPack(() -> ConsoleAudio.reloadForStartup(manager));
      assertEquals(2, manager.reloads);
      ClientConfig.menuMusic = true;
      playing.clear();
      ConsoleAudio.refreshBuiltinPack(() -> ConsoleAudio.reloadForStartup(manager));
      assertEquals(3, manager.reloads);
      current.set(null, null);
      ConsoleAudio.reloadForStartup(manager);
      assertEquals(4, manager.reloads);
    } finally {
      current.set(null, previous);
      ClientConfig.menuMusic = before;
      started.setLong(null, oldStarted);
      finished.setBoolean(null, oldFinished);
    }
  }
}
