package dev.legacyconsole.client;

import java.io.*;
import java.net.URL;
import javax.sound.sampled.*;
import paulscode.sound.*;
import paulscode.sound.codecs.CodecJOrbis;

/** Preserve the mono UI samples while bypassing OpenAL's positional-mono panning. */
public final class UiSoundCodec implements ICodec {
  // Orbis/Miles/include/mss.h: DEFAULT_DLRS and SAMPLE.fade_to_stop.
  private static final int STOP_RAMP_SAMPLES = 32;
  private static Class<? extends ICodec> decoder = CodecJOrbis.class;
  private final ICodec delegate;
  private boolean ui, ready;
  private AudioInputStream pcm;
  private boolean pcmEnded;
  private boolean focus;
  private long pcmFramePosition;

  public UiSoundCodec() {
    try {
      delegate = decoder.newInstance();
    } catch (ReflectiveOperationException error) {
      throw new IllegalStateException("Cannot create the game's OGG decoder", error);
    }
  }

  public static synchronized void install() throws SoundSystemException {
    ICodec current = SoundSystemConfig.getCodec("legacyconsole.ogg");
    if (current instanceof UiSoundCodec) return;
    if (current != null) decoder = current.getClass().asSubclass(ICodec.class);
    SoundSystemConfig.setCodec("ogg", UiSoundCodec.class);
  }

  @Override
  public boolean initialize(URL url) {
    ui = url != null && url.toString().startsWith("mcsounddomain:legacyconsole:sounds/ui/");
    focus = ui && url.toString().equals("mcsounddomain:legacyconsole:sounds/ui/focus.ogg");
    pcmFramePosition = 0;
    if (url != null && url.toString().startsWith("mcsounddomain:legacyconsole:sounds/")) {
      // Minecraft appends .ogg to sound resources. The LCE samples retain their
      // original PCM WAV bytes; detect the container rather than re-encode them.
      try (BufferedInputStream input = new BufferedInputStream(url.openStream())) {
        input.mark(12);
        byte[] header = new byte[4];
        int count = input.read(header);
        input.reset();
        if (count == 4
            && header[0] == 'R'
            && header[1] == 'I'
            && header[2] == 'F'
            && header[3] == 'F') {
          byte[] bytes = readBytes(input);
          pcm = AudioSystem.getAudioInputStream(new ByteArrayInputStream(bytes));
          AudioFormat format = pcm.getFormat();
          ready =
              AudioFormat.Encoding.PCM_SIGNED.equals(format.getEncoding())
                  && format.getSampleSizeInBits() == 16
                  && (format.getChannels() == 1 || format.getChannels() == 2);
          pcmEnded = false;
          return ready;
        }
      } catch (IOException | UnsupportedAudioFileException error) {
        return false;
      }
    }
    ready = delegate.initialize(url);
    return ready;
  }

  private static byte[] readBytes(InputStream input) throws IOException {
    ByteArrayOutputStream result = new ByteArrayOutputStream();
    byte[] buffer = new byte[4096];
    int count;
    while ((count = input.read(buffer)) != -1) result.write(buffer, 0, count);
    return result.toByteArray();
  }

  private SoundBuffer readPcm(boolean all) {
    if (pcmEnded) return null;
    try {
      byte[] bytes;
      if (all) {
        bytes = readBytes(pcm);
        pcmEnded = true;
      } else {
        byte[] buffer = new byte[4096];
        int count = pcm.read(buffer);
        if (count < 0) {
          pcmEnded = true;
          return null;
        }
        bytes = java.util.Arrays.copyOf(buffer, count);
      }
      AudioFormat format = pcm.getFormat();
      if (focus) finishFocus(bytes, format, pcm.getFrameLength());
      pcmFramePosition += bytes.length / format.getFrameSize();
      SoundBuffer buffer = new SoundBuffer(bytes, format);
      return ui ? centered(buffer) : buffer;
    } catch (IOException error) {
      pcmEnded = true;
      return null;
    }
  }

  /** Adapt Miles' short stop ramp; keep the source WAV and all earlier samples intact. */
  private void finishFocus(byte[] bytes, AudioFormat format, long totalFrames) {
    if (totalFrames <= 0) return;
    int ramp = (int) Math.min(STOP_RAMP_SAMPLES, totalFrames);
    int frameSize = format.getFrameSize();
    int lo = format.isBigEndian() ? 1 : 0, hi = 1 - lo;
    for (int offset = 0; offset < bytes.length; offset += frameSize) {
      long remaining = totalFrames - 1 - (pcmFramePosition + offset / frameSize);
      if (remaining >= ramp) continue;
      for (int channel = 0; channel < format.getChannels(); channel++) {
        int p = offset + channel * 2;
        int sample = (short) ((bytes[p + lo] & 255) | bytes[p + hi] << 8);
        int level = ramp < 2 ? 0 : (int) (sample * Math.max(0, remaining) / (ramp - 1));
        bytes[p + lo] = (byte) level;
        bytes[p + hi] = (byte) (level >> 8);
      }
    }
  }

  /** Identical samples in both output channels make a centered mono signal, without re-encoding. */
  static SoundBuffer centered(SoundBuffer source) {
    if (source == null || source.audioData == null) return source;
    AudioFormat format = source.audioFormat;
    if (format.getChannels() == 2) {
      if (!AudioFormat.Encoding.PCM_SIGNED.equals(format.getEncoding())
          || format.getSampleSizeInBits() != 16
          || source.audioData.length % 4 != 0) return source;
      byte[] data = new byte[source.audioData.length];
      int lo = format.isBigEndian() ? 1 : 0, hi = 1 - lo;
      for (int i = 0; i < data.length; i += 4) {
        int left = (short) ((source.audioData[i + lo] & 255) | source.audioData[i + hi] << 8);
        int right =
            (short) ((source.audioData[i + 2 + lo] & 255) | source.audioData[i + 2 + hi] << 8);
        int mono = (left + right) / 2;
        data[i + lo] = data[i + 2 + lo] = (byte) mono;
        data[i + hi] = data[i + 2 + hi] = (byte) (mono >> 8);
      }
      return new SoundBuffer(data, format);
    }
    if (format.getChannels() != 1) return source;
    int sample = format.getFrameSize();
    if (sample < 1 || source.audioData.length % sample != 0) return source;
    byte[] data = new byte[source.audioData.length * 2];
    for (int in = 0, out = 0; in < source.audioData.length; in += sample, out += sample * 2) {
      System.arraycopy(source.audioData, in, data, out, sample);
      System.arraycopy(source.audioData, in, data, out + sample, sample);
    }
    return new SoundBuffer(data, outputFormat(format));
  }

  private static AudioFormat outputFormat(AudioFormat source) {
    if (source == null || source.getChannels() != 1) return source;
    return new AudioFormat(
        source.getEncoding(),
        source.getSampleRate(),
        source.getSampleSizeInBits(),
        2,
        source.getFrameSize() * 2,
        source.getFrameRate(),
        source.isBigEndian());
  }

  @Override
  public SoundBuffer read() {
    if (!ready) return null;
    if (pcm != null) return readPcm(false);
    SoundBuffer result = delegate.read();
    return ui ? centered(result) : result;
  }

  @Override
  public SoundBuffer readAll() {
    // Java 1.11's loader ignores initialize(false). Do not enter JOrbis's empty-stream
    // read loop if a resource is briefly unavailable during a graphics/language reload.
    if (!ready) return null;
    if (pcm != null) return readPcm(true);
    SoundBuffer result = delegate.readAll();
    return ui ? centered(result) : result;
  }

  @Override
  public AudioFormat getAudioFormat() {
    if (pcm != null) return ui ? outputFormat(pcm.getFormat()) : pcm.getFormat();
    return ui ? outputFormat(delegate.getAudioFormat()) : delegate.getAudioFormat();
  }

  @Override
  public void reverseByteOrder(boolean reverse) {
    delegate.reverseByteOrder(reverse);
  }

  @Override
  public boolean initialized() {
    return ready;
  }

  @Override
  public boolean endOfStream() {
    return pcm != null ? pcmEnded : delegate.endOfStream();
  }

  @Override
  public void cleanup() {
    if (pcm != null) {
      try {
        pcm.close();
      } catch (IOException ignored) {
      }
      pcm = null;
      ready = false;
      return;
    }
    try {
      delegate.cleanup();
    } catch (NullPointerException uninitialized) {
      // JOrbis also dereferences its absent decoder state when initialize(false) is cleaned up.
      if (ready) throw uninitialized;
    } finally {
      ready = false;
    }
  }
}
