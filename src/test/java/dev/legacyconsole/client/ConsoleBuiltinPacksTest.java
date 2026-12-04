package dev.legacyconsole.client;
import static org.junit.Assert.*;
import java.io.*;import java.nio.file.*;import java.util.*;
import org.junit.Test;
public class ConsoleBuiltinPacksTest {
 @Test public void officialSelectionsUpgradeWithoutLosingOverlayPriority() {
  String old="file/LegacyConsole-Plastic-1.17.1-v1.zip",current="file/"+ConsoleBuiltinPacks.filename("Plastic");
  assertEquals(List.of("mod:forge",current,"file/overlay.zip"),ConsoleBuiltinPacks.upgradeSelection(List.of("mod:forge",old,"file/overlay.zip"),Set.of(old)));
  assertEquals(List.of("file/overlay.zip",current),ConsoleBuiltinPacks.upgradeSelection(List.of(old,"file/overlay.zip",current),Set.of(old)));
  String v2=old.replace("v1","v2");assertEquals(List.of(current,"file/overlay.zip"),ConsoleBuiltinPacks.upgradeSelection(List.of(v2,"file/overlay.zip"),Set.of(v2)));
  assertEquals(List.of(old,"file/overlay.zip"),ConsoleBuiltinPacks.upgradeSelection(List.of(old,"file/overlay.zip"),Set.of()));
 }
 @Test public void packInstallationPreservesUserChangesAndChecksOriginalHash()throws Exception {
  Path dir=Files.createTempDirectory("legacy-pack-upgrade-");
  try {
   Path custom=dir.resolve("custom.zip");Files.writeString(custom,"user changes");
   assertFalse(ConsoleBuiltinPacks.unpack(dir,"custom.zip",new ByteArrayInputStream(new byte[]{1,2})));
   assertEquals("user changes",Files.readString(custom));assertFalse(ConsoleBuiltinPacks.matches(custom,"0".repeat(64)));
   assertTrue(ConsoleBuiltinPacks.unpack(dir,"new.zip",new ByteArrayInputStream("abc".getBytes())));
   assertTrue(ConsoleBuiltinPacks.matches(dir.resolve("new.zip"),"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"));
  }finally{try(var files=Files.list(dir)){for(Path p:files.toList())Files.delete(p);}Files.delete(dir);}
 }
}
