package dev.legacyconsole.client;

import dev.legacyconsole.LegacyConsole;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class ConsoleAudio {
  private static ConsoleAudio current;
  private static int builtinPackRefreshes;
  private ISound music;
  private final java.util.Random random = new java.util.Random();
  private final LceMusicPlaylist playlist = new LceMusicPlaylist(random);
  private final LceAudioClock clock = new LceAudioClock();
  private ISound record;
  private int musicStarted, recordStarted;
  private int musicDimension;
  private String musicPack="";
  private int packPool=-1;
  private long startupUpdated;

  public ConsoleAudio() {
    current = this;
  }

  /** LCE's sound engine keeps ticking outside Minecraft.cpp's paused-world branch. */
  public static boolean pauseWithWorld(
      net.minecraft.client.audio.SoundManager manager, ISound sound) {
    if (ClientConfig.menuMusic && current != null && sound == current.music) return false;
    return manager.isSoundPlaying(sound);
  }

  /** Use the normal game stream as soon as its first sound engine is ready. */
  public static void startupTick() {
    if (current == null || !dev.legacyconsole.client.loading.ConsoleStartup.active()) return;
    Minecraft mc = Minecraft.getMinecraft();
    if (!mc.isCallingFromMinecraftThread() || mc.getSoundHandler() == null) return;
    long now = System.nanoTime();
    if (current.startupUpdated != 0 && now - current.startupUpdated < 50_000_000L) return;
    current.startupUpdated = now;
    net.minecraft.client.audio.SoundManager manager =
        net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
            net.minecraft.client.audio.SoundHandler.class,
            mc.getSoundHandler(),
            "sndManager",
            "field_147694_f");
    boolean loaded =
        net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
            net.minecraft.client.audio.SoundManager.class, manager, "loaded", "field_148617_f");
    if (loaded) current.tick();
  }

  /** A bundled visual-pack upgrade must not restart the music at the first title frame. */
  public static void refreshBuiltinPack(Runnable refresh) {
    builtinPackRefreshes++;
    try {
      refresh.run();
    } finally {
      builtinPackRefreshes--;
    }
  }

  /** Keep the boot stream through startup definitions and the saved bundle upgrade. */
  public static void reloadForStartup(net.minecraft.client.audio.SoundManager manager) {
    if ((dev.legacyconsole.client.loading.ConsoleStartup.active() || builtinPackRefreshes > 0)
        && ClientConfig.menuMusic
        && current != null
        && current.music != null) {
      java.util.Map<String, ISound> playing =
          net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
              net.minecraft.client.audio.SoundManager.class,
              manager,
              "playingSounds",
              "field_148629_h");
      // Include a queued stream whose first OpenAL buffers are still being filled.
      if (playing.containsValue(current.music)) return;
    }
    manager.reloadSoundSystem();
  }

  /** Minecraft.cpp setLevel intentionally leaves music playing between menus and worlds. */
  public static void worldTransition(net.minecraft.client.audio.SoundHandler handler) {
    if (!ClientConfig.menuMusic || current == null || current.music == null) {
      handler.stopSounds();
      return;
    }
    net.minecraft.client.audio.SoundManager manager =
        net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
            net.minecraft.client.audio.SoundHandler.class, handler, "sndManager", "field_147694_f");
    java.util.Map<String, ISound> playing =
        net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
            net.minecraft.client.audio.SoundManager.class,
            manager,
            "playingSounds",
            "field_148629_h");
    for (ISound sound : new java.util.ArrayList<>(playing.values()))
      if (sound != current.music) handler.stopSound(sound);
    java.util.Map<ISound, Integer> delayed =
        net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
            net.minecraft.client.audio.SoundManager.class,
            manager,
            "delayedSounds",
            "field_148626_m");
    delayed.keySet().removeIf(sound -> sound != current.music);
    // World sources were stopped above; Forge normally clears this in stopAllSounds.
    java.util.List<String> paused =
        net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
            net.minecraft.client.audio.SoundManager.class,
            manager,
            "pausedChannels",
            "field_189000_p");
    paused.clear();
    current.record = null;
  }

  private boolean musicPlaying(Minecraft mc) {
    if (!mc.isGamePaused() && !dev.legacyconsole.client.loading.ConsoleStartup.active())
      return mc.getSoundHandler().isSoundPlaying(music);
    net.minecraft.client.audio.SoundManager manager =
        net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
            net.minecraft.client.audio.SoundHandler.class,
            mc.getSoundHandler(),
            "sndManager",
            "field_147694_f");
    paulscode.sound.SoundSystem system =
        net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
            net.minecraft.client.audio.SoundManager.class, manager, "sndSystem", "field_148620_e");
    if (system == null) return false;
    java.util.Map<String, ISound> playing =
        net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
            net.minecraft.client.audio.SoundManager.class,
            manager,
            "playingSounds",
            "field_148629_h");
    for (java.util.Map.Entry<String, ISound> entry : playing.entrySet()) {
      if (entry.getValue() != music) continue;
      // Vanilla's sound update is suspended with the world. Keep only our stream's
      // volume/completion live; ticking every world sound here would unfreeze them.
      system.setVolume(
          entry.getKey(),
          net.minecraft.util.math.MathHelper.clamp(
              music.getVolume() * mc.gameSettings.getSoundLevel(SoundCategory.MUSIC), 0, 1));
      return system.playing(entry.getKey());
    }
    return false;
  }

  public static void installCodec() {
    try {
      UiSoundCodec.install();
    } catch (paulscode.sound.SoundSystemException error) {
      throw new IllegalStateException("Cannot install centered console UI audio", error);
    }
  }

  @SubscribeEvent
  public void soundSetup(net.minecraftforge.client.event.sound.SoundSetupEvent event) {
    installCodec();
  }

  /** LCE AbstractContainerMenu uses eSFX_Press for pickup, split and quick move. */
  public static void inventoryAction(ClickType type, int button) {
    // Native drag distribution dispatches several internal clicks for one action.
    if (type != ClickType.QUICK_CRAFT || Container.getDragEvent(button) == 2) play("confirm");
  }

  public static void play(String name) {
    if (!ClientConfig.menuSounds) return;
    Minecraft.getMinecraft()
        .getSoundHandler()
        .playSound(
            new PositionedSoundRecord(
                new ResourceLocation(LegacyConsole.ID, "ui." + name),
                SoundCategory.MASTER,
                LceUiSounds.gain(name),
                LceUiSounds.pitch(name, java.util.concurrent.ThreadLocalRandom.current()),
                false,
                0,
                ISound.AttenuationType.NONE,
                0,
                0,
                0));
  }

  public void tick() {
    int sourceFrames = clock.updates(System.nanoTime());
    Minecraft mc = Minecraft.getMinecraft();
    boolean enabled =
        ClientConfig.menuMusic
            && ClientConfig.musicVolume > 0
            && mc.gameSettings.getSoundLevel(SoundCategory.MUSIC) > 0;
    if (!enabled) {
      if (music != null) mc.getSoundHandler().stopSound(music);
      music = null;
      return;
    }
    int dimension = mc.world == null ? 0 : musicPool(mc.world.provider.getDimension());
    updateDimension(dimension, mc.getSoundHandler());
    int pool=Ps4PackMusic.pool(mc.world==null,dimension);
    String pack=Ps4PackMusic.id();
    if(!musicPack.equals(pack) || packPool!=pool) {
      if(music!=null)mc.getSoundHandler().stopSound(music);
      music=null;musicStarted=0;playlist.changedDimension();
      musicPack=pack;packPool=pool;
    }
    if (record != null) {
      if (mc.getSoundHandler().isSoundPlaying(record)) {
        recordStarted = 20;
        return;
      }
      if (++recordStarted < 20) return;
      record = null;
      playlist.completed();
    }
    // SoundManager's async loader needs a few ticks before reporting a stream as active.
    if (music != null && musicPlaying(mc)) {
      musicStarted = 20;
      return;
    }
    if (music != null && ++musicStarted < 20) return;
    if (music != null) {
      music = null;
      playlist.completed();
    }
    if (!playlist.ready(sourceFrames)) return;
    boolean menuOverride=mc.world==null && ClientConfig.musicMode!=0;
    String[] packTracks=menuOverride?null:Ps4PackMusic.tracks(pool);
    String track=menuOverride ? ClientConfig.musicMode==1?"menu2":"menu3"
        : packTracks==null?playlist.next(dimension):playlist.next(pack+":"+pool,packTracks);
    music =
        new MusicRecord(
            new ResourceLocation(LegacyConsole.ID, packTracks==null ? "music."+track : track),
            SoundCategory.MUSIC,
            ClientConfig.musicVolume,
            1,
            false,
            0,
            ISound.AttenuationType.NONE,
            0,
            0,
            0);
    musicDimension = dimension;
    mc.getSoundHandler().playSound(music);
    musicStarted = 0;
  }

  static int musicPool(int dimension) {
    return dimension == -1 ? -1 : dimension == 1 ? 1 : 0;
  }

  void updateDimension(int dimension, net.minecraft.client.audio.SoundHandler handler) {
    if (musicDimension == dimension) return;
    musicDimension = dimension;
    if (music != null) handler.stopSound(music);
    music = null;
    musicStarted = 0;
    playlist.changedDimension();
  }

  @SubscribeEvent
  public void replaceVanilla(PlaySoundEvent event) {
    if (ClientConfig.menuSounds && event.getName().equals("ui.button.click")) {
      event.setResultSound(
          new PositionedSoundRecord(
              new ResourceLocation(LegacyConsole.ID, "ui.confirm"),
              SoundCategory.MASTER,
              LceUiSounds.gain("confirm"),
              1,
              false,
              0,
              ISound.AttenuationType.NONE,
              0,
              0,
              0));
      return;
    }
    if (!ClientConfig.menuMusic || event.getSound() == null) return;
    ResourceLocation id = event.getSound().getSoundLocation();
    // Java also puts note-block effects in RECORDS. Only streaming discs take
    // ownership of LCE's music channel; a note block must not interrupt it.
    if (event.getSound().getCategory() == SoundCategory.RECORDS
        && id.getResourcePath().startsWith("record.")) {
      if (music != null) Minecraft.getMinecraft().getSoundHandler().stopSound(music);
      music = null;
      record = event.getSound();
      recordStarted = 0;
      return;
    }
    if (id.getResourceDomain().equals("minecraft") && id.getResourcePath().startsWith("music."))
      event.setResultSound(null);
  }

  private static final class MusicRecord extends PositionedSoundRecord
      implements net.minecraft.client.audio.ITickableSound {
    MusicRecord(
        ResourceLocation id,
        SoundCategory category,
        float volume,
        float pitch,
        boolean repeat,
        int delay,
        ISound.AttenuationType attenuation,
        float x,
        float y,
        float z) {
      super(id, category, volume, pitch, repeat, delay, attenuation, x, y, z);
    }

    @Override
    public void update() {}

    @Override
    public boolean isDonePlaying() {
      return false;
    }

    @Override
    public float getVolume() {
      return ClientConfig.musicVolume;
    }
  }
}
