package dev.legacyconsole.client;

import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.*;
import net.minecraft.client.audio.*;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;

public class ConsoleDimensionAudioTest {
  private static final class Handler extends SoundHandler {
    final List<ISound> stopped=new ArrayList<>();
    Handler(){super(null,null);}
    @Override public void stopSound(ISound sound){stopped.add(sound);}
  }
  private static Field field(String name)throws Exception{Field f=ConsoleAudio.class.getDeclaredField(name);f.setAccessible(true);return f;}
  private static ISound music(){return new PositionedSoundRecord(new ResourceLocation("legacyconsole:music.calm1"),SoundCategory.MUSIC,1,1,false,0,ISound.AttenuationType.NONE,0,0,0);}
  @Test public void everyDimensionChangeStopsTheOwnedStreamAndResetsItsDelay()throws Exception {
    Object previous=field("current").get(null);
    try {
      for(int from:new int[]{-1,0,1})for(int to:new int[]{-1,0,1}) {
        ConsoleAudio audio=new ConsoleAudio();ISound owned=music();field("music").set(audio,owned);field("musicDimension").setInt(audio,from);
        LceMusicPlaylist playlist=(LceMusicPlaylist)field("playlist").get(audio);playlist.completed();
        Handler handler=new Handler();audio.updateDimension(to,handler);
        if(from==to){assertSame(owned,field("music").get(audio));assertTrue(handler.stopped.isEmpty());}
        else{assertNull(field("music").get(audio));assertEquals(Collections.singletonList(owned),handler.stopped);assertTrue(playlist.ready(0));}
      }
      ConsoleAudio audio=new ConsoleAudio();field("musicDimension").setInt(audio,-1);LceMusicPlaylist playlist=(LceMusicPlaylist)field("playlist").get(audio);playlist.completed();audio.updateDimension(0,new Handler());assertTrue(playlist.ready(0));
      assertEquals(-1,ConsoleAudio.musicPool(-1));assertEquals(1,ConsoleAudio.musicPool(1));assertEquals(0,ConsoleAudio.musicPool(0));assertEquals(0,ConsoleAudio.musicPool(42));
    }finally{field("current").set(null,previous);}
  }
  @Test public void originalPortalRecordingIsGlobalAndEyeInsertionRemainsPositional() {
    PositionedSoundRecord fill=ConsolePortalAudio.sound(1039,new BlockPos(12,64,-3));
    assertEquals("legacyconsole:block.end_portal_frame.fill",fill.getSoundLocation().toString());assertEquals(ISound.AttenuationType.LINEAR,fill.getAttenuationType());assertEquals(12.5f,fill.getXPosF(),0);
    PositionedSoundRecord open=ConsolePortalAudio.sound(1038,BlockPos.ORIGIN);assertEquals(ISound.AttenuationType.NONE,open.getAttenuationType());assertEquals("legacyconsole:block.end_portal.spawn",open.getSoundLocation().toString());assertNull(ConsolePortalAudio.sound(2001,BlockPos.ORIGIN));
  }
}
