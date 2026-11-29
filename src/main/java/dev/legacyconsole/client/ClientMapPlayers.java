package dev.legacyconsole.client;

import java.util.HashMap;
import java.util.Map;

public final class ClientMapPlayers {
  private static final Map<Integer, byte[]> maps = new HashMap<>();

  private ClientMapPlayers() {}

  public static void clear() {
    maps.clear();
  }

  public static void receive(int id, byte[] slots) {
    maps.put(id, slots.clone());
  }

  public static int slot(int map, int decoration) {
    byte[] values = maps.get(map);
    return values != null && decoration >= 0 && decoration < values.length
        ? values[decoration]
        : -1;
  }
}
