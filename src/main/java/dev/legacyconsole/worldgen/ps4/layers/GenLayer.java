// PS4 biome-layer port; see docs/LEGACY-WORLDGEN.md for source methods and verification.
package dev.legacyconsole.worldgen.ps4.layers;


import dev.legacyconsole.worldgen.ps4.Ps4BiomeData;

abstract class GenLayer {

  private long worldGenSeed;

  protected GenLayer parent;

  private long chunkSeed;

  protected long baseSeed;

  public GenLayer(long p_i2125_1_) {
    this.baseSeed = p_i2125_1_;
    this.baseSeed *= this.baseSeed * 6364136223846793005L + 1442695040888963407L;
    this.baseSeed += p_i2125_1_;
    this.baseSeed *= this.baseSeed * 6364136223846793005L + 1442695040888963407L;
    this.baseSeed += p_i2125_1_;
    this.baseSeed *= this.baseSeed * 6364136223846793005L + 1442695040888963407L;
    this.baseSeed += p_i2125_1_;
  }

  public void initWorldGenSeed(long seed) {
    this.worldGenSeed = seed;

    if (this.parent != null) {
      this.parent.initWorldGenSeed(seed);
    }

    this.worldGenSeed *= this.worldGenSeed * 6364136223846793005L + 1442695040888963407L;
    this.worldGenSeed += this.baseSeed;
    this.worldGenSeed *= this.worldGenSeed * 6364136223846793005L + 1442695040888963407L;
    this.worldGenSeed += this.baseSeed;
    this.worldGenSeed *= this.worldGenSeed * 6364136223846793005L + 1442695040888963407L;
    this.worldGenSeed += this.baseSeed;
  }

  public void initChunkSeed(long p_75903_1_, long p_75903_3_) {
    this.chunkSeed = this.worldGenSeed;
    this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
    this.chunkSeed += p_75903_1_;
    this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
    this.chunkSeed += p_75903_3_;
    this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
    this.chunkSeed += p_75903_1_;
    this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
    this.chunkSeed += p_75903_3_;
  }

  protected int nextInt(int p_75902_1_) {
    int i = (int) ((this.chunkSeed >> 24) % (long) p_75902_1_);

    if (i < 0) {
      i += p_75902_1_;
    }

    this.chunkSeed *= this.chunkSeed * 6364136223846793005L + 1442695040888963407L;
    this.chunkSeed += this.worldGenSeed;
    return i;
  }

  public abstract int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight);

  protected static boolean biomesEqualOrMesaPlateau(int biomeIDA, int biomeIDB) {
    if (biomeIDA == biomeIDB) {
      return true;
    } else {
      Ps4BiomeData biome = Ps4BiomeData.getBiome(biomeIDA);
      Ps4BiomeData biome1 = Ps4BiomeData.getBiome(biomeIDB);
      return biome != null && biome1 != null
          ? (biome != Ps4BiomeData.MESA_ROCK && biome != Ps4BiomeData.MESA_CLEAR_ROCK
              ? biome == biome1 || biome.getBiomeClass() == biome1.getBiomeClass()
              : biome1 == Ps4BiomeData.MESA_ROCK || biome1 == Ps4BiomeData.MESA_CLEAR_ROCK)
          : false;
    }
  }

  protected static boolean isBiomeOceanic(int p_151618_0_) {
    return Ps4BiomeData.isOcean(p_151618_0_);
  }

  protected int selectRandom(int... p_151619_1_) {
    return p_151619_1_[this.nextInt(p_151619_1_.length)];
  }

  protected int selectModeOrRandom(
      int p_151617_1_, int p_151617_2_, int p_151617_3_, int p_151617_4_) {
    return p_151617_2_ == p_151617_3_ && p_151617_3_ == p_151617_4_
        ? p_151617_2_
        : (p_151617_1_ == p_151617_2_ && p_151617_1_ == p_151617_3_
            ? p_151617_1_
            : (p_151617_1_ == p_151617_2_ && p_151617_1_ == p_151617_4_
                ? p_151617_1_
                : (p_151617_1_ == p_151617_3_ && p_151617_1_ == p_151617_4_
                    ? p_151617_1_
                    : (p_151617_1_ == p_151617_2_ && p_151617_3_ != p_151617_4_
                        ? p_151617_1_
                        : (p_151617_1_ == p_151617_3_ && p_151617_2_ != p_151617_4_
                            ? p_151617_1_
                            : (p_151617_1_ == p_151617_4_ && p_151617_2_ != p_151617_3_
                                ? p_151617_1_
                                : (p_151617_2_ == p_151617_3_ && p_151617_1_ != p_151617_4_
                                    ? p_151617_2_
                                    : (p_151617_2_ == p_151617_4_ && p_151617_1_ != p_151617_3_
                                        ? p_151617_2_
                                        : (p_151617_3_ == p_151617_4_ && p_151617_1_ != p_151617_2_
                                            ? p_151617_3_
                                            : this.selectRandom(
                                                new int[] {
                                                  p_151617_1_, p_151617_2_, p_151617_3_, p_151617_4_
                                                }))))))))));
  }
}
