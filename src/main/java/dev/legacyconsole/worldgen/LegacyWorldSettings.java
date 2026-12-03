package dev.legacyconsole.worldgen;

import com.google.gson.*;
import java.util.Locale;

/** Versioned generator options are stored in level.dat, including on dedicated servers. */
public final class LegacyWorldSettings {
  public static final int VERSION = 1;
  public final Ps4WorldSize size;
  public final Ps4BiomeScale scale;

  public LegacyWorldSettings(Ps4WorldSize size, Ps4BiomeScale scale) {
    this.size = size;
    this.scale = scale;
  }

  public static LegacyWorldSettings defaults() {
    return new LegacyWorldSettings(Ps4WorldSize.LARGE, Ps4BiomeScale.SMALL);
  }

  /** 1.11's secondary-dimension wrapper does not delegate getGeneratorOptions. */
  public static LegacyWorldSettings forWorld(net.minecraft.world.World world) {
    net.minecraft.world.storage.WorldInfo info = world.getWorldInfo();
    while (info instanceof net.minecraft.world.storage.DerivedWorldInfo)
      info = net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
          net.minecraft.world.storage.DerivedWorldInfo.class,
          (net.minecraft.world.storage.DerivedWorldInfo) info, "delegate", "field_76115_a");
    return parse(info.getGeneratorOptions());
  }

  public String toJson() {
    JsonObject json = new JsonObject();
    json.addProperty("legacyVersion", VERSION);
    json.addProperty("worldSize", size.name().toLowerCase(Locale.ROOT));
    json.addProperty("biomeScale", scale.name().toLowerCase(Locale.ROOT));
    return json.toString();
  }

  public static LegacyWorldSettings parse(String text) {
    if (text == null || text.trim().isEmpty()) return defaults();
    try {
      JsonObject json = new JsonParser().parse(text).getAsJsonObject();
      if (json.has("legacyVersion") && json.get("legacyVersion").getAsInt() != VERSION)
        throw new IllegalArgumentException("Unsupported Legacy generator version");
      Ps4WorldSize size =
          json.has("worldSize")
              ? Ps4WorldSize.valueOf(json.get("worldSize").getAsString().toUpperCase(Locale.ROOT))
              : Ps4WorldSize.LARGE;
      Ps4BiomeScale scale =
          json.has("biomeScale")
              ? Ps4BiomeScale.valueOf(json.get("biomeScale").getAsString().toUpperCase(Locale.ROOT))
              : Ps4BiomeScale.SMALL;
      return new LegacyWorldSettings(size, scale);
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("Invalid Legacy generator options: " + text, e);
    }
  }

  public static long explicitSeed(String text) {
    try {
      return Long.parseLong(text);
    } catch (NumberFormatException e) {
      return text.hashCode();
    }
  }
}
