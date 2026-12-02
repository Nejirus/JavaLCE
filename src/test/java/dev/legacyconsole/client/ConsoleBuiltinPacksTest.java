package dev.legacyconsole.client;

import static org.junit.Assert.*;

import java.io.*;
import java.nio.file.*;
import org.junit.Test;

public class ConsoleBuiltinPacksTest {
  @Test
  public void installationPreservesAnExistingPackAndLeavesNoTemporaryFiles() throws Exception {
    Path directory = Files.createTempDirectory("legacy-plastic-test");
    Path pack = directory.resolve(ConsoleBuiltinPacks.PLASTIC_FILE);
    try {
      assertTrue(
          ConsoleBuiltinPacks.unpack(directory, new ByteArrayInputStream(new byte[] {1, 2, 3})));
      assertFalse(
          ConsoleBuiltinPacks.unpack(directory, new ByteArrayInputStream(new byte[] {4, 5})));
      assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(pack));
      try (java.util.stream.Stream<Path> entries = Files.list(directory)) {
        assertEquals(1, entries.count());
      }
    } finally {
      Files.deleteIfExists(pack);
      Files.deleteIfExists(directory);
    }
  }

  @Test
  public void failedCopyDoesNotPublishAPartialPack() throws Exception {
    Path directory = Files.createTempDirectory("legacy-plastic-failure");
    try {
      try {
        ConsoleBuiltinPacks.unpack(
            directory,
            new InputStream() {
              public int read() throws IOException {
                throw new IOException("Test interrupted copy");
              }
            });
        fail("Copy should fail");
      } catch (IOException expected) {
      }
      try (java.util.stream.Stream<Path> entries = Files.list(directory)) {
        assertEquals(0, entries.count());
      }
    } finally {
      Files.deleteIfExists(directory);
    }
  }
}
