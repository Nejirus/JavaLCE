package dev.legacyconsole.client;

import java.io.*;
import com.mojang.blaze3d.audio.OggAudioStream;
import net.minecraft.client.sounds.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Keep the compressed track independent of ZIP handles closed by a pack reload. */
public final class ConsoleMusicStream {
  private ConsoleMusicStream() {}
  public static AudioStream open(ResourceManager resources,ResourceLocation file,boolean loop)throws IOException {
    byte[] compressed;
    try(var resource=resources.getResource(file);var input=resource.getInputStream()) {
      compressed=input.readAllBytes();
    }
    InputStream source=new ByteArrayInputStream(compressed);
    return loop?new LoopingAudioStream(OggAudioStream::new,source):new OggAudioStream(source);
  }
}
