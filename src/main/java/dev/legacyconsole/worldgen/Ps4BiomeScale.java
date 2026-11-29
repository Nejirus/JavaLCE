package dev.legacyconsole.worldgen;


/** PS4 LevelData biome scale, stored as 0/1/2 by the original layer factory. */
public enum Ps4BiomeScale {
  SMALL("Small"),
  MEDIUM("Medium"),
  LARGE("Large");
  public final String label;

  Ps4BiomeScale(String label) {
    this.label = label;
  }
}
