package dev.legacyconsole.client;

import static org.junit.Assert.*;

import java.lang.reflect.Field;
import net.minecraft.client.audio.*;
import net.minecraft.util.*;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import org.junit.Test;

public class ConsoleAudioEventTest {
  @Test
  public void noteBlocksDoNotTakeTheMusicChannelButActualDiscsDo() throws Exception {
    boolean oldMusic = ClientConfig.menuMusic;
    try {
      ClientConfig.menuMusic = true;
      ConsoleAudio audio = new ConsoleAudio();
      Field record = ConsoleAudio.class.getDeclaredField("record");
      record.setAccessible(true);
      ISound note =
          new PositionedSoundRecord(
              new ResourceLocation("block.note.harp"),
              SoundCategory.RECORDS,
              1,
              1,
              false,
              0,
              ISound.AttenuationType.LINEAR,
              12,
              64,
              12);
      audio.replaceVanilla(new PlaySoundEvent(null, note));
      assertNull(
          "The native RECORDS category also contains non-streaming note-block effects",
          record.get(audio));
      ISound disc =
          new PositionedSoundRecord(
              new ResourceLocation("record.cat"),
              SoundCategory.RECORDS,
              1,
              1,
              false,
              0,
              ISound.AttenuationType.LINEAR,
              12,
              64,
              12);
      audio.replaceVanilla(new PlaySoundEvent(null, disc));
      assertSame(disc, record.get(audio));
    } finally {
      ClientConfig.menuMusic = oldMusic;
    }
  }
}
