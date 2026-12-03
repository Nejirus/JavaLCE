package dev.legacyconsole.worldgen;


/** Sizes from LCE LevelData/LevelType, measured in Overworld blocks. */
public enum Ps4WorldSize {
  CLASSIC("Classic", 864, 3),
  SMALL("Small", 1024, 3),
  MEDIUM("Medium", 3072, 6),
  LARGE("Large", 5120, 8);
  public final String label;
  public final int blocks;
  public final int netherScale;

  Ps4WorldSize(String label, int blocks, int netherScale) {
    this.label = label;
    this.blocks = blocks;
    this.netherScale = netherScale;
  }

  /** NetherDimension::getXZSize (0x2d4370): ceil of Overworld chunks / scale. */
  public int netherChunks() {
    return (blocks / 16 + netherScale - 1) / netherScale;
  }

  public int netherBlocks() {
    return netherChunks() * 16;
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
