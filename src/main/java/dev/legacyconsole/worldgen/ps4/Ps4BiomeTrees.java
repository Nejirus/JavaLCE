package dev.legacyconsole.worldgen.ps4;

import java.util.Random;

/**
 * Original biome tree selectors and feature constructor configurations. State constants follow the
 * original block defaults and cached initializers; notably giant spruce retains CHECK_DECAY, unlike
 * the other spruce features.
 */
public final class Ps4BiomeTrees {
  public enum Biome {
    DEFAULT,
    HILLS,
    FOREST,
    MUTATED_FOREST,
    JUNGLE,
    BAMBOO_JUNGLE,
    SAVANNA,
    PLAINS,
    SWAMP,
    TAIGA,
    ICE,
    MESA
  }

  public enum Kind {
    BASIC,
    BIG_OAK,
    BIRCH,
    PINE,
    SPRUCE,
    GROUND_BUSH,
    SWAMP,
    SAVANNA,
    ROOF,
    MEGA_PINE,
    MEGA_JUNGLE
  }

  public static final class Selection {
    public final Kind kind;

    public Kind kind() {
      return kind;
    }

    public final int baseHeight;

    public int baseHeight() {
      return baseHeight;
    }

    public final int extraRange;

    public int extraRange() {
      return extraRange;
    }

    public final int log;

    public int log() {
      return log;
    }

    public final int leaves;

    public int leaves() {
      return leaves;
    }

    public final boolean jungle;

    public boolean jungle() {
      return jungle;
    }

    public final boolean tall;

    public boolean tall() {
      return tall;
    }

    public final boolean updates;

    public boolean updates() {
      return updates;
    }
    /** Bind the original feature lifecycle to the population voxel bridge. */
    public Ps4BiomeDecorator.Tree bind(Ps4TreeTrunk.Access blocks) {
      Ps4BigTreeFeature big =
          kind == Kind.BIG_OAK ? new Ps4BigTreeFeature(updates, log, leaves) : null;
      return new Ps4BiomeDecorator.Tree() {
        public void prepare() {
          if (big != null) big.prepare();
        }

        public boolean place(Ps4BiomeDecorator.Access world, Random random, int x, int y, int z) {
          switch (kind) {
            case BASIC:
              {
                return Ps4TreeFeature.place(
                    blocks, random, x, y, z, baseHeight, log, leaves, jungle, updates);
              }
            case BIG_OAK:
              {
                return big.place(blocks, random, x, y, z);
              }
            case BIRCH:
              {
                return Ps4BirchFeature.place(
                    blocks, random, x, y, z, baseHeight, log, leaves, tall, updates);
              }
            case PINE:
              {
                return Ps4PineFeature.place(
                    blocks, random, x, y, z, baseHeight, log, leaves, updates);
              }
            case SPRUCE:
              {
                return Ps4SpruceFeature.place(
                    blocks, random, x, y, z, baseHeight, log, leaves, updates);
              }
            case GROUND_BUSH:
              {
                return Ps4GroundBushFeature.place(blocks, random, x, y, z, log, leaves, updates);
              }
            case SWAMP:
              {
                return Ps4SwampTreeFeature.place(
                    blocks, random, x, y, z, baseHeight, log, leaves, updates);
              }
            case SAVANNA:
              {
                return Ps4SavannaTreeFeature.place(
                    blocks, random, x, y, z, baseHeight, log, leaves, updates);
              }
            case ROOF:
              {
                return Ps4RoofTreeFeature.place(
                    blocks, random, x, y, z, baseHeight, log, leaves, updates);
              }
            case MEGA_PINE:
              {
                return Ps4MegaPineFeature.place(
                    blocks, random, x, y, z, baseHeight, extraRange, log, leaves, tall, updates);
              }
            case MEGA_JUNGLE:
              {
                return Ps4MegaJungleFeature.place(
                    blocks, random, x, y, z, baseHeight, extraRange, log, leaves, updates);
              }
          }
          throw new IllegalArgumentException("Tree kind");
        }

        public void postPlace(Ps4BiomeDecorator.Access world, Random random, int x, int y, int z) {
          if (kind == Kind.MEGA_PINE)
            Ps4MegaPineFeature.postPlace(blocks, random, x, y, z, updates);
        }
      };
    }

    public Selection(
        Kind kind,
        int baseHeight,
        int extraRange,
        int log,
        int leaves,
        boolean jungle,
        boolean tall,
        boolean updates) {
      this.kind = kind;
      this.baseHeight = baseHeight;
      this.extraRange = extraRange;
      this.log = log;
      this.leaves = leaves;
      this.jungle = jungle;
      this.tall = tall;
      this.updates = updates;
    }

    @Override
    public boolean equals(Object value) {
      if (!(value instanceof Selection)) return false;
      Selection other = (Selection) value;
      return java.util.Objects.equals(kind, other.kind)
          && java.util.Objects.equals(baseHeight, other.baseHeight)
          && java.util.Objects.equals(extraRange, other.extraRange)
          && java.util.Objects.equals(log, other.log)
          && java.util.Objects.equals(leaves, other.leaves)
          && java.util.Objects.equals(jungle, other.jungle)
          && java.util.Objects.equals(tall, other.tall)
          && java.util.Objects.equals(updates, other.updates);
    }

    @Override
    public int hashCode() {
      return java.util.Objects.hash(
          kind, baseHeight, extraRange, log, leaves, jungle, tall, updates);
    }
  }

  private Ps4BiomeTrees() {}

  public static Selection select(Biome biome, int variant, Random random) {
    switch (biome) {
      case DEFAULT:
        {
          return ordinary(random);
        }
      case ICE:
        {
          return spruce();
        }
      case MESA:
        {
          return basic();
        }
      case HILLS:
        {
          return random.nextInt(3) > 0 ? spruce() : ordinary(random);
        }
      case FOREST:
        {
          if (variant == 3 && random.nextInt(3) > 0)
            return simple(Kind.ROOF, 6, 162 | (1 << 16), 161 | (1 << 16));
          if (variant == 2 || random.nextInt(5) == 0) return birch(false);
          return ordinary(random);
        }
      case MUTATED_FOREST:
        {
          return birch(random.nextBoolean());
        }
      case JUNGLE:
        {
          if (random.nextInt(10) == 0) return big();
          if (random.nextInt(2) == 0) return bush();
          if ((variant & 255) == 0 && random.nextInt(3) == 0) return megaJungle();
          return jungle(random);
        }
      case BAMBOO_JUNGLE:
        {
          if (random.nextInt(20) == 0) return big();
          if (random.nextInt(20) < 3) return bush();
          if (random.nextInt(10) < 7) return megaJungle();
          return jungle(random);
        }
      case SAVANNA:
        {
          return random.nextInt(5) == 0 ? basic() : simple(Kind.SAVANNA, 5, 162, 161);
        }
      case PLAINS:
        {
          return random.nextInt(3) == 0 ? big() : basic();
        }
      case SWAMP:
        {
          return simple(Kind.SWAMP, 5, 17, 18);
        }
      case TAIGA:
        {
          if ((variant == 1 || variant == 2) && random.nextInt(3) == 0) {
            boolean tall = variant == 2 || random.nextInt(13) == 0;
            return new Selection(
                Kind.MEGA_PINE, 13, 15, 17 | (1 << 16), 18 | (9 << 16), false, tall, false);
          }
          return random.nextInt(3) == 0
              ? simple(Kind.PINE, 7, 17 | (1 << 16), 18 | (1 << 16))
              : spruce();
        }
    }
    throw new IllegalArgumentException("Tree biome");
  }

  private static Selection ordinary(Random random) {
    return random.nextInt(10) == 0 ? big() : basic();
  }

  private static Selection simple(Kind kind, int height, int log, int leaves) {
    return new Selection(kind, height, 0, log, leaves, false, false, false);
  }

  private static Selection basic() {
    return simple(Kind.BASIC, 4, 17, 18);
  }

  private static Selection big() {
    return simple(Kind.BIG_OAK, 5, 17, 18 | (8 << 16));
  }

  private static Selection spruce() {
    return simple(Kind.SPRUCE, 6, 17 | (1 << 16), 18 | (1 << 16));
  }

  private static Selection birch(boolean tall) {
    return new Selection(Kind.BIRCH, 5, 0, 17 | (2 << 16), 18 | (2 << 16), false, tall, false);
  }

  private static Selection bush() {
    return simple(Kind.GROUND_BUSH, 4, 17 | (3 << 16), 18);
  }

  private static Selection jungle(Random random) {
    return new Selection(
        Kind.BASIC, 4 + random.nextInt(7), 0, 17 | (3 << 16), 18 | (3 << 16), true, false, false);
  }

  private static Selection megaJungle() {
    return new Selection(
        Kind.MEGA_JUNGLE, 10, 20, 17 | (3 << 16), 18 | (3 << 16), false, false, false);
  }
}
