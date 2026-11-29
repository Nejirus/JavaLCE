package dev.legacyconsole.worldgen.ps4;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Original registered biome virtual bindings, not inferred Java biome families. */
public final class Ps4PopulationProfiles {
  public static final class Profile {
    public final int id;

    public int id() {
      return id;
    }

    public final int variant;

    public int variant() {
      return variant;
    }

    public final Ps4BiomeTrees.Biome tree;

    public Ps4BiomeTrees.Biome tree() {
      return tree;
    }

    public final Ps4BiomePlants.Grass grass;

    public Ps4BiomePlants.Grass grass() {
      return grass;
    }

    public final Ps4BiomePlants.Flowers flowers;

    public Ps4BiomePlants.Flowers flowers() {
      return flowers;
    }

    public final Ps4BiomeDecorations.Biome decoration;

    public Ps4BiomeDecorations.Biome decoration() {
      return decoration;
    }

    public final int maximumSnowDepth;

    public int maximumSnowDepth() {
      return maximumSnowDepth;
    }

    public final int top;

    public int top() {
      return top;
    }

    public Profile(
        int id,
        int variant,
        Ps4BiomeTrees.Biome tree,
        Ps4BiomePlants.Grass grass,
        Ps4BiomePlants.Flowers flowers,
        Ps4BiomeDecorations.Biome decoration,
        int maximumSnowDepth,
        int top) {
      this.id = id;
      this.variant = variant;
      this.tree = tree;
      this.grass = grass;
      this.flowers = flowers;
      this.decoration = decoration;
      this.maximumSnowDepth = maximumSnowDepth;
      this.top = top;
    }

    @Override
    public boolean equals(Object value) {
      if (!(value instanceof Profile)) return false;
      Profile other = (Profile) value;
      return java.util.Objects.equals(id, other.id)
          && java.util.Objects.equals(variant, other.variant)
          && java.util.Objects.equals(tree, other.tree)
          && java.util.Objects.equals(grass, other.grass)
          && java.util.Objects.equals(flowers, other.flowers)
          && java.util.Objects.equals(decoration, other.decoration)
          && java.util.Objects.equals(maximumSnowDepth, other.maximumSnowDepth)
          && java.util.Objects.equals(top, other.top);
    }

    @Override
    public int hashCode() {
      return java.util.Objects.hash(
          id, variant, tree, grass, flowers, decoration, maximumSnowDepth, top);
    }
  }

  private static final Map<Integer, Profile> PROFILES = load();

  private Ps4PopulationProfiles() {}

  public static Profile get(int id) {
    return Objects.requireNonNull(PROFILES.get(id), "Unregistered PS4 population biome " + id);
  }

  private static Map<Integer, Profile> load() {
    try (java.io.InputStream in =
        Objects.requireNonNull(
            Ps4PopulationProfiles.class.getResourceAsStream(
                "/assets/legacyconsole/worldgen/ps4/population-profiles.json"))) {
      Map<Integer, Profile> result = new LinkedHashMap<>();
      for (com.google.gson.JsonElement entry :
          new JsonParser()
              .parse(new InputStreamReader(in, StandardCharsets.UTF_8))
              .getAsJsonObject()
              .getAsJsonArray("profiles")) {
        com.google.gson.JsonObject p = entry.getAsJsonObject();
        int id = p.get("id").getAsInt();
        String decoration = p.get("decoration").getAsString();
        result.put(
            id,
            new Profile(
                id,
                p.get("variant").getAsInt(),
                Ps4BiomeTrees.Biome.valueOf(p.get("tree").getAsString()),
                Ps4BiomePlants.Grass.valueOf(p.get("grass").getAsString()),
                Ps4BiomePlants.Flowers.valueOf(p.get("flowers").getAsString()),
                decoration.equals("DEFAULT") ? null : Ps4BiomeDecorations.Biome.valueOf(decoration),
                p.get("maximumSnowDepth").getAsInt(),
                p.get("top").getAsInt()));
      }
      return LegacyCollections.mapCopy(result);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
