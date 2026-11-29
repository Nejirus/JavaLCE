package dev.legacyconsole.client.ui;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** Auditable data recovered from the pinned mcps4155 executable. */
final class Ps4CatalogData {
  static final JsonObject DATA;

  static {
    try (Reader input =
        new InputStreamReader(
            Ps4CatalogData.class.getResourceAsStream("/assets/legacyconsole/ps4_155_catalog.json"),
            StandardCharsets.UTF_8)) {
      DATA = new JsonParser().parse(input).getAsJsonObject();
    } catch (IOException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private Ps4CatalogData() {}
}
