package dev.legacyconsole.client;

import dev.legacyconsole.LegacyConsole;
import java.io.*;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.*;

/** Optional LCE Look bridge: the console display curve runs once, after world and UI. */
public final class ConsoleDisplayGamma {
  private static final String MACRO = "#define MC_LEGACY_CONSOLE_DISPLAY_GAMMA 1\n";
  private static Method getPack, getOption, getResource, optionValue;
  private static boolean searched, available, supported, failed;
  private static Object pack, delegatedPack;
  private static int program, texture, textureWidth, textureHeight, exponentUniform, imageUniform;

  private ConsoleDisplayGamma() {}

  private static boolean selected() {
    try {
      if (!searched) {
        searched = true;
        Class<?> shaders =
            Class.forName(
                "net.optifine.shaders.Shaders", false, ConsoleDisplayGamma.class.getClassLoader());
        getPack = shaders.getMethod("getShaderPack");
        getOption = shaders.getMethod("getShaderOption", String.class);
        getResource = shaders.getMethod("getShaderPackResourceStream", String.class);
        optionValue =
            Class.forName(
                    "net.optifine.shaders.config.ShaderOption",
                    false,
                    ConsoleDisplayGamma.class.getClassLoader())
                .getMethod("getValue");
        available = true;
      }
      if (!available) return false;
      Object current = getPack.invoke(null);
      if (current != pack) {
        pack = current;
        delegatedPack = null;
        supported = false;
        if (current != null)
          try (InputStream stream =
              (InputStream) getResource.invoke(null, "/shaders/legacyconsole.properties")) {
            if (stream != null) {
              Properties properties = new Properties();
              properties.load(stream);
              supported = "1".equals(properties.getProperty("displayGamma"));
            }
          }
      }
      return supported;
    } catch (ReflectiveOperationException | IOException | LinkageError absent) {
      return false;
    }
  }

  /** Added to G5's fixed macros only for a pack that explicitly supports this bridge. */
  public static String shaderHeader(String original) {
    if (selected() && ready()) {
      delegatedPack = pack;
      return original.contains("#define MC_LEGACY_CONSOLE_DISPLAY_GAMMA ")
          ? original
          : original + MACRO;
    }
    return original;
  }

  private static String source(String name) throws IOException {
    try (InputStream stream =
        ConsoleDisplayGamma.class.getResourceAsStream("/assets/legacyconsole/shaders/" + name)) {
      if (stream == null) throw new IOException("Missing display gamma program");
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      byte[] buffer = new byte[4096];
      int count;
      while ((count = stream.read(buffer)) != -1) out.write(buffer, 0, count);
      return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
  }

  private static int compile(int type, String source) {
    int shader = GL20.glCreateShader(type);
    GL20.glShaderSource(shader, source);
    GL20.glCompileShader(shader);
    if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == 0) {
      String message = GL20.glGetShaderInfoLog(shader, 4096);
      GL20.glDeleteShader(shader);
      throw new IllegalStateException(message);
    }
    return shader;
  }

  private static boolean ready() {
    if (program != 0) return true;
    if (failed) return false;
    try {
      if (!GLContext.getCapabilities().OpenGL20) return false;
    } catch (IllegalStateException noContext) {
      return false;
    }
    int vertex = 0, fragment = 0, linked = 0;
    try {
      vertex = compile(GL20.GL_VERTEX_SHADER, source("display_gamma.vsh"));
      fragment = compile(GL20.GL_FRAGMENT_SHADER, source("display_gamma.fsh"));
      linked = GL20.glCreateProgram();
      GL20.glAttachShader(linked, vertex);
      GL20.glAttachShader(linked, fragment);
      GL20.glLinkProgram(linked);
      if (GL20.glGetProgrami(linked, GL20.GL_LINK_STATUS) == 0)
        throw new IllegalStateException(GL20.glGetProgramInfoLog(linked, 4096));
      program = linked;
      linked = 0;
      exponentUniform = GL20.glGetUniformLocation(program, "exponent");
      imageUniform = GL20.glGetUniformLocation(program, "image");
      return true;
    } catch (IOException | RuntimeException error) {
      failed = true;
      LegacyConsole.log.warn(
          "LCE display gamma bridge unavailable; retaining shaderpack output", error);
      return false;
    } finally {
      if (vertex != 0) GL20.glDeleteShader(vertex);
      if (fragment != 0) GL20.glDeleteShader(fragment);
      if (linked != 0) GL20.glDeleteProgram(linked);
    }
  }

  /** OptiFine owns/saves the single Gamma option; no second setting is introduced. */
  public static int percent() {
    try {
      if (!selected()) return -1;
      Object option = getOption.invoke(null, "LCE_GAMMA");
      return option == null
          ? 50
          : Math.max(0, Math.min(100, Integer.parseInt((String) optionValue.invoke(option))));
    } catch (ReflectiveOperationException | NumberFormatException absent) {
      return 50;
    }
  }

  public static void present() {
    present(dev.legacyconsole.client.loading.ConsoleLoading.isLoadingScreen());
  }

  /** Loading panoramas have not passed through the world's shader final program. */
  public static void presentLoading() {
    present(true);
  }

  private static void present(boolean rawLoadingUi) {
    Minecraft mc = Minecraft.getMinecraft();
    int percent = percent();
    if (percent < 0 || !ready() || mc.displayWidth <= 0 || mc.displayHeight <= 0) return;
    // In a world, never add another curve unless the pack delegated its own final curve.
    if (mc.world != null && delegatedPack != pack && !rawLoadingUi) return;
    int width = mc.displayWidth, height = mc.displayHeight;
    int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
    GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
    try {
      GL13.glActiveTexture(GL13.GL_TEXTURE0);
      if (texture == 0) texture = GL11.glGenTextures();
      GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
      if (width != textureWidth || height != textureHeight) {
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexImage2D(
            GL11.GL_TEXTURE_2D,
            0,
            GL11.GL_RGBA8,
            width,
            height,
            0,
            GL11.GL_RGBA,
            GL11.GL_UNSIGNED_BYTE,
            (ByteBuffer) null);
        textureWidth = width;
        textureHeight = height;
      }
      GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
      GL11.glViewport(0, 0, width, height);
      GL11.glDisable(GL11.GL_BLEND);
      GL11.glDisable(GL11.GL_ALPHA_TEST);
      GL11.glDisable(GL11.GL_DEPTH_TEST);
      GL11.glDisable(GL11.GL_SCISSOR_TEST);
      GL11.glDisable(GL11.GL_STENCIL_TEST);
      GL11.glDisable(GL11.GL_CULL_FACE);
      GL11.glDisable(GL11.GL_FOG);
      GL11.glColorMask(true, true, true, true);
      GL11.glDepthMask(false);
      GL20.glUseProgram(program);
      GL20.glUniform1i(imageUniform, 0);
      GL20.glUniform1f(exponentUniform, LceGamma.exponent(percent));
      GL11.glBegin(GL11.GL_QUADS);
      GL11.glTexCoord2f(0, 0);
      GL11.glVertex2f(-1, -1);
      GL11.glTexCoord2f(1, 0);
      GL11.glVertex2f(1, -1);
      GL11.glTexCoord2f(1, 1);
      GL11.glVertex2f(1, 1);
      GL11.glTexCoord2f(0, 1);
      GL11.glVertex2f(-1, 1);
      GL11.glEnd();
    } finally {
      GL20.glUseProgram(previousProgram);
      GL11.glPopAttrib();
    }
  }
}
