package dev.legacyconsole.worldgen;
import dev.legacyconsole.worldgen.ps4.*;import dev.legacyconsole.worldgen.ps4.Ps4PassiveSpawning.Category;
import net.minecraft.core.*;import net.minecraft.world.entity.*;import org.junit.*;import static org.junit.Assert.*;
public class LegacyPassiveSpawningTest {
 @BeforeClass public static void boot(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();}
 @Test public void nativeProfilesRetainPandasTurtlesFishAndSeparateSquid(){
  assertTrue(Ps4PassiveSpawnLists.forBiome(40,Category.ANIMAL).stream().anyMatch(e->e.entity().equals("panda")));
  assertTrue(Ps4PassiveSpawnLists.forBiome(16,Category.ANIMAL).stream().anyMatch(e->e.entity().equals("turtle")));
  assertTrue(Ps4PassiveSpawnLists.forBiome(0,Category.SQUID).stream().anyMatch(e->e.entity().equals("squid")));
  assertTrue(Ps4PassiveSpawnLists.forBiome(0,Category.WATER).stream().anyMatch(e->e.entity().equals("cod")));
 }
 @Test public void modernMobSpawningIsRetained(){
  assertFalse(LegacyPassiveSpawning.handles(MobCategory.MONSTER));assertFalse(LegacyPassiveSpawning.handles(EntityType.AXOLOTL.getCategory()));assertFalse(LegacyPassiveSpawning.handles(EntityType.GLOW_SQUID.getCategory()));
  var registry=RegistryAccess.builtin().registryOrThrow(Registry.BIOME_REGISTRY);var generator=new LegacyChunkGenerator(registry,0,Ps4WorldSize.LARGE,true,Ps4BiomeScale.LARGE);
  assertTrue(LegacyPassiveSpawning.biomeEntries(generator,3,Category.ANIMAL).stream().anyMatch(e->e.type()==EntityType.GOAT));
  assertTrue(LegacyPassiveSpawning.biomeEntries(generator,5,Category.ANIMAL).stream().anyMatch(e->e.type()==EntityType.FOX));
 }
}
