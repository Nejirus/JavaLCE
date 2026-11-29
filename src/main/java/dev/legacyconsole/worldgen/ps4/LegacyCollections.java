package dev.legacyconsole.worldgen.ps4;

import java.util.*;

/** Java 8 immutable collection factories for the translated kernels. */
public final class LegacyCollections {
  private LegacyCollections() {}

  @SafeVarargs
  public static <T> List<T> list(T... values) {
    return Collections.unmodifiableList(Arrays.asList(values.clone()));
  }

  @SafeVarargs
  public static <T> Set<T> set(T... values) {
    return Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(values)));
  }

  public static <T> List<T> listCopy(Collection<T> values) {
    return Collections.unmodifiableList(new ArrayList<>(values));
  }

  public static <T> Set<T> setCopy(Collection<T> values) {
    return Collections.unmodifiableSet(new LinkedHashSet<>(values));
  }

  public static <K, V> Map<K, V> mapCopy(Map<K, V> values) {
    return Collections.unmodifiableMap(new LinkedHashMap<>(values));
  }

  @SuppressWarnings("unchecked")
  public static <K, V> Map<K, V> map(Object... values) {
    Map<K, V> result = new LinkedHashMap<>();
    for (int i = 0; i < values.length; i += 2) result.put((K) values[i], (V) values[i + 1]);
    return Collections.unmodifiableMap(result);
  }
}
