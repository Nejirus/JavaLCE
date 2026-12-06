package dev.legacyconsole.joincompat.bootstrap;

import java.lang.reflect.Method;
import java.util.*;
import net.minecraftforge.fml.relauncher.Side;
import org.junit.Test;
import org.objectweb.asm.*;
import static org.junit.Assert.*;

public class JoinTransformerTest implements Opcodes {
    @Test public void acceptsFrontendRepairRelease() throws Exception {
        String dependencies=dev.legacyconsole.joincompat.LegacyJoinCompat.class
            .getAnnotation(net.minecraftforge.fml.common.Mod.class).dependencies();
        String console=java.util.Arrays.stream(dependencies.split(";"))
            .filter(d->d.startsWith("required-after:legacyconsole@")).findFirst().get();
        net.minecraftforge.fml.common.versioning.VersionRange range=
            net.minecraftforge.fml.common.versioning.VersionRange.createFromVersionSpec(console.substring(console.indexOf('@')+1));
        for (String version : Arrays.asList("1.14.3", "1.14.4", "1.14.5", "1.14.6", "1.14.7", "1.15.0", "1.15.1", "1.15.2", "1.15.3", "1.15.4", "1.15.5"))
            assertTrue(version, range.containsVersion(new net.minecraftforge.fml.common.versioning.DefaultArtifactVersion(version)));
        assertFalse(range.containsVersion(new net.minecraftforge.fml.common.versioning.DefaultArtifactVersion("1.17.1")));
        assertTrue(check("1.15.4", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.15.5", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.15.4", Collections.singletonMap("legacyconsole", "1.15.4"), Side.CLIENT));
        assertFalse(check("1.15.4", Collections.singletonMap("legacyconsole", "1.14.1"), Side.CLIENT));
    }

    @Test public void acceptsPlasticMenuReleases() throws Exception {
        assertTrue(check("1.14.0", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.14.1", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.14.1", Collections.singletonMap("legacyconsole", "1.14.1"), Side.CLIENT));
        assertFalse(check("1.14.1", Collections.singletonMap("legacyconsole", "1.14.0"), Side.CLIENT));
    }

    @Test public void villageReleaseSupportsVanillaAndRequiresMatchingConsoleClients() throws Exception {
        assertTrue(check("1.13.7", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.13.7", Collections.singletonMap("legacyconsole", "1.13.7"), Side.CLIENT));
        assertFalse(check("1.13.7", Collections.singletonMap("legacyconsole", "1.13.6"), Side.CLIENT));
        assertFalse(check("1.13.7", Collections.emptyMap(), Side.SERVER));
    }

    @Test public void hudReleaseSupportsMixedClientsAndRequiresExactModMatches() throws Exception {
        assertTrue(check("1.13.6", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.13.6", Collections.singletonMap("forge", "13.20.1.2588"), Side.CLIENT));
        assertTrue(check("1.13.6", Collections.singletonMap("legacyconsole", "1.13.6"), Side.CLIENT));
        assertFalse(check("1.13.6", Collections.singletonMap("legacyconsole", "1.13.5"), Side.CLIENT));
        assertFalse(check("1.13.6", Collections.emptyMap(), Side.SERVER));
    }

    @Test public void structureReleaseSupportsMixedClientsAndRequiresExactModMatches() throws Exception {
        assertTrue(check("1.13.5", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.13.5", Collections.singletonMap("forge", "13.20.1.2588"), Side.CLIENT));
        assertTrue(check("1.13.5", Collections.singletonMap("legacyconsole", "1.13.5"), Side.CLIENT));
        assertFalse(check("1.13.5", Collections.singletonMap("legacyconsole", "1.13.4"), Side.CLIENT));
        assertFalse(check("1.13.5", Collections.emptyMap(), Side.SERVER));
    }

    @Test public void movementReleaseSupportsMixedClientsAndRequiresExactModMatches() throws Exception {
        assertTrue(check("1.13.4", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.13.4", Collections.singletonMap("forge", "13.20.1.2588"), Side.CLIENT));
        assertTrue(check("1.13.4", Collections.singletonMap("legacyconsole", "1.13.4"), Side.CLIENT));
        assertFalse(check("1.13.4", Collections.singletonMap("legacyconsole", "1.13.3"), Side.CLIENT));
        assertFalse(check("1.13.4", Collections.emptyMap(), Side.SERVER));
    }

    @Test public void monsterBedReleaseSupportsMixedClientsAndRequiresExactModMatches() throws Exception {
        assertTrue(check("1.13.3", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.13.3", Collections.singletonMap("forge", "13.20.1.2588"), Side.CLIENT));
        assertTrue(check("1.13.3", Collections.singletonMap("legacyconsole", "1.13.3"), Side.CLIENT));
        assertFalse(check("1.13.3", Collections.singletonMap("legacyconsole", "1.13.2"), Side.CLIENT));
        assertFalse(check("1.13.3", Collections.emptyMap(), Side.SERVER));
    }

    @Test public void daytimeBedReleaseSupportsMixedClientsAndRequiresExactModMatches() throws Exception {
        assertTrue(check("1.13.2", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.13.2", Collections.singletonMap("forge", "13.20.1.2588"), Side.CLIENT));
        assertTrue(check("1.13.2", Collections.singletonMap("legacyconsole", "1.13.2"), Side.CLIENT));
        assertFalse(check("1.13.2", Collections.singletonMap("legacyconsole", "1.13.1"), Side.CLIENT));
        assertFalse(check("1.13.2", Collections.emptyMap(), Side.SERVER));
    }

    @Test public void inputDisplayReleaseRetainsMixedClientAndMatchingChecks() throws Exception {
        assertTrue(check("1.9.6", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.9.6", Collections.singletonMap("legacyconsole", "1.9.6"), Side.CLIENT));
        assertFalse(check("1.9.6", Collections.singletonMap("legacyconsole", "1.9.5"), Side.CLIENT));
        assertFalse(check("1.9.6", Collections.emptyMap(), Side.SERVER));
        assertTrue(check("1.9.6", Collections.singletonMap("legacyconsole", "1.9.6"), Side.SERVER));
        assertTrue(check("1.9.5", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.9.5", Collections.singletonMap("legacyconsole", "1.9.5"), Side.CLIENT));
        assertFalse(check("1.9.5", Collections.singletonMap("legacyconsole", "1.9.4"), Side.CLIENT));
        assertFalse(check("1.9.5", Collections.emptyMap(), Side.SERVER));
        assertTrue(check("1.9.5", Collections.singletonMap("legacyconsole", "1.9.5"), Side.SERVER));
        assertTrue(check("1.9.4", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.9.4", Collections.singletonMap("legacyconsole", "1.9.4"), Side.CLIENT));
        assertFalse(check("1.9.4", Collections.singletonMap("legacyconsole", "1.9.3"), Side.CLIENT));
        assertFalse(check("1.9.4", Collections.emptyMap(), Side.SERVER));
        assertTrue(check("1.9.4", Collections.singletonMap("legacyconsole", "1.9.4"), Side.SERVER));
    }
    @Test public void borderBrightnessReleaseRetainsMixedClientAndMatchingChecks() throws Exception {
        assertTrue(check("1.9.3", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.9.3", Collections.singletonMap("legacyconsole", "1.9.3"), Side.CLIENT));
        assertFalse(check("1.9.3", Collections.singletonMap("legacyconsole", "1.9.2"), Side.CLIENT));
        assertFalse(check("1.9.3", Collections.emptyMap(), Side.SERVER));
        assertTrue(check("1.9.3", Collections.singletonMap("legacyconsole", "1.9.3"), Side.SERVER));
    }
    @Test public void panelLayerReleaseRetainsMixedClientAndMatchingChecks() throws Exception {
        assertTrue(check("1.9.2", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.9.2", Collections.singletonMap("legacyconsole", "1.9.2"), Side.CLIENT));
        assertFalse(check("1.9.2", Collections.singletonMap("legacyconsole", "1.9.1"), Side.CLIENT));
        assertFalse(check("1.9.2", Collections.emptyMap(), Side.SERVER));
        assertTrue(check("1.9.2", Collections.singletonMap("legacyconsole", "1.9.2"), Side.SERVER));
    }
    @Test public void twoColumnPlayReleaseRetainsMixedClientAndMatchingChecks() throws Exception {
        assertTrue(check("1.9.1", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.9.1", Collections.singletonMap("legacyconsole", "1.9.1"), Side.CLIENT));
        assertFalse(check("1.9.1", Collections.singletonMap("legacyconsole", "1.9.0"), Side.CLIENT));
        assertFalse(check("1.9.1", Collections.emptyMap(), Side.SERVER));
        assertTrue(check("1.9.1", Collections.singletonMap("legacyconsole", "1.9.1"), Side.SERVER));
    }
    private byte[] fixture(String version, boolean table) {
        ClassWriter c = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        c.visit(V1_8, ACC_PUBLIC, "dev/legacyconsole/LegacyConsole", null, "java/lang/Object", null);
        c.visitField(ACC_PUBLIC | ACC_STATIC | ACC_FINAL, "VERSION", "Ljava/lang/String;", null, version).visitEnd();
        MethodVisitor m = c.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        m.visitCode(); m.visitVarInsn(ALOAD, 0);
        m.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        m.visitInsn(RETURN); m.visitMaxs(0,0); m.visitEnd();
        m = c.visitMethod(ACC_PUBLIC, "compatible", "(Ljava/util/Map;Lnet/minecraftforge/fml/relauncher/Side;)Z", null, null);
        m.visitCode(); m.visitLdcInsn(version); m.visitVarInsn(ALOAD, 1); m.visitLdcInsn("legacyconsole");
        m.visitMethodInsn(INVOKEINTERFACE, "java/util/Map", "get", "(Ljava/lang/Object;)Ljava/lang/Object;", true);
        m.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "equals", "(Ljava/lang/Object;)Z", false);
        m.visitInsn(IRETURN); m.visitMaxs(0,0); m.visitEnd();
        if (table) {
            m = c.visitMethod(ACC_PUBLIC, "openTable", "(Lnet/minecraftforge/event/entity/player/PlayerInteractEvent$RightClickBlock;)V", null, null);
            m.visitCode(); m.visitInsn(RETURN); m.visitMaxs(0,0); m.visitEnd();
        }
        c.visitEnd(); return c.toByteArray();
    }
    private Class<?> transformed(String version) {
        byte[] bytes = new JoinTransformer().transform("dev.legacyconsole.LegacyConsole", "dev.legacyconsole.LegacyConsole", fixture(version, true));
        return new ClassLoader(getClass().getClassLoader()) {
            Class<?> loadFixture() { return defineClass("dev.legacyconsole.LegacyConsole", bytes, 0, bytes.length); }
        }.loadFixture();
    }
    private boolean check(Map<String,String> mods, Side remoteSide) throws Exception {
        return check("1.6.15", mods, remoteSide);
    }
    private boolean check(String version, Map<String,String> mods, Side remoteSide) throws Exception {
        Class<?> c = transformed(version);
        Method method = c.getMethod("compatible", Map.class, Side.class);
        return (Boolean) method.invoke(c.newInstance(), mods, remoteSide);
    }
    @Test public void vanillaAndForgeClientsWithoutLegacyCanJoin() throws Exception {
        assertTrue(check(Collections.emptyMap(), Side.CLIENT));
        assertTrue(check(Collections.singletonMap("forge", "13.20.1.2588"), Side.CLIENT));
    }
    @Test public void consoleClientsStillRequireTheMatchingVersion() throws Exception {
        assertTrue(check(Collections.singletonMap("legacyconsole", "1.6.15"), Side.CLIENT));
        assertFalse(check(Collections.singletonMap("legacyconsole", "1.6.14"), Side.CLIENT));
        assertFalse(check(Collections.singletonMap("legacyconsole", "1.7.0"), Side.CLIENT));
    }
    @Test public void clientSideServerValidationIsUnchanged() throws Exception {
        assertFalse(check(Collections.emptyMap(), Side.SERVER));
        assertFalse(check(Collections.singletonMap("legacyconsole", "1.6.14"), Side.SERVER));
        assertTrue(check(Collections.singletonMap("legacyconsole", "1.6.15"), Side.SERVER));
    }
    @Test public void newReleaseRetainsMatchingVersionAndMixedClientChecks() throws Exception {
        assertTrue(check("1.7.0", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.7.0", Collections.singletonMap("forge", "13.20.1.2588"), Side.CLIENT));
        assertTrue(check("1.7.0", Collections.singletonMap("legacyconsole", "1.7.0"), Side.CLIENT));
        assertFalse(check("1.7.0", Collections.singletonMap("legacyconsole", "1.6.15"), Side.CLIENT));
        assertFalse(check("1.7.0", Collections.emptyMap(), Side.SERVER));
        assertTrue(check("1.7.0", Collections.singletonMap("legacyconsole", "1.7.0"), Side.SERVER));
    }
    @Test public void glyphReleaseRetainsMatchingVersionAndMixedClientChecks() throws Exception {
        assertTrue(check("1.7.1", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.7.1", Collections.singletonMap("forge", "13.20.1.2588"), Side.CLIENT));
        assertTrue(check("1.7.1", Collections.singletonMap("legacyconsole", "1.7.1"), Side.CLIENT));
        assertFalse(check("1.7.1", Collections.singletonMap("legacyconsole", "1.6.15"), Side.CLIENT));
        assertFalse(check("1.7.1", Collections.emptyMap(), Side.SERVER));
        assertTrue(check("1.7.1", Collections.singletonMap("legacyconsole", "1.7.1"), Side.SERVER));
    }
    @Test public void promptTextReleaseRetainsMatchingVersionAndMixedClientChecks() throws Exception {
        assertTrue(check("1.7.2", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.7.2", Collections.singletonMap("forge", "13.20.1.2588"), Side.CLIENT));
        assertTrue(check("1.7.2", Collections.singletonMap("legacyconsole", "1.7.2"), Side.CLIENT));
        assertFalse(check("1.7.2", Collections.singletonMap("legacyconsole", "1.7.1"), Side.CLIENT));
        assertFalse(check("1.7.2", Collections.emptyMap(), Side.SERVER));
        assertTrue(check("1.7.2", Collections.singletonMap("legacyconsole", "1.7.2"), Side.SERVER));
    }
    @Test public void settingsReleaseRetainsMatchingVersionAndMixedClientChecks() throws Exception {
        assertTrue(check("1.7.3", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.7.3", Collections.singletonMap("forge", "13.20.1.2588"), Side.CLIENT));
        assertTrue(check("1.7.3", Collections.singletonMap("legacyconsole", "1.7.3"), Side.CLIENT));
        assertFalse(check("1.7.3", Collections.singletonMap("legacyconsole", "1.7.2"), Side.CLIENT));
        assertFalse(check("1.7.3", Collections.emptyMap(), Side.SERVER));
        assertTrue(check("1.7.3", Collections.singletonMap("legacyconsole", "1.7.3"), Side.SERVER));
    }
    @Test public void gameplayReleaseRetainsMatchingVersionAndMixedClientChecks() throws Exception {
        assertTrue(check("1.8.0", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.8.0", Collections.singletonMap("forge", "13.20.1.2588"), Side.CLIENT));
        assertTrue(check("1.8.0", Collections.singletonMap("legacyconsole", "1.8.0"), Side.CLIENT));
        assertFalse(check("1.8.0", Collections.singletonMap("legacyconsole", "1.7.2"), Side.CLIENT));
        assertFalse(check("1.8.0", Collections.emptyMap(), Side.SERVER));
        assertTrue(check("1.8.0", Collections.singletonMap("legacyconsole", "1.8.0"), Side.SERVER));
    }
    @Test public void focusSoundReleaseRetainsMatchingVersionAndMixedClientChecks() throws Exception {
        assertTrue(check("1.8.1", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.8.1", Collections.singletonMap("legacyconsole", "1.8.1"), Side.SERVER));
        assertFalse(check("1.8.1", Collections.singletonMap("legacyconsole", "1.8.0"), Side.CLIENT));
        assertFalse(check("1.8.1", Collections.emptyMap(), Side.SERVER));
    }
    @Test public void rampReleaseRetainsMatchingVersionAndMixedClientChecks() throws Exception {
        assertTrue(check("1.8.2", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.8.2", Collections.singletonMap("legacyconsole", "1.8.2"), Side.SERVER));
        assertFalse(check("1.8.2", Collections.singletonMap("legacyconsole", "1.8.1"), Side.CLIENT));
        assertFalse(check("1.8.2", Collections.emptyMap(), Side.SERVER));
    }
    @Test public void pausedMusicReleaseRetainsMatchingVersionAndMixedClientChecks() throws Exception {
        assertTrue(check("1.8.3", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.8.3", Collections.singletonMap("legacyconsole", "1.8.3"), Side.SERVER));
        assertFalse(check("1.8.3", Collections.singletonMap("legacyconsole", "1.8.2"), Side.CLIENT));
        assertFalse(check("1.8.3", Collections.emptyMap(), Side.SERVER));
    }
    @Test public void cursorReleaseRetainsMatchingVersionAndMixedClientChecks() throws Exception {
        assertTrue(check("1.8.4", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.8.4", Collections.singletonMap("legacyconsole", "1.8.4"), Side.SERVER));
        assertFalse(check("1.8.4", Collections.singletonMap("legacyconsole", "1.8.3"), Side.CLIENT));
        assertFalse(check("1.8.4", Collections.emptyMap(), Side.SERVER));
    }
    @Test public void hudAndWorldUiReleaseKeepsMixedClientAndMatchingVersionChecks() throws Exception {
        assertTrue(check("1.9.0", Collections.emptyMap(), Side.CLIENT));
        assertTrue(check("1.9.0", Collections.singletonMap("legacyconsole", "1.9.0"), Side.SERVER));
        assertFalse(check("1.9.0", Collections.singletonMap("legacyconsole", "1.8.4"), Side.CLIENT));
        assertFalse(check("1.9.0", Collections.emptyMap(), Side.SERVER));
    }
    @Test public void unrelatedClassesAreUntouched() {
        byte[] bytes = {1,2,3};
        assertSame(bytes, new JoinTransformer().transform("other.Mod", "other.Mod", bytes));
        assertNull(new JoinTransformer().transform("other.Mod", "other.Mod", null));
    }
    @Test(expected=IllegalStateException.class) public void unsupportedLegacyBuildIsRejected() {
        new JoinTransformer().transform("dev.legacyconsole.LegacyConsole", "dev.legacyconsole.LegacyConsole", fixture("1.6.14", true));
    }
    @Test(expected=IllegalStateException.class) public void missingTargetHandlerIsRejected() {
        new JoinTransformer().transform("dev.legacyconsole.LegacyConsole", "dev.legacyconsole.LegacyConsole", fixture("1.6.15", false));
    }
}
