package dev.legacyconsole.worldgen;

import static org.junit.Assert.*;
import dev.legacyconsole.worldgen.ps4.Ps4PassiveSpawning.Category;
import java.util.*;
import net.minecraft.entity.passive.*;
import net.minecraft.init.Bootstrap;
import org.junit.*;

public class LegacyPassiveSpawningTest {
  @BeforeClass public static void bootstrap(){Bootstrap.register();}
  @Test public void separateNativeBiomeInstancesKeepSeparateSpawnEntryIdentities() {
    List<LegacyPassiveSpawning.Entry> forest=LegacyPassiveSpawning.entriesForBiome(4,Category.ANIMAL);
    List<LegacyPassiveSpawning.Entry> hills=LegacyPassiveSpawning.entriesForBiome(18,Category.ANIMAL);
    assertEquals(3,forest.size());assertEquals(3,hills.size());
    assertSame(forest,LegacyPassiveSpawning.entriesForBiome(4,Category.ANIMAL));
    assertNotSame(forest.get(0),hills.get(0));
    assertFalse(hills.contains(forest.get(0)));
    assertSame(EntitySheep.class,forest.get(0).type);
    assertSame(EntityWolf.class,LegacyPassiveSpawning.entriesForBiome(4,Category.WOLF).get(0).type);
    assertSame(EntityMooshroom.class,LegacyPassiveSpawning.entriesForBiome(14,Category.MOOSHROOM).get(0).type);
  }
  @Test public void nativeTableIncludesAvailableAnimalsAndOmitsTheUnavailableParrot() {
    List<LegacyPassiveSpawning.Entry> jungle=LegacyPassiveSpawning.entriesForBiome(21,Category.ANIMAL);
    assertEquals(4,jungle.size());
    for(LegacyPassiveSpawning.Entry entry:jungle)assertNotEquals("parrot",entry.source.entity);
    assertSame(EntityChicken.class,jungle.get(3).type);
    assertSame(EntityLlama.class,LegacyPassiveSpawning.entriesForBiome(36,Category.ANIMAL).get(5).type);
    assertTrue(LegacyPassiveSpawning.entriesForBiome(2,Category.CHICKEN).isEmpty());
  }
}
