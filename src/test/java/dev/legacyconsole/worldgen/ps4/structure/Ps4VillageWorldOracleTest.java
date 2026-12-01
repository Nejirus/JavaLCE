package dev.legacyconsole.worldgen.ps4.structure;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.legacyconsole.worldgen.LegacyChunkGenerator;
import dev.legacyconsole.worldgen.Ps4BiomeScale;
import dev.legacyconsole.worldgen.Ps4WorldSize;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class Ps4VillageWorldOracleTest {
    @BeforeClass public static void bootstrap() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        Ps4PieceTypes.initialize();
    }

    private static LegacyChunkGenerator generator(JsonObject profile) {
        int width = profile.get("worldChunks").getAsInt() * 16;
        Ps4WorldSize size = Arrays.stream(Ps4WorldSize.values()).filter(s -> s.blocks == width).findFirst().orElseThrow();
        return new LegacyChunkGenerator(RegistryAccess.builtin().registryOrThrow(Registry.BIOME_REGISTRY),
                profile.get("seed").getAsLong(), size, true, Ps4BiomeScale.values()[profile.get("biomeScale").getAsInt()]);
    }

    private static ChunkPos coordinates(JsonArray pair) {
        return new ChunkPos(pair.get(0).getAsInt(), pair.get(1).getAsInt());
    }

    private static Set<ChunkPos> locations(JsonArray pairs) {
        Set<ChunkPos> result = new HashSet<>();
        for (JsonElement pair : pairs) assertTrue(result.add(coordinates(pair.getAsJsonArray())));
        return result;
    }

    @Test public void everyPlayableChunkAgreesWithOriginalGridEligibilityAndSavedStarts() throws Exception {
        for (JsonElement entry : Ps4VillageGraphOracleTest.cases("ps4-village-world-vectors.json")) {
            JsonObject profile = entry.getAsJsonObject();
            var generator = generator(profile);
            var placement = new Ps4StructurePlacement(generator);
            int chunks = profile.get("worldChunks").getAsInt(), half = chunks / 2;
            int spacing = Ps4StructurePlacement.villageSpacing(chunks);
            Set<ChunkPos> grid = locations(profile.getAsJsonArray("grid"));
            Set<ChunkPos> eligible = locations(profile.getAsJsonArray("eligible"));
            Set<ChunkPos> starts = locations(profile.getAsJsonArray("starts"));
            var kind = Ps4Structures.Kind.VILLAGE;
            for (int x = -half; x < half; x++) {
                for (int z = -half; z < half; z++) {
                    ChunkPos pos = new ChunkPos(x,z);
                    String context = generator.seed() + " " + chunks + " " + generator.scale() + " " + pos;
                    assertEquals(context, grid.contains(pos), pos.equals(placement.grid(x,z,spacing,7,10387312)));
                    assertEquals(context, eligible.contains(pos), generator.ps4Structures().eligible(kind,x,z));
                    assertEquals(context, starts.contains(pos), generator.ps4Structures().plan(kind,x,z).isValid());
                }
            }
        }
    }

    @Test public void previewSamplesMatchBothNativeHeightFunctionsAcrossEntireChunks() throws Exception {
        for (JsonElement entry : Ps4VillageGraphOracleTest.cases("ps4-structure-preview-vectors.json")) {
            JsonObject profile = entry.getAsJsonObject();
            var generator = generator(profile);
            for (JsonElement test : profile.getAsJsonArray("heights")) {
                JsonObject data = test.getAsJsonObject();
                ChunkPos chunk = coordinates(data.getAsJsonArray("chunk"));
                for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
                    int x = chunk.getMinBlockX()+dx, z = chunk.getMinBlockZ()+dz, index = dx*16+dz;
                    String context = generator.seed() + " " + generator.size() + " " + x + "," + z;
                    assertEquals(context, data.getAsJsonArray("solid").get(index).getAsInt(),
                            generator.structurePreviewHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG));
                    assertEquals(context, data.getAsJsonArray("surface").get(index).getAsInt(),
                            generator.structurePreviewHeight(x,z,Heightmap.Types.WORLD_SURFACE_WG));
                }
            }
        }
    }
}
