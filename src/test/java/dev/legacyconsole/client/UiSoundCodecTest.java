package dev.legacyconsole.client;

import static org.junit.Assert.*;

import java.io.*;
import java.net.*;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import org.junit.Test;
import paulscode.sound.SoundBuffer;
import paulscode.sound.codecs.CodecJOrbis;

public class UiSoundCodecTest {
  @Test public void packScrollIsThePs4155RecordingAndPlaysCentered() throws Exception {
    URL url=sound("legacyconsole:sounds/ui/pack_scroll.ogg","ui/pack_scroll");
    try(AudioInputStream source=AudioSystem.getAudioInputStream(url)) {
      byte[] bytes=com.google.common.io.ByteStreams.toByteArray(source);
      StringBuilder hash=new StringBuilder();
      for(byte value:java.security.MessageDigest.getInstance("SHA-256").digest(bytes))
        hash.append(String.format("%02x",value&255));
      assertEquals("e5d2d89197312f1c47da643edcf26d20f66355d9aa1d75abd332b3ec4062686c",hash.toString());
      assertEquals(1457,source.getFrameLength());
      UiSoundCodec codec=new UiSoundCodec();assertTrue(codec.initialize(url));
      try {
        SoundBuffer decoded=codec.readAll();assertEquals(44100,decoded.audioFormat.getSampleRate(),0);
        assertEquals(1457*4,decoded.audioData.length);
        for(int i=0;i<decoded.audioData.length;i+=4) {
          assertEquals(decoded.audioData[i],decoded.audioData[i+2]);
          assertEquals(decoded.audioData[i+1],decoded.audioData[i+3]);
        }
      } finally {codec.cleanup();}
    }
  }
  @Test
  public void focusPcmMatchesTheNamedActivePs4BankRecording() throws Exception {
    try (AudioInputStream source =
        AudioSystem.getAudioInputStream(
            getClass().getResource("/assets/legacyconsole/sounds/ui/focus.ogg"))) {
      java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
      byte[] bytes = new byte[4096];
      int count;
      while ((count = source.read(bytes)) != -1) digest.update(bytes, 0, count);
      StringBuilder hex = new StringBuilder();
      for (byte value : digest.digest()) hex.append(String.format("%02x", value & 255));
      assertEquals(
          "3066ba57c78767039233d8e92b42856b58ec9519092319c8767b1d4462acb5a7", hex.toString());
    }
  }

  @org.junit.BeforeClass
  public static void audioLogger() {
    if (paulscode.sound.SoundSystemConfig.getLogger() == null)
      paulscode.sound.SoundSystemConfig.setLogger(new paulscode.sound.SoundSystemLogger());
  }

  @Test(timeout = 2000)
  public void failedResourceInitializationDoesNotEnterTheNativeReadLoop() throws Exception {
    UiSoundCodec codec = new UiSoundCodec();
    URL missing =
        new URL(
            null,
            "mcsounddomain:legacyconsole:sounds/ui/missing.ogg",
            new URLStreamHandler() {
              @Override
              protected URLConnection openConnection(URL url) throws IOException {
                throw new IOException("Deliberately unavailable test resource");
              }
            });
    assertFalse(codec.initialize(missing));
    assertNull(codec.read());
    assertNull(codec.readAll());
    codec.cleanup();
  }

  private URL sound(String namespacePath, String sample) throws Exception {
    URL resource = getClass().getResource("/assets/legacyconsole/sounds/" + sample + ".ogg");
    assertNotNull(resource);
    return new URL(
        null,
        "mcsounddomain:" + namespacePath,
        new URLStreamHandler() {
          @Override
          protected URLConnection openConnection(URL url) {
            return new URLConnection(url) {
              @Override
              public void connect() {}

              @Override
              public InputStream getInputStream() throws IOException {
                return resource.openStream();
              }
            };
          }
        });
  }

  @Test public void worldRecordingsKeepTheirOriginalPcmAndChannelLayout() throws Exception {
    for(String name:new String[]{"eyeplace1","eyeplace2","eyeplace3","endportal"}) {
      URL url=sound("legacyconsole:sounds/world/"+name+".ogg","world/"+name);
      UiSoundCodec codec=new UiSoundCodec();assertTrue(codec.initialize(url));
      try(AudioInputStream original=AudioSystem.getAudioInputStream(url)) {
        byte[] expected=com.google.common.io.ByteStreams.toByteArray(original);SoundBuffer decoded=codec.readAll();
        assertArrayEquals(name,expected,decoded.audioData);assertEquals(name.equals("endportal")?2:1,decoded.audioFormat.getChannels());assertEquals(decoded.audioFormat.getChannels(),codec.getAudioFormat().getChannels());
      } finally {codec.cleanup();}
    }
  }

  @Test
  public void signedMonoSamplesReachBothSpeakersWithoutGainOrClipping() {
    byte[] original = {0, 0, -1, -1, -1, 127, 0, -128, 0x34, 0x12};
    AudioFormat format = new AudioFormat(22050, 16, 1, true, false);
    SoundBuffer result = UiSoundCodec.centered(new SoundBuffer(original, format));
    assertEquals(2, result.audioFormat.getChannels());
    assertEquals(4, result.audioFormat.getFrameSize());
    assertEquals(22050, result.audioFormat.getSampleRate(), 0);
    assertFalse(result.audioFormat.isBigEndian());
    for (int i = 0; i < original.length / 2; i++)
      for (int channel = 0; channel < 2; channel++)
        for (int b = 0; b < 2; b++)
          assertEquals(original[i * 2 + b], result.audioData[i * 4 + channel * 2 + b]);
    assertArrayEquals(new byte[] {0, 0, -1, -1, -1, 127, 0, -128, 0x34, 0x12}, original);
  }

  @Test
  public void originalUiRecordingsStayBalancedWithOnlyTheFocusStopRamp() throws Exception {
    for (String sample : new String[] {"focus", "press", "back", "scroll", "craft", "fail"}) {
      URL url = sound("legacyconsole:sounds/ui/" + sample + ".ogg", "ui/" + sample);
      UiSoundCodec codec = new UiSoundCodec();
      try (AudioInputStream original = AudioSystem.getAudioInputStream(url)) {
        assertTrue(codec.initialize(url));
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int count;
        while ((count = original.read(chunk)) != -1) bytes.write(chunk, 0, count);
        SoundBuffer mono = new SoundBuffer(bytes.toByteArray(), original.getFormat());
        SoundBuffer centered = codec.readAll();
        assertNotNull(mono);
        assertNotNull(centered);
        assertEquals(2, centered.audioFormat.getChannels());
        assertEquals(2, codec.getAudioFormat().getChannels());
        int channels = mono.audioFormat.getChannels();
        assertEquals(mono.audioData.length * 2 / channels, centered.audioData.length);
        for (int frame = 0; frame < mono.audioData.length / (channels * 2); frame++) {
          int p = frame * channels * 2;
          int expected = (short) ((mono.audioData[p] & 255) | mono.audioData[p + 1] << 8);
          if (channels == 2)
            expected =
                (expected + (short) ((mono.audioData[p + 2] & 255) | mono.audioData[p + 3] << 8))
                    / 2;
          int remaining = mono.audioData.length / (channels * 2) - 1 - frame;
          if (sample.equals("focus") && remaining < 32) expected = expected * remaining / 31;
          int q = frame * 4;
          int left = (short) ((centered.audioData[q] & 255) | centered.audioData[q + 1] << 8);
          int right = (short) ((centered.audioData[q + 2] & 255) | centered.audioData[q + 3] << 8);
          assertEquals(sample, expected, left);
          assertEquals(sample, expected, right);
        }
      } finally {
        codec.cleanup();
      }
    }
  }

  @Test
  public void focusEndsAtSilenceWithoutChangingItsAttackBodyOrLength() throws Exception {
    URL url = sound("legacyconsole:sounds/ui/focus.ogg", "ui/focus");
    UiSoundCodec codec = new UiSoundCodec();
    try (AudioInputStream original = AudioSystem.getAudioInputStream(url)) {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      byte[] chunk = new byte[4096];
      int count;
      while ((count = original.read(chunk)) != -1) bytes.write(chunk, 0, count);
      SoundBuffer source =
          UiSoundCodec.centered(new SoundBuffer(bytes.toByteArray(), original.getFormat()));
      assertTrue(codec.initialize(url));
      SoundBuffer result = codec.readAll();
      assertEquals(source.audioData.length, result.audioData.length);
      int tail = result.audioData.length - 32 * 4;
      assertArrayEquals(
          java.util.Arrays.copyOf(source.audioData, tail),
          java.util.Arrays.copyOf(result.audioData, tail));
      for (int i = result.audioData.length - 4; i < result.audioData.length; i++)
        assertEquals(0, result.audioData[i]);
      int oldStep =
          Math.abs(
              (short)
                  ((source.audioData[source.audioData.length - 4] & 255)
                      | source.audioData[source.audioData.length - 3] << 8));
      int maxStep = 0, previous = 0;
      for (int i = result.audioData.length - 4; i >= tail; i -= 4) {
        int level = (short) ((result.audioData[i] & 255) | result.audioData[i + 1] << 8);
        maxStep = Math.max(maxStep, Math.abs(level - previous));
        previous = level;
      }
      assertEquals(112, oldStep); // The un-ramped source jumped directly from -112 to zero.
      assertTrue("The ending must be smooth, not just cut off earlier", maxStep <= 6);
    } finally {
      codec.cleanup();
    }
  }

  @Test
  public void streamingAndMixedReadsApplyTheStopRampOnlyAtTheRealEnd() throws Exception {
    URL url = sound("legacyconsole:sounds/ui/focus.ogg", "ui/focus");
    UiSoundCodec whole = new UiSoundCodec();
    assertTrue(whole.initialize(url));
    byte[] expected = whole.readAll().audioData;
    whole.cleanup();
    for (boolean finishWithReadAll : new boolean[] {false, true}) {
      UiSoundCodec codec = new UiSoundCodec();
      try {
        assertTrue(codec.initialize(url));
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        result.write(codec.read().audioData);
        SoundBuffer next;
        while ((next = finishWithReadAll ? codec.readAll() : codec.read()) != null)
          result.write(next.audioData);
        assertArrayEquals(expected, result.toByteArray());
        assertTrue(codec.endOfStream());
      } finally {
        codec.cleanup();
      }
    }
  }

  @Test
  public void stereoDownmixUsesTheChannelAverageWithoutOverflowInEitherByteOrder() {
    for (boolean big : new boolean[] {false, true}) {
      byte[] data =
          big
              ? new byte[] {127, -1, 127, -1, -128, 0, -128, 0, 127, -1, -128, 0}
              : new byte[] {-1, 127, -1, 127, 0, -128, 0, -128, -1, 127, 0, -128};
      SoundBuffer result =
          UiSoundCodec.centered(new SoundBuffer(data, new AudioFormat(44100, 16, 2, true, big)));
      int lo = big ? 1 : 0, hi = 1 - lo;
      for (int i = 0; i < 3; i++) {
        int expected = new int[] {32767, -32768, 0}[i];
        for (int channel = 0; channel < 2; channel++) {
          int p = i * 4 + channel * 2;
          assertEquals(
              expected, (short) ((result.audioData[p + lo] & 255) | result.audioData[p + hi] << 8));
        }
      }
    }
  }

  @Test
  public void musicAndOtherNamespacesKeepTheirOriginalMonoFormatAndSamples() throws Exception {
    for (String path :
        new String[] {
          "minecraft:sounds/random/click.ogg",
          "legacyconsole:sounds/music/test.ogg",
          "othermod:sounds/ui/confirm.ogg"
        }) {
      URL url = sound(path, "music/quiet_horizon");
      CodecJOrbis original = new CodecJOrbis();
      UiSoundCodec codec = new UiSoundCodec();
      try {
        assertTrue(original.initialize(url));
        assertTrue(codec.initialize(url));
        assertArrayEquals(original.readAll().audioData, codec.readAll().audioData);
        assertEquals(original.getAudioFormat().getChannels(), codec.getAudioFormat().getChannels());
      } finally {
        original.cleanup();
        codec.cleanup();
      }
    }
  }

  @Test
  public void streamingUiReadsHaveTheSameCenteredFormat() throws Exception {
    UiSoundCodec codec = new UiSoundCodec();
    try {
      assertTrue(codec.initialize(sound("legacyconsole:sounds/ui/press.ogg", "ui/press")));
      SoundBuffer chunk = codec.read();
      assertNotNull(chunk);
      assertEquals(2, chunk.audioFormat.getChannels());
      for (int i = 0; i < chunk.audioData.length; i += 4) {
        assertEquals(chunk.audioData[i], chunk.audioData[i + 2]);
        assertEquals(chunk.audioData[i + 1], chunk.audioData[i + 3]);
      }
    } finally {
      codec.cleanup();
    }
  }

  @Test
  public void sourceWavsHaveTheirOriginalRatesAndFrameCountsWithoutVorbisReencoding()
      throws Exception {
    String[] waves = {"press", "focus", "craft", "fail", "back", "scroll"};
    int[] frames = {6934, 11822, 7670, 11842, 10818, 1457};
    for (int i = 0; i < waves.length; i++) {
      UiSoundCodec codec = new UiSoundCodec();
      try {
        assertTrue(
            codec.initialize(
                sound("legacyconsole:sounds/ui/" + waves[i] + ".ogg", "ui/" + waves[i])));
        assertEquals(i == 3 ? 48000 : 44100, codec.getAudioFormat().getSampleRate(), 0);
        assertEquals(frames[i] * 4, codec.readAll().audioData.length);
        assertTrue(codec.endOfStream());
        assertNull(codec.readAll());
      } finally {
        codec.cleanup();
      }
    }
  }
}
