package dev.legacyconsole.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryLookupCodec;
import net.minecraft.world.level.biome.*;

/** Adaptation for the five post-console Nether biomes. Large is Java's unchanged noise scale. */
public final class LegacyNetherBiomeSource extends BiomeSource {
 public static final Codec<LegacyNetherBiomeSource> CODEC=RecordCodecBuilder.<LegacyNetherBiomeSource>create(i->i.group(
  RegistryLookupCodec.<Biome>create(Registry.BIOME_REGISTRY).forGetter(s->s.registry),
  Codec.LONG.fieldOf("seed").forGetter(s->s.seed),
  Ps4BiomeScale.CODEC.fieldOf("biome_scale").forGetter(s->s.scale)
 ).apply(i,LegacyNetherBiomeSource::new)).stable();
 private final Registry<Biome> registry;private final long seed;private final Ps4BiomeScale scale;
 private final BiomeSource delegate;
 public LegacyNetherBiomeSource(Registry<Biome> registry,long seed,Ps4BiomeScale scale){
  this(registry,seed,scale,MultiNoiseBiomeSource.Preset.NETHER.biomeSource(registry,seed));
 }
 private LegacyNetherBiomeSource(Registry<Biome> registry,long seed,Ps4BiomeScale scale,BiomeSource delegate){
  super(delegate.possibleBiomes());this.registry=registry;this.seed=seed;this.scale=scale;this.delegate=delegate;
 }
 public int multiplier(){return 1<<(2-scale.ordinal());}
 public Ps4BiomeScale scale(){return scale;}
 public Registry<Biome> registry(){return registry;}
 @Override public Biome getNoiseBiome(int x,int y,int z){return delegate.getNoiseBiome(x*multiplier(),y,z*multiplier());}
 @Override public LegacyNetherBiomeSource withSeed(long value){return new LegacyNetherBiomeSource(registry,value,scale);}
 @Override protected Codec<? extends BiomeSource> codec(){return CODEC;}
}
