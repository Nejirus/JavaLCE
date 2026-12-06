package dev.legacyconsole.worldgen.ps4;

/** PS4 1.95 NetherLevelSource (0x4b5e60/0x4b6c40/0x4b7630), ported from the 1.11.2 kernel. */
public strictfp final class Ps4NetherTerrain {
  private final Ps4PerlinNoise low, high, blend, patch, surface;
  private final int width;

  public Ps4NetherTerrain(long seed, int width) {
    this.width = width;
    Ps4Random random = new Ps4Random(seed);
    low = new Ps4PerlinNoise(random, 16);
    high = new Ps4PerlinNoise(random, 16);
    blend = new Ps4PerlinNoise(random, 8);
    patch = new Ps4PerlinNoise(random, 4);
    surface = new Ps4PerlinNoise(random, 4);
    // These unused density fields still belong to the constructor's random stream.
    new Ps4PerlinNoise(random, 10);
    new Ps4PerlinNoise(random, 16);
  }

  public double[] densities(int cx, int cz) {
    double[] l = low.region(cx * 4, 0, cz * 4, 5, 17, 5, 684.412, 2053.236, 684.412);
    double[] h = high.region(cx * 4, 0, cz * 4, 5, 17, 5, 684.412, 2053.236, 684.412);
    double[] b = blend.region(cx * 4, 0, cz * 4, 5, 17, 5, 8.555150000000001, 34.2206, 8.555150000000001);
    double[] out = new double[425], offsets = new double[17];
    for (int y = 0; y < 17; y++) {
      double v = Math.cos((double) (y * 18.84955596923828f) / 17) * 2;
      int edge = y > 17 / 2 ? 16 - y : y;
      if (edge < 4) {double d = 4 - edge;v += d * d * -10 * d;}
      offsets[y] = v;
    }
    for (int i = 0; i < out.length; i++) {
      double factor = b[i] * .05 + .5;
      double d = factor < 0 ? l[i] / 512 : factor > 1 ? h[i] / 512
          : (h[i] - l[i]) / 512 * factor + l[i] / 512;
      int y = i % 17;
      d -= offsets[y];
      if (y > 13) {double fade = (double) ((y - 13) * .3333333432674408f);d = d * (1 - fade) + fade * -10;}
      out[i] = d;
    }
    return out;
  }

  /** Numeric block IDs, indexed (x*16+z)*128+y. */
  public byte[] baseChunk(int cx, int cz) {
    double[] grid = densities(cx, cz);
    byte[] out = new byte[32768];
    for (int x = 0; x < 4; x++) for (int z = 0; z < 4; z++) for (int y = 0; y < 16; y++) {
      int i = (x * 5 + z) * 17 + y, j = ((x + 1) * 5 + z) * 17 + y;
      double a = grid[i], b = grid[i + 17], c = grid[j], d = grid[j + 17];
      double ay = (grid[i + 1] - a) * .125, by = (grid[i + 18] - b) * .125;
      double cy = (grid[j + 1] - c) * .125, dy = (grid[j + 18] - d) * .125;
      for (int yy = 0; yy < 8; yy++) {
        double aa = a, bb = b, ax = (c - a) * .25, bx = (d - b) * .25;
        int sy = y * 8 + yy;
        for (int xx = 0; xx < 4; xx++) {
          double value = aa, step = (bb - aa) * .25;
          for (int zz = 0; zz < 4; zz++) {
            out[(((x * 4 + xx) * 16 + z * 4 + zz) * 128) + sy] =
                value > 0 ? (byte) 87 : sy < 32 ? (byte) 11 : 0;
            value += step;
          }
          aa += ax;bb += bx;
        }
        a += ay;b += by;c += cy;d += dy;
      }
    }
    return out;
  }

  public void buildSurfaces(int cx, int cz, byte[] out) {
    buildSurfaces(cx,cz,out,false);
  }

  /** Keep the literal kernel for native comparison; runtime columns must use world X/Z consistently. */
  public void buildSurfaces(int cx,int cz,byte[] out,boolean coherentColumns) {
    Ps4Random random = new Ps4Random(cx * 341873128712L + cz * 132897987541L);
    double[] soul = patch.region(cx * 16, cz * 16, 0, 16, 16, 1, .03125, .03125, 1);
    double[] gravel = patch.region(cx * 16, 109, cz * 16, 16, 1, 16, .03125, 1, .03125);
    double[] depth = surface.region(cx * 16, cz * 16, 0, 16, 16, 1, .0625, .0625, .0625);
    int min = -width / 2, max = width / 2 - 1;
    for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
      int noise = coherentColumns ? x * 16 + z : x + z * 16;
      boolean sand = soul[noise] + random.nextDouble() * .2 > 0;
      boolean stone = gravel[noise] + random.nextDouble() * .2 > 0;
      int thickness = (int) (depth[noise] / 3 + 3 + random.nextDouble() * .25);
      int remaining = -1;
      byte top = 87, fill = 87;
      for (int y = 127; y >= 0; y--) {
        int index = (x * 16 + z) * 128 + y;
        boolean wall = false;
        if (cx <= min) wall |= x <= random.nextInt(4) || cx < min;
        if (cz <= min) wall |= z <= random.nextInt(4) || cz < min;
        if (cx >= max) wall |= x + random.nextInt(4) >= 15 || cx > max + 1;
        if (cz >= max) wall |= z + random.nextInt(4) >= 15 || cz > max + 1;
        if (wall) {out[index] = 7;continue;}
        if (y >= 127 - random.nextInt(5) || y <= random.nextInt(5)) {out[index] = 7;continue;}
        if (out[index] == 0) remaining = -1;
        else if (out[index] == 87) {
          if (remaining == -1) {
            if (thickness <= 0) {top = 0;fill = 87;}
            else if (y >= 60 && y <= 65) {
              top = 87;fill = 87;
              if (stone) top = 13;
              if (sand) {
                top = 88;fill = 88;
                if (naturalWart(random)) {int above=(x*16+z)*128+Math.min(127,y+1);if(out[above]!=7)out[above]=115;}
              }
            }
            if (y < 64 && top == 0) top = 11;
            if(out[index]!=7)out[index] = sand || y >= 63 ? top : fill;
            remaining = thickness;
          } else if (remaining > 0) {
            // Preserve the binary's swapped X/Z arguments in this filler call.
            int target=coherentColumns?index:(z*16+x)*128+y;if(out[target]!=7)out[target]=fill;remaining--;
          }
        }
      }
    }
  }

  /** NetherLevelSource::buildSurfaces, PS4 1.95: one draw per eligible surface. */
  public static boolean naturalWart(Ps4Random random) {return random.nextInt(16) == 0;}
}
