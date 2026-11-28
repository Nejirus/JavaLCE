package dev.legacyconsole.client;

/** 0x9b6890 passes 0x10/0x1f; 0xa21bd0 divides the value by native 31.0. */
public final class Ps4GuiItemOpacity {
  public static final float UNAVAILABLE=16f/31f;
  private static float opacity=1;
  private Ps4GuiItemOpacity() {}
  public static float value(){return opacity;}
  public static float push(float value){float previous=opacity;opacity=value;return previous;}
  public static void pop(float previous){opacity=previous;com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1,1,1,1);}
}
