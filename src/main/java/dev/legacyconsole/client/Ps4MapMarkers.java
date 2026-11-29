package dev.legacyconsole.client;

import net.minecraft.world.storage.MapDecoration;

/** Player-arrow cells in mcps4's four-column misc/mapicons.png. */
public final class Ps4MapMarkers {
  private static final int[] PLAYER_IMAGES = {0, 1, 2, 3, 8, 9, 10, 11};

  private Ps4MapMarkers() {}

  public static int image(int slot) {
    return slot >= 0 && slot < PLAYER_IMAGES.length ? PLAYER_IMAGES[slot] : -1;
  }
  /** 0x44a751 selects type 16+player for nearby off-map markers. */
  public static int image(int slot, MapDecoration.Type type) {
    int image = image(slot);
    if (image < 0) return -1;
    switch (type) {
      case PLAYER:
      case PLAYER_OFF_LIMITS:
        return image;
      case PLAYER_OFF_MAP:
        return 16 + image;
      default:
        return -1;
    }
  }

  public static float u(int image, float javaU) {
    return ((image & 3) + javaU * 16) / 4;
  }

  public static float v(int image, float javaV) {
    return (((image & 15) >> 2) + javaV * 16) / 4;
  }
}
