package dev.legacyconsole.client.input;

import dev.legacyconsole.client.ClientConfig;
import java.util.Locale;

/** LCE button-position semantics: A/B/X/Y or Cross/Circle/Square/Triangle. */
public final class ControllerGlyphs {
  public enum Style {
    PLAYSTATION_4("PlayStation 4", "ps4"),
    PLAYSTATION_3("PlayStation 3", "ps3"),
    XBOX_360("Xbox 360", "xbox360"),
    XBOX_ONE("Xbox One", "xboxone");
    public final String label, folder;
    Style(String label, String folder) { this.label = label; this.folder = folder; }
  }

  private ControllerGlyphs() {}

  public static Style detect(String name) {
    String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
    if (n.contains("360") || n.contains("xinput")) return Style.XBOX_360;
    if (n.contains("xbox") || n.contains("x-box") || n.contains("x box")) return Style.XBOX_ONE;
    if (n.contains("playstation 3") || n.contains("playstation(r)3") || n.contains("ps3")
        || n.contains("dualshock 3") || n.contains("sixaxis")) return Style.PLAYSTATION_3;
    return Style.PLAYSTATION_4;
  }

  public static Style current() {
    int selected = ClientConfig.glyphStyle;
    return selected > 0 && selected <= Style.values().length
        ? Style.values()[selected - 1] : detect(ControllerInput.INSTANCE.state.name);
  }

  public static String optionLabel() {
    return ClientConfig.glyphStyle == 0 ? "Automatic (" + current().label + ")" : current().label;
  }
}
