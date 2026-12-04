package dev.legacyconsole.client;
import java.nio.file.*;import java.util.*;import java.lang.reflect.*;
import net.minecraft.client.*;import net.minecraftforge.fml.common.Mod;import net.minecraftforge.event.TickEvent;import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid="legacyconsole") public final class Audio22Qa {
 static long start,last;static boolean stopped,reloaded;
 static Object value(Object owner,String field)throws Exception {Field f=owner.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(owner);}
 @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e){if(stopped||e.phase!=TickEvent.Phase.END)return;long now=System.currentTimeMillis();if(start==0)start=now;if(now-last<1000)return;last=now;try {
  var mc=Minecraft.getInstance();var audio=ConsoleAudio.shared();var track=ConsoleAudio.music();var engine=((dev.legacyconsole.port.SoundManagerAccess)mc.getSoundManager()).legacy$engine();
  String line=(now-start)+" intro="+dev.legacyconsole.client.loading.ConsoleStartup.active()+" assets="+ConsoleAudio.startupAssetsReady()+" ready="+((dev.legacyconsole.port.SoundEngineAccess)engine).legacy$ready()+" track="+(track==null?null:track.getLocation())+" file="+(track==null||track.getSound()==null?null:track.getSound().getPath())+" playing="+(track!=null&&((dev.legacyconsole.port.SoundEngineAccess)engine).legacy$isPlaying(track))+" started="+value(audio,"started")+" delay="+value(value(audio,"playlist"),"delay")+" pack="+Ps4PackMusic.id()+" screen="+(mc.screen==null?null:mc.screen.getClass().getSimpleName());
  Files.writeString(Path.of("/workspace/scratch/entities22/audio-baseline.txt"),line+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
  if(track!=null){
   var channels=(java.util.Map<?,?>)value(engine,"instanceToChannel");var h=(net.minecraft.client.sounds.ChannelAccess.ChannelHandle)channels.get(track);
   if(h!=null)h.execute(c->{try{int source=(Integer)value(c,"source");String state="AL "+(now-start)+" state="+org.lwjgl.openal.AL10.alGetSourcei(source,org.lwjgl.openal.AL10.AL_SOURCE_STATE)+" gain="+org.lwjgl.openal.AL10.alGetSourcef(source,org.lwjgl.openal.AL10.AL_GAIN)+" offset="+org.lwjgl.openal.AL10.alGetSourcef(source,org.lwjgl.openal.AL11.AL_SEC_OFFSET)+" queued="+org.lwjgl.openal.AL10.alGetSourcei(source,org.lwjgl.openal.AL10.AL_BUFFERS_QUEUED);Files.writeString(Path.of("/workspace/scratch/entities22/audio-baseline.txt"),state+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception err){err.printStackTrace();}});
  }
  if(!reloaded&&now-start>8000&&!dev.legacyconsole.client.loading.ConsoleStartup.active()){reloaded=true;Files.writeString(Path.of("/workspace/scratch/entities22/audio-baseline.txt"),"FORCED RESOURCE RELOAD\n",StandardOpenOption.APPEND);mc.reloadResourcePacks();}
  if(now-start>30000){stopped=true;mc.stop();}
 }catch(Throwable t){t.printStackTrace();stopped=true;Minecraft.getInstance().stop();}}
}
