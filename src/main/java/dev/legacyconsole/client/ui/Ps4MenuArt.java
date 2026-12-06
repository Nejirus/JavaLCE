package dev.legacyconsole.client.ui;

import com.google.gson.Gson;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import dev.legacyconsole.port.Gui;
import dev.legacyconsole.port.GuiButton;
import dev.legacyconsole.port.GlStateManager;
import dev.legacyconsole.port.FontCompat;

/** The 1.95 FUI menu display lists and nine-grid skins, reloaded with the active pack. */
public final class Ps4MenuArt implements ResourceManagerReloadListener {
  private static final ResourceLocation MANIFEST = new ResourceLocation("legacyconsole", "ps4_pack_menus.json");
  private static final Data DEFAULT;
  private static Data data;
  static {
    try (InputStream in = Ps4MenuArt.class.getResourceAsStream("/assets/legacyconsole/ps4_pack_menus.json")) {
      DEFAULT = read(in);
      data = DEFAULT;
    } catch (IOException error) { throw new ExceptionInInitializerError(error); }
  }

  static final class Data {
    Map<String, Widget> widgets;
    Map<String, Scene> scenes;
    Timer loading_timer;
  }
  static final class Timer { int fps; float[][][] frames; }
  static final class Widget {
    float[] size, grid, matrix;
    String texture;
    List<Piece> pieces;
  }
  static final class Piece {
    float[] rect;
    String texture;
    Long color;
  }
  static final class Node {
    String widget;
    float[] matrix;
  }
  static final class Control { float[] matrix; String symbol; }
  static final class Scene {
    float[] root, bounds;
    Map<String, List<Node>> groups;
    Map<String, Control> controls;
    List<Node> background;
  }
  final Scene scene;
  final float x, y, scale;

  public Ps4MenuArt() { scene = null; x = y = 0; scale = 1; }

  Ps4MenuArt(String name, int width, int height) {
    this(name,width,height,dev.legacyconsole.client.ClientConfig.consoleUiSize);
  }

  Ps4MenuArt(String name, int width, int height, int size) {
    this(name,width,height,size,height);
  }

  Ps4MenuArt(String name, int width, int height, int size, float safeBottom) {
    scene = data.scenes.get(name + "1080");
    if (scene == null) throw new IllegalArgumentException("Missing PS4 scene " + name);
    Ps4UiScale.Layout layout = Ps4UiScale.scene(width, height,
        size, 0, 0,
        scene.bounds[0], scene.bounds[1], scene.bounds[2], scene.bounds[3]);
    float unit=layout.scale();
    if(scene.bounds[3]>540 && layout.y()+scene.bounds[3]*unit>safeBottom)
      unit=Math.min(unit,(safeBottom-height/2f)/(scene.bounds[3]-540));
    scale=unit;
    x=(width-1920*unit)/2; y=(height-1080*unit)/2;
  }

  private static Data read(InputStream stream) throws IOException {
    if (stream == null) throw new IOException("Missing PS4 menu manifest");
    return new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), Data.class);
  }

  @Override public void onResourceManagerReload(ResourceManager resources) {
    data = DEFAULT;
    try (InputStream in = resources.getResource(MANIFEST).getInputStream()) {
      Data loaded = read(in);
      if (loaded != null && loaded.widgets != null && loaded.scenes != null) {
        // Older/custom console packs may omit a scene introduced by a newer mod.
        Map<String,Widget> widgets=new HashMap<>(DEFAULT.widgets);widgets.putAll(loaded.widgets);
        Map<String,Scene> scenes=new HashMap<>(DEFAULT.scenes);scenes.putAll(loaded.scenes);
        loaded.widgets=widgets;loaded.scenes=scenes;
        if(loaded.loading_timer==null)loaded.loading_timer=DEFAULT.loading_timer;
        data = loaded;
      }
    } catch (IOException error) {
      org.apache.logging.log4j.LogManager.getLogger(Ps4MenuArt.class).warn("Cannot reload PS4 menu display lists", error);
    }

  }

  static Timer loadingTimer() { return data.loading_timer; }

  private static ResourceLocation menuTexture(String name) {
    return new ResourceLocation("legacyconsole","textures/ps4/menus/"+name+".png");
  }

  float px(float source) { return x + source * scale; }
  float py(float source) { return y + source * scale; }
  float rootX() { return px(scene.root[0]); }
  float rootY() { return py(scene.root[1]); }

  float[] control(String name, float width, float height) {
    float[] m = scene.controls.get(name).matrix;
    return new float[] {px(scene.root[0] + m[4]), py(scene.root[1] + m[5]),
        width * m[0] * scale, height * m[3] * scale};
  }

  <T extends GuiButton> T place(T button, String name, float width, float height) {
    float[] r = control(name, width, height);
    if(button instanceof ConsoleButton console)console.textScale=3*scale;
    return LceWidgets.place(button, r[0], r[1], r[2], r[3]);
  }

  void background() { drawNodes(scene.background); }

  private void drawNodes(List<Node> nodes) {
    for (Node node : nodes) {
      Widget widget = data.widgets.get(node.widget);
      float[] m = node.matrix;
      draw(widget, px(m[4]), py(m[5]), widget.size[0]*m[0]*scale, widget.size[1]*m[3]*scale, scale);
    }
  }

  void group(String name) {
    List<Node> nodes = scene.groups.get(name);
    if (nodes == null) throw new IllegalArgumentException("Missing PS4 menu group " + name);
    drawNodes(nodes);
  }

  void groupExcept(String name,String suffix) {
    List<Node> nodes=new ArrayList<>();
    for(Node node:scene.groups.get(name))if(!node.widget.endsWith(":"+suffix))nodes.add(node);
    drawNodes(nodes);
  }

  void widget(String name, float sourceX, float sourceY, float width, float height) {
    draw(data.widgets.get(name), px(sourceX), py(sourceY), width*scale, height*scale, scale);
  }

  /** Preserve native pack bitmap dimensions, including Plastic's 126-wide right tab. */
  void widget(String name,float sourceX,float sourceY) {
    Widget widget=data.widgets.get(name);
    widget(name,sourceX,sourceY,widget.size[0],widget.size[1]);
  }

  static void widgetAt(String name, float x, float y, float width, float height) {
    widgetAt(name,x,y,width,height,1f/3);
  }

  static boolean hasWidget(String name) { return data.widgets.containsKey(name); }

  static void widgetAt(String name, float x, float y, float width, float height, float unit) {
    Widget widget = data.widgets.get(name);
    if (widget == null) throw new IllegalArgumentException("Missing PS4 widget " + name);
    draw(widget, x, y, width, height, unit);
  }

  private static void draw(Widget widget, float x, float y, float width, float height, float unit) {
    if (widget.matrix != null) {
      float[] m = widget.matrix;
      x += m[4]*width/widget.size[0]; y += m[5]*height/widget.size[1];
      width *= m[0]; height *= m[3];
    }
    if (widget.texture != null) {
      ConsoleTheme.spriteAt("ps4/menus/"+widget.texture, x, y, width, height);
      return;
    }
    if (widget.pieces == null) return;
    float[] xs = null, ys = null;
    if (widget.grid != null) {
      // Nine-grid edge widths are source pixels. The scene transform scales them once.
      float[] g = widget.grid;
      xs = gridCuts(width,g[0]*unit,(widget.size[0]-g[1])*unit);
      ys = gridCuts(height,g[2]*unit,(widget.size[1]-g[3])*unit);
    }
    for (int i=0;i<widget.pieces.size();i++) {
      Piece piece = widget.pieces.get(i);
      float[] r = piece.rect;
      float left = xs == null ? x+r[0]*width/widget.size[0] : x+xs[i%3];
      float top = ys == null ? y+r[1]*height/widget.size[1] : y+ys[i/3];
      float w = xs == null ? r[2]*width/widget.size[0] : xs[i%3+1]-xs[i%3];
      float h = ys == null ? r[3]*height/widget.size[1] : ys[i/3+1]-ys[i/3];
      if (piece.color != null) Gui.drawRect(Math.round(left), Math.round(top),
          Math.round(left+w), Math.round(top+h), piece.color.intValue());
      else ConsoleTheme.spriteAt("ps4/menus/"+piece.texture, left, top, w, h);
    }
  }

  static float[] gridCuts(float extent,float before,float after) {
    float factor=Math.min(1,extent/(before+after));
    return new float[]{0,before*factor,extent-after*factor,extent};
  }

  static void backdrop(int width, int height) {
    if (Minecraft.getInstance().level == null) ConsoleTheme.background(width, height);
    Widget widget = data.widgets.get("skinHDGraphics:MenuBackground720");
    float mx=widget.matrix==null?1:widget.matrix[0];
    float my=widget.matrix==null?1:widget.matrix[3];
    draw(widget, 0, 0, width/mx, height/my, width/1920f);
  }

  void label(String text, float sourceX, float sourceY, float sourceWidth, String role, int fallback) {
    float fontScale = scale*3;
    GlStateManager.pushMatrix();
    GlStateManager.translate(px(sourceX), py(sourceY), 0);
    GlStateManager.scale(fontScale, fontScale, 1);
    ConsoleTheme.rawText(ConsoleTheme.fit(text, Math.round(sourceWidth/3)), 0, 0,
        ConsolePackPalette.color(role, fallback));
    GlStateManager.popMatrix();
  }

  void centeredLabel(String text,float sourceX,float sourceY,float width,float height,String role,int fallback) {
    FontCompat font=FontCompat.get();
    label(text,sourceX+(width-font.getStringWidth(text)*3)/2,
        sourceY+(height-font.FONT_HEIGHT*3)/2,width,role,fallback);
  }

  void listButton(float[] r, boolean selected) {
    widgetAt("skinHDGraphics:ListButton_Norm", r[0], r[1], r[2], r[3]);
    if (selected) widgetAt("skinHDGraphics:ListButton_Over", r[0], r[1], r[2], r[3]);
  }
}
