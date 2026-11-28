package dev.legacyconsole.client.ui;

import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** Optional adapter. OptiFine remains a separate mod and owns all graphics/shader behavior. */
public final class OptifineMenus {
  private static final String PREFIX = "net.optifine.";
  private static final Map<GuiScreen, WeakReference<ConsoleOptifineScreen>> SCREENS =
      new WeakHashMap<>();
  private static final Method ACTION =
      ReflectionHelper.findMethod(
          GuiScreen.class, "actionPerformed", "func_146284_a", GuiButton.class);
  private static final Method PACK_CLICK =
      ReflectionHelper.findMethod(
          GuiSlot.class,
          "elementClicked",
          "func_148144_a",
          int.class,
          boolean.class,
          int.class,
          int.class);

  private OptifineMenus() {}

  public static boolean available() {
    try {
      Class.forName(
          PREFIX + "gui.GuiDetailSettingsOF", false, OptifineMenus.class.getClassLoader());
      return true;
    } catch (ClassNotFoundException | LinkageError absent) {
      return false;
    }
  }

  public static GuiScreen video(GuiScreen parent) {
    return new GuiVideoSettings(parent, Minecraft.getMinecraft().gameSettings);
  }

  public static boolean handles(GuiScreen screen, GuiScreen current) {
    String name = screen.getClass().getName();
    return (screen.getClass() == GuiVideoSettings.class && available())
        || name.equals(PREFIX + "gui.GuiDetailSettingsOF")
        || name.equals(PREFIX + "gui.GuiAnimationSettingsOF")
        || name.equals(PREFIX + "gui.GuiQualitySettingsOF")
        || name.equals(PREFIX + "gui.GuiPerformanceSettingsOF")
        || name.equals(PREFIX + "gui.GuiOtherSettingsOF")
        || name.equals(PREFIX + "shaders.gui.GuiShaders")
        || name.equals(PREFIX + "shaders.gui.GuiShaderOptions")
        || (current instanceof ConsoleOptifineScreen
            && (screen instanceof GuiYesNo || name.equals(PREFIX + "gui.GuiMessage")));
  }

  public static GuiScreen wrap(GuiScreen nativeScreen, GuiScreen previous) {
    WeakReference<ConsoleOptifineScreen> ref = SCREENS.get(nativeScreen);
    ConsoleOptifineScreen result = ref == null ? null : ref.get();
    if (result == null) {
      result = new ConsoleOptifineScreen(nativeScreen, previous);
      SCREENS.put(nativeScreen, new WeakReference<>(result));
    }
    return result;
  }

  static Object field(Object object, String... names) {
    for (Class<?> type = object.getClass(); type != null; type = type.getSuperclass())
      for (String name : names)
        try {
          Field f = type.getDeclaredField(name);
          f.setAccessible(true);
          return f.get(object);
        } catch (NoSuchFieldException absent) {
          // Try the next MCP/SRG name or superclass.
        } catch (IllegalAccessException error) {
          throw new IllegalStateException(error);
        }
    return null;
  }

  static Object call(Object object, String name, Class<?>[] types, Object... args) {
    for (Class<?> type = object.getClass(); type != null; type = type.getSuperclass())
      try {
        Method m = type.getDeclaredMethod(name, types);
        m.setAccessible(true);
        return invoke(m, object, args);
      } catch (NoSuchMethodException absent) {
        // Stable OptiFine method names; search inherited methods as well.
      }
    throw new IllegalStateException("Missing OptiFine method: " + name);
  }

  static Object invoke(Method method, Object object, Object... args) {
    try {
      return method.invoke(object, args);
    } catch (InvocationTargetException error) {
      throw new IllegalStateException("OptiFine menu action failed", error.getCause());
    } catch (ReflectiveOperationException error) {
      throw new IllegalStateException(error);
    }
  }

  static void action(GuiScreen screen, GuiButton button, int delta) {
    if (delta < 0 && screen.getClass().getName().startsWith(PREFIX + "shaders."))
      call(screen, "actionPerformedRightClick", new Class<?>[] {GuiButton.class}, button);
    else invoke(ACTION, screen, button);
  }

  static void selectPack(Object list, int index) {
    invoke(PACK_CLICK, list, index, false, 0, 0);
  }

  static GameSettings.Options option(GuiButton button) {
    if (button instanceof GuiOptionButton) return ((GuiOptionButton) button).returnEnumOptions();
    if (button instanceof GuiOptionSlider)
      return ReflectionHelper.getPrivateValue(
          GuiOptionSlider.class, (GuiOptionSlider) button, "options", "field_146133_q");
    return null;
  }
}
