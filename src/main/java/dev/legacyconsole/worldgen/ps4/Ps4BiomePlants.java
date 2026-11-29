package dev.legacyconsole.worldgen.ps4;

import java.util.Random;

/** Recovered biome flower/grass selectors; these consume the population RNG. */
public final class Ps4BiomePlants {
  public enum Flowers {
    DEFAULT,
    FOREST,
    PLAINS,
    SWAMP
  }

  public enum Grass {
    DEFAULT,
    TAIGA,
    JUNGLE,
    BAMBOO_JUNGLE
  }

  private static final Ps4SurfaceNoise NOISE = new Ps4SurfaceNoise(new Random(2345), 1);

  private Ps4BiomePlants() {}

  public static double biomeNoise(double x, double z) {
    return NOISE.getValue(x, z);
  }

  public static int grass(Grass biome, Random random) {
    int variant =
        ((java.util.function.Supplier<Integer>)
                (() -> {
                  switch (biome) {
                    case DEFAULT:
                      {
                        return 1;
                      }
                    case TAIGA:
                      {
                        return random.nextInt(5) > 0 ? 2 : 1;
                      }
                    case JUNGLE:
                    case BAMBOO_JUNGLE:
                      {
                        return random.nextInt(4) == 0 ? 2 : 1;
                      }
                    default:
                      throw new IllegalArgumentException("Grass biome");
                  }
                }))
            .get();
    return 31 | (variant << 16);
  }

  public static int flower(Flowers biome, int variant, Random random, int x, int z) {
    double noise =
        biome == Flowers.FOREST && variant == 1
            ? NOISE.getValue((double) x / 48.0, (double) z / 48.0)
            : biome == Flowers.PLAINS ? NOISE.getValue((double) x / 200.0, (double) z / 200.0) : 0;
    return flowerWithNoise(biome, variant, random, noise);
  }

  static int flowerWithNoise(Flowers biome, int variant, Random random, double noise) {
    switch (biome) {
      case DEFAULT:
        {
          return random.nextInt(3) > 0 ? 37 : 38;
        }
      case SWAMP:
        {
          return red(1);
        }
      case FOREST:
        {
          if (variant != 1) return random.nextBoolean() ? red(10) : 37;
          double clamped = Math.min(Math.max((noise + 1.0) * 0.5, 0), 0.9999);
          int index = (int) (clamped * 12.0);
          return index == 2 ? 38 : index == 0 ? 37 : red(index - 1);
        }
      case PLAINS:
        {
          int draw = random.nextInt(4);
          if (noise < -0.8)
            return red(
                ((java.util.function.Supplier<Integer>)
                        (() -> {
                          switch (draw) {
                            case 0:
                              {
                                return 5;
                              }
                            case 1:
                              {
                                return 4;
                              }
                            case 2:
                              {
                                return 7;
                              }
                            default:
                              {
                                return 6;
                              }
                          }
                        }))
                    .get());
          if (draw == 0) return 37;
          switch (random.nextInt(4)) {
            case 0:
              {
                return 38;
              }
            case 1:
              {
                return red(3);
              }
            case 2:
              {
                return red(8);
              }
            default:
              {
                return red(9);
              }
          }
        }
    }
    throw new IllegalArgumentException("Flower biome");
  }

  private static int red(int variant) {
    return 38 | (variant << 16);
  }
}
