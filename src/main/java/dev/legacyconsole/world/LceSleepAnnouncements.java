package dev.legacyconsole.world;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

/** 1.17.1 BedTile/ServerPlayer announcements, attached to 1.11's sleeping-flag updates. */
public final class LceSleepAnnouncements {
  private static final Map<WorldServer, Set<UUID>> PREVIOUS = new WeakHashMap<>();
  private static final Map<String, String> TEXT = read();

  private LceSleepAnnouncements() {}

  public static void update(WorldServer level) {
    List<EntityPlayerMP> players = new ArrayList<>(), eligible = new ArrayList<>();
    Set<UUID> sleeping = new HashSet<>();
    for (EntityPlayer player : level.playerEntities)
      if (player instanceof EntityPlayerMP) {
        EntityPlayerMP p = (EntityPlayerMP) player;
        players.add(p);
        if (!p.isSpectator()) {
          eligible.add(p);
          if (p.isPlayerSleeping()) sleeping.add(p.getUniqueID());
        }
      }
    Set<UUID> before = PREVIOUS.put(level, sleeping);
    // 1.11 has no sleeping-percentage rule: native night skipping already requires all players.
    if (!level.provider.isSurfaceWorld()
        || level.getMinecraftServer().isSinglePlayer()
            && !dev.legacyconsole.LegacyConsole.proxy.isPublished(level.getMinecraftServer())
        || sleeping.isEmpty()
        || sleeping.size() == eligible.size()) return;
    Set<UUID> added = newSleepers(before, sleeping, eligible.size());
    for (EntityPlayerMP sleeper : eligible)
      if (added.contains(sleeper.getUniqueID()))
        for (EntityPlayerMP recipient : players)
          recipient.sendMessage(
              new TextComponentString(
                  message(recipient == sleeper, sleeper.getDisplayName().getUnformattedText())));
  }

  public static Set<UUID> newSleepers(Set<UUID> before, Set<UUID> current, int eligible) {
    if (current.isEmpty() || current.size() >= eligible) return Collections.emptySet();
    Set<UUID> added = new HashSet<>(current);
    if (before != null) added.removeAll(before);
    return added;
  }

  public static String message(boolean self, String name) {
    return self
        ? TEXT.get("IDS_TILE_BED_MESLEEP")
        : TEXT.get("IDS_TILE_BED_PLAYERSLEEP").replace("%s", name);
  }

  private static Map<String, String> read() {
    try (InputStreamReader in =
        new InputStreamReader(
            LceSleepAnnouncements.class.getResourceAsStream(
                "/assets/legacyconsole/sleep_messages.json"),
            StandardCharsets.UTF_8)) {
      return new Gson()
          .fromJson(in, new com.google.gson.reflect.TypeToken<Map<String, String>>() {}.getType());
    } catch (Exception e) {
      throw new ExceptionInInitializerError(e);
    }
  }
}
