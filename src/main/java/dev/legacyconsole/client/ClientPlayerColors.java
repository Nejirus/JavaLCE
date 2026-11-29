package dev.legacyconsole.client;

import java.util.*;
import net.minecraft.nbt.NBTTagCompound;

public final class ClientPlayerColors {
  private static Map<UUID, Integer> players = Collections.emptyMap();

  private ClientPlayerColors() {}

  public static void clear() {
    players = Collections.emptyMap();
  }

  public static int index(UUID id) {
    return players.getOrDefault(id, -1);
  }

  public static void receive(NBTTagCompound state) {
    Map<UUID, Integer> next = new HashMap<>();
    if (state != null)
      for (net.minecraft.nbt.NBTBase value : state.getTagList("players", 10)) {
        NBTTagCompound p = (NBTTagCompound) value;
        int index = p.getInteger("index");
        if (p.hasUniqueId("uuid")
            && index >= 0
            && index < dev.legacyconsole.world.Ps4PlayerColors.SLOTS)
          next.put(p.getUniqueId("uuid"), index);
      }
    players = Collections.unmodifiableMap(next);
  }
}
