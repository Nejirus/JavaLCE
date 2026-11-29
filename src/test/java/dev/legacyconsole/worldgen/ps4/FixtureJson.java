package dev.legacyconsole.worldgen.ps4;

import com.google.gson.*;

/** Gson 2.2 primitive-array compatibility for the independently captured native fixtures. */
final class FixtureJson {
  static <T> void add(java.util.Collection<T> out, T value) {
    out.add(value);
  }

  static void add(JsonArray out, Object value) {
    out.add(
        value instanceof JsonElement
            ? (JsonElement) value
            : value instanceof Number
                ? new JsonPrimitive((Number) value)
                : value instanceof Boolean
                    ? new JsonPrimitive((Boolean) value)
                    : new JsonPrimitive(String.valueOf(value)));
  }
}
