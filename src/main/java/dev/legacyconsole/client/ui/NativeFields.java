package dev.legacyconsole.client.ui;

import java.lang.reflect.*;

/** Field-type lookup for native GUI models whose names change after reobfuscation. */
final class NativeFields {
  static <T> T first(Object owner, Class<T> type) {
    for (Class<?> c = owner.getClass(); c != null; c = c.getSuperclass())
      for (Field f : c.getDeclaredFields())
        if (!Modifier.isStatic(f.getModifiers()) && type.isAssignableFrom(f.getType()))
          try {
            f.setAccessible(true);
            return type.cast(f.get(owner));
          } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
          }
    throw new IllegalStateException("Missing native field " + type.getName());
  }
}
