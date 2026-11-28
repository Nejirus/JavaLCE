package dev.legacyconsole.client.ui;

/** FJ_MessageBox::adjustLayout 0x8277e0, single-button branch. Values are source FUI units. */
public final class Ps4MessageBoxLayout {
  private Ps4MessageBoxLayout() {}
  public record Flow(float delta,float shift) {}
  public static Flow reflow(float contentY,float contentHeight,float buttonY,float buttonHeight) {
    float delta=round(contentY+contentHeight-buttonY+buttonHeight*.5f);
    return new Flow(delta,-round(delta*.5f));
  }
  // 0x3c0ea0 rounds negative half values toward positive infinity as well.
  private static float round(float n){return Math.round(n);}
}
