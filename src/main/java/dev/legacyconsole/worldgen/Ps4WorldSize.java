package dev.legacyconsole.worldgen;


/** Sizes from LCE LevelData/LevelType, measured in Overworld blocks. */
public enum Ps4WorldSize {
  CLASSIC("Classic", 864),
  SMALL("Small", 1024),
  MEDIUM("Medium", 3072),
  LARGE("Large", 5120);
  public final String label;
  public final int blocks;

  Ps4WorldSize(String label, int blocks) {
    this.label = label;
    this.blocks = blocks;
  }

  public Ps4WorldSize next() {
    return values()[(ordinal() + 1) % values().length];
  }
  /** PS4 Dimension::isWithinBounds: origin-centered, minimum inclusive, maximum exclusive. */
  public int minBlock() {
    return -blocks / 2;
  }

  public int maxBlockExclusive() {
    return blocks / 2;
  }

  public boolean containsBlock(int x, int z) {
    return x >= minBlock() && x < maxBlockExclusive() && z >= minBlock() && z < maxBlockExclusive();
  }

  public boolean containsChunk(int x, int z) {
    int half = blocks / 32;
    return x >= -half && x < half && z >= -half && z < half;
  }
}
