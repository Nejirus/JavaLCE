package dev.legacyconsole.client;

import static org.junit.Assert.*;

import java.io.*;
import java.nio.file.*;
import org.junit.Test;

public class ConsoleBuiltinPacksTest {
  @Test public void upgradesKeepPackFamiliesAndStackOrderAndPreserveCustomCopies() {
    assertEquals(java.util.Collections.singleton(ConsoleBuiltinPacks.PLASTIC_FILE),
        ConsoleBuiltinPacks.replacementSelection(java.util.Collections.singletonList(
          "LegacyConsole-Plastic-1.11.2-v1.zip"),
          java.util.Collections.singleton("LegacyConsole-Plastic-1.11.2-v1.zip")));
    java.util.List<String> selected=java.util.Arrays.asList("Base.zip",
        "LegacyConsole-LittleBigPlanet-1.11.2-v2.zip","LegacyConsole-Festive-1.11.2-v1.zip",
        "LegacyConsole-Halloween2015-1.11.2-v1.zip","Overlay.zip");
    assertEquals(java.util.Arrays.asList("Base.zip",ConsoleBuiltinPacks.LITTLEBIGPLANET_FILE,
        "LegacyConsole-Festive-1.11.2-v1.zip",ConsoleBuiltinPacks.HALLOWEEN_FILE,"Overlay.zip"),
        new java.util.ArrayList<>(ConsoleBuiltinPacks.replacementSelection(selected,
            new java.util.HashSet<>(java.util.Arrays.asList(selected.get(1),selected.get(3))))));
    assertEquals(java.util.Collections.singleton(ConsoleBuiltinPacks.CANDY_FILE),
        ConsoleBuiltinPacks.replacementSelection(java.util.Arrays.asList(
          "LegacyConsole-Candy-1.11.2-v1.zip",ConsoleBuiltinPacks.CANDY_FILE),
          java.util.Collections.singleton("LegacyConsole-Candy-1.11.2-v1.zip")));
  }
  @Test public void everyConsolePackInstallsWithoutOverwritingACustomizedCopy() throws Exception {
    Path directory=Files.createTempDirectory("legacy-pack-catalog");
    try {
      assertEquals(5,ConsoleBuiltinPacks.files().size());
      for(String file:ConsoleBuiltinPacks.files()) {
        assertTrue(ConsoleBuiltinPacks.unpack(directory,file,new ByteArrayInputStream(new byte[]{1,2,3})));
        assertFalse(ConsoleBuiltinPacks.unpack(directory,file,new ByteArrayInputStream(new byte[]{4,5})));
        assertArrayEquals(new byte[]{1,2,3},Files.readAllBytes(directory.resolve(file)));
      }
      try(java.util.stream.Stream<Path> files=Files.list(directory)) {assertEquals(5,files.count());}
    } finally {
      for(String file:ConsoleBuiltinPacks.files())Files.deleteIfExists(directory.resolve(file));
      Files.deleteIfExists(directory);
    }
  }
  @Test public void lostStartupMigrationRestoresTheSavedPackStackInOrder() throws Exception {
    Path directory=Files.createTempDirectory("legacy-plastic-recovery");
    try {
      java.util.List<String> saved=java.util.Arrays.asList("Base.zip","LegacyConsole-Plastic-1.11.2-v4.zip","Overlay.zip");
      assertEquals(saved,ConsoleBuiltinPacks.restoreMissingSelection(directory,
          java.util.Arrays.asList("Base.zip","Overlay.zip"),saved));
    } finally {Files.deleteIfExists(directory);}
  }
  @Test public void defaultAndExistingCustomizedFilesDoNotTriggerRecovery() throws Exception {
    Path directory=Files.createTempDirectory("legacy-plastic-custom");
    try {
      assertTrue(ConsoleBuiltinPacks.restoreMissingSelection(directory,
          java.util.Collections.emptyList(),java.util.Collections.emptyList()).isEmpty());
      Path custom=directory.resolve("LegacyConsole-Plastic-1.11.2-v4.zip");Files.write(custom,new byte[]{1});
      assertTrue(ConsoleBuiltinPacks.restoreMissingSelection(directory,
          java.util.Collections.emptyList(),java.util.Collections.singletonList(custom.getFileName().toString())).isEmpty());
      Files.delete(custom);
    } finally {Files.deleteIfExists(directory);}
  }
  @Test public void savedSelectionReadsTheNativeOptionsJsonArray() throws Exception {
    Path options=Files.createTempFile("legacy-pack-options-", ".txt");
    try {
      Files.write(options,"version:922\nresourcePacks:[\"Base.zip\",\"Plastic \\u2603.zip\"]\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));
      assertEquals(java.util.Arrays.asList("Base.zip","Plastic \u2603.zip"),ConsoleBuiltinPacks.readSavedSelection(options));
    } finally {Files.deleteIfExists(options);}
  }
  @Test public void obsoleteOriginalBundleIsRemoved() throws Exception {
    Path file=Files.createTempFile("legacy-plastic-old-", ".zip");
    try {
      Files.write(file,"original bundle".getBytes(java.nio.charset.StandardCharsets.UTF_8));
      assertTrue(ConsoleBuiltinPacks.removeOriginalBundle(file,"f7e9a4ae3bc8ca0ca5b4d6b737f3377380a1230924827a8997e543800c8d1f03"));
      assertFalse(Files.exists(file));
    } finally {Files.deleteIfExists(file);}
  }

  @Test public void obsoleteFilenameWithCustomContentsIsPreserved() throws Exception {
    Path file=Files.createTempFile("legacy-plastic-custom-", ".zip");
    try {
      byte[] custom="custom texture edits".getBytes(java.nio.charset.StandardCharsets.UTF_8);
      Files.write(file,custom);
      assertFalse(ConsoleBuiltinPacks.removeOriginalBundle(file,"f7e9a4ae3bc8ca0ca5b4d6b737f3377380a1230924827a8997e543800c8d1f03"));
      assertArrayEquals(custom,Files.readAllBytes(file));
    } finally {Files.deleteIfExists(file);}
  }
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
