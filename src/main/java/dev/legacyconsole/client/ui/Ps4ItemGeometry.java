package dev.legacyconsole.client.ui;

/** mcps4 FJ_SlotList_Slot::addSlot (0x83b9b0), separate from its highlight. */
public final class Ps4ItemGeometry {
  private static final float CREATIVE_CELL_WIDTH = 50 * 16.199966430664062f / 10;

  private Ps4ItemGeometry() {}

  /** Native holders have a 20-unit bitmap and a rounded, one-unit bevel. */
  public static float[] viewport(float x, float y, float width, float height, float sceneScale) {
    float border = Math.round(width / sceneScale / 20f) * sceneScale;
    return new float[] {x + border, y + border, width - 2 * border, height - 2 * border};
  }

  /** 0x83bb90 attaches the original, unscaled 24-unit warning to the slot's parent. */
  public static float[] warning(float x, float y, float width, float height, float sceneScale) {
    float[] inset = viewport(x, y, width, height, sceneScale);
    return new float[] {inset[0], inset[1], 24 * sceneScale, 24 * sceneScale};
  }

  /** skinHDInGame's iggy_pointerIcon placeholder, independent of CursorImage. */
  public static float[] carried(float pointerX, float pointerY, float sceneScale) {
    return new float[] {
      pointerX - 31 * sceneScale,
      pointerY - 31 * sceneScale,
      65 * 1.107696533203125f * sceneScale,
      59 * 1.2203369140625f * sceneScale
    };
  }

  /** CreativeMenu1080's ten-column list: 50 * 16.199966430664062 source units. */
  public static float[] creativeCarried(float pointerX, float pointerY, float holderSize) {
    return carried(pointerX, pointerY, holderSize / CREATIVE_CELL_WIDTH);
  }

  /** Original containerList/hotbarList cells, followed by 0x83b9b0's rounded bevel. */
  public static float[] creativeViewport(float x, float y, float holderSize, boolean hotbar) {
    float scale = holderSize / CREATIVE_CELL_WIDTH;
    float width = hotbar ? 50 * 14.58001708984375f / 9 : CREATIVE_CELL_WIDTH;
    float height = hotbar ? 50 * 1.6199951171875f : 50 * 8.100021362304688f / 5;
    return viewport(x, y, width * scale, height * scale, scale);
  }

  /** Match the other PS4 menus' 1920x1080 reference space before the user's zoom. */
  public static float creativeReferenceScale(int width, int height, float holderSize) {
    return CREATIVE_CELL_WIDTH / holderSize * Math.min(width / 1920f, height / 1080f);
  }
}
