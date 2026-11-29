package dev.legacyconsole.worldgen.ps4;

/**
 * Final decoration count stores from all 72 original Biome constructors invoked by mcps4
 * Biome::initBiomes, 0x7f900. Each result is the starting configuration, before biome-specific
 * decoration mutates any counts.
 */
public final class Ps4BiomeSettings {
  private Ps4BiomeSettings() {}

  public static Ps4BiomeDecorator.Settings forBiome(int id) {
    switch (id) {
      case 0:
      case 10:
      case 24:
      case 44:
      case 45:
      case 46:
      case 47:
      case 48:
      case 49:
        {
          return settings(0, 0, .1F, 2, 1, 0, 0, 0, 0, 1, 3, 1, 0, 20, 12);
        }
      case 1:
      case 129:
        {
          return settings(0, 0, .05F, 4, 10, 0, 0, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 2:
      case 17:
      case 130:
        {
          return settings(0, -999, .1F, 2, 1, 2, 0, 50, 10, 1, 3, 1, 0, 0, 0);
        }
      case 3:
      case 8:
      case 9:
      case 12:
      case 13:
      case 127:
      case 131:
      case 140:
      case 162:
        {
          return Ps4BiomeDecorator.Settings.defaults();
        }
      case 4:
      case 18:
      case 27:
      case 28:
      case 155:
      case 156:
        {
          return settings(0, 10, .1F, 2, 2, 0, 0, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 5:
      case 19:
      case 30:
      case 31:
      case 133:
      case 158:
        {
          return settings(0, 10, .1F, 2, 1, 0, 1, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 6:
      case 134:
        {
          return settings(4, 2, .1F, 1, 5, 1, 8, 10, 0, 0, 0, 1, 0, 0, 10);
        }
      case 7:
      case 11:
        {
          return settings(0, 0, .1F, 2, 1, 0, 0, 0, 0, 1, 3, 1, 0, 0, 12);
        }
      case 42:
      case 43:
        {
          return new Ps4BiomeDecorator.Settings(
              0, 0, .1F, 2, 1, 0, 0, 0, 0, 1, 3, 1, 0, 0, 4, 12, true);
        }
      case 14:
      case 15:
        {
          return settings(0, -100, .1F, -100, -100, 0, 1, 0, 0, 1, 3, 1, 1, 0, 0);
        }
      case 16:
      case 25:
      case 26:
        {
          return settings(0, -999, .1F, 2, 1, 0, 0, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 20:
      case 34:
        {
          return settings(0, 3, .1F, 2, 1, 0, 0, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 21:
      case 22:
      case 149:
        {
          return settings(0, 50, .1F, 4, 25, 0, 0, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 23:
      case 151:
        {
          return settings(0, 2, .1F, 4, 25, 0, 0, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 29:
      case 157:
        {
          return settings(0, -999, .1F, 2, 2, 0, 0, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 32:
      case 33:
      case 160:
      case 161:
        {
          return settings(0, 10, .1F, 2, 7, 1, 3, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 35:
      case 36:
        {
          return settings(0, 1, .1F, 4, 20, 0, 0, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 37:
      case 39:
      case 165:
      case 167:
        {
          return settings(0, -999, .1F, 0, 1, 20, 0, 3, 5, 1, 3, 1, 0, 0, 0);
        }
      case 38:
      case 166:
        {
          return settings(0, 5, .1F, 0, 1, 20, 0, 3, 5, 1, 3, 1, 0, 0, 0);
        }
      case 40:
      case 41:
        {
          return settings(0, 5, .1F, 4, 150, 0, 0, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 132:
        {
          return settings(0, 6, .1F, 100, 1, 0, 0, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      case 163:
      case 164:
        {
          return settings(0, 2, .1F, 2, 5, 0, 0, 0, 0, 1, 3, 1, 0, 0, 0);
        }
      default:
        {
          throw new IllegalArgumentException("Unregistered PS4 biome: " + id);
        }
    }
  }

  private static Ps4BiomeDecorator.Settings settings(
      int waterlilies,
      int trees,
      float chance,
      int flowers,
      int grass,
      int deadBushes,
      int mushrooms,
      int reeds,
      int cacti,
      int gravel,
      int sand,
      int clay,
      int hugeMushrooms,
      int kelp,
      int seagrass) {
    return new Ps4BiomeDecorator.Settings(
        waterlilies,
        trees,
        chance,
        flowers,
        grass,
        deadBushes,
        mushrooms,
        reeds,
        cacti,
        gravel,
        sand,
        clay,
        hugeMushrooms,
        0,
        0,
        true);
  }
}
