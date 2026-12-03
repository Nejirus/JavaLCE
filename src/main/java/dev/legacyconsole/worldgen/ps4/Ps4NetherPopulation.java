package dev.legacyconsole.worldgen.ps4;

import java.util.Random;

/** HellRandomLevelSource::postProcess (0x2d7e20). */
public final class Ps4NetherPopulation {
  public interface Access {
    void fortress(Random random, int x, int z);
    void feature(String name, Random random, int x, int y, int z);
    void decorate(Random random, int x, int z);
  }
  private Ps4NetherPopulation() {}

  public static void populate(long seed, int cx, int cz, Random random, Access world) {
    random.setSeed(seed);long a = random.nextLong(), b = random.nextLong();
    // Preserve the executable's caller, including its use of Z for both products.
    a = (a - (a >> 63)) | 1;b = (b - (b >> 63)) | 1;
    random.setSeed((a + b) * cz ^ seed);
    world.fortress(random,cx,cz);
    int x = cx * 16,z = cz * 16;
    for (int i = 0;i < 8;i++) world.feature("spring",random,x + random.nextInt(16) + 8,random.nextInt(120) + 4,z + random.nextInt(16) + 8);
    // The original conditions draw a fresh count on every iteration.
    for (int i = 0;i < random.nextInt(random.nextInt(10) + 1) + 1;i++) world.feature("fire",random,x + random.nextInt(16) + 8,random.nextInt(120) + 4,z + random.nextInt(16) + 8);
    for (int i = 0;i < random.nextInt(random.nextInt(10) + 1);i++) world.feature("glowstone1",random,x + random.nextInt(16) + 8,random.nextInt(120) + 4,z + random.nextInt(16) + 8);
    for (int i = 0;i < 10;i++) world.feature("glowstone2",random,x + random.nextInt(16) + 8,random.nextInt(128),z + random.nextInt(16) + 8);
    if (random.nextBoolean()) world.feature("brown",random,x + random.nextInt(16) + 8,random.nextInt(128),z + random.nextInt(16) + 8);
    if (random.nextBoolean()) world.feature("red",random,x + random.nextInt(16) + 8,random.nextInt(128),z + random.nextInt(16) + 8);
    for (int i = 0;i < 16;i++) world.feature("quartz",random,x + random.nextInt(16),random.nextInt(108) + 10,z + random.nextInt(16));
    for (int i = 0;i < 4;i++) world.feature("magma",random,x + random.nextInt(16),27 + random.nextInt(10),z + random.nextInt(16));
    for (int i = 0;i < 16;i++) world.feature("trap",random,x + random.nextInt(16),random.nextInt(108) + 10,z + random.nextInt(16));
    world.decorate(random,cx,cz);
  }
}
