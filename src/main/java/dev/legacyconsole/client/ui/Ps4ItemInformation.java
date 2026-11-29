package dev.legacyconsole.client.ui;

import dev.legacyconsole.client.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** 1.17.1 SelectedLabel timing, fade and viewport rules over the native 1.11 renderer. */
public final class Ps4ItemInformation {
  private ItemStack previous = ItemStack.EMPTY;
  private int slot = -1, remaining;
  private List<String> selected = Collections.emptyList();

  public void tick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.END) return;
    Minecraft mc = Minecraft.getMinecraft();
    if (mc.player == null) {
      previous = ItemStack.EMPTY;
      slot = -1;
      remaining = 0;
      selected = Collections.emptyList();
      return;
    }
    if (mc.isGamePaused()) return;
    ItemStack stack = mc.player.getHeldItemMainhand();
    int index = mc.player.inventory.currentItem;
    if (Ps4SelectedItem.changed(index, slot, stack, previous)) {
      slot = index;
      previous = stack.copy();
      remaining = stack.isEmpty() ? 0 : Ps4InformationLayout.SELECTED_TICKS;
      selected = Ps4HotbarTooltip.lines(stack, mc.player);
    } else if (remaining > 0) remaining--;
  }

  public void hotbar(float partial) {
    Minecraft mc = Minecraft.getMinecraft();
    if (!ClientConfig.consoleHud
        || mc.player == null
        || mc.currentScreen != null
        || mc.gameSettings.hideGUI
        || !mc.gameSettings.heldItemTooltips
        || remaining <= 0
        || selected.isEmpty()) return;
    ScaledResolution res = new ScaledResolution(mc);
    int width = res.getScaledWidth(), height = res.getScaledHeight();
    float base = Math.min(width / 1920f, height / 1080f), bottom;
    if (LceHudRenderer.supported(mc)) {
      LceHudLayout hud = LceHudRenderer.layout(res);
      bottom =
          hud.rootY + (mc.playerController.shouldDrawHUD() ? -16 : 11) * hud.factor + 9 * base * 3;
    } else
      bottom =
          height
              - (mc.playerController.shouldDrawHUD() ? 59 : 45)
              - 20
              - ClientConfig.hudLift
              + 9 * base * 3;
    int textWidth = selected.stream().mapToInt(mc.fontRendererObj::getStringWidth).max().orElse(1);
    float clearance =
        LceHudRenderer.supported(mc)
            ? Ps4InformationLayout.crosshairClearance(mc.displayHeight, ClientConfig.hudSize)
            : 24;
    Ps4InformationLayout.Hotbar layout =
        Ps4InformationLayout.hotbar(
            width,
            height,
            bottom,
            Ps4InformationLayout.selectedScale(width, height),
            textWidth,
            selected.size(),
            clearance);
    float left = remaining - partial, alpha = 1;
    if (left < Ps4InformationLayout.FADE_TICKS) {
      float[] fade = Ps4Information.DATA.selected_fade;
      int frame =
          Math.min(
              fade.length - 1,
              Math.max(0, (int) ((1 - left / Ps4InformationLayout.FADE_TICKS) * fade.length)));
      alpha = fade[frame];
    }
    if (alpha <= .01) return;
    GlStateManager.pushMatrix();
    GlStateManager.translate(width / 2f, layout.y(), 0);
    GlStateManager.scale(layout.scale(), layout.scale(), 1);
    int color = ((int) (alpha * 255) << 24) | 0xffffff;
    for (int i = 0; i < selected.size(); i++)
      mc.fontRendererObj.drawStringWithShadow(
          selected.get(i), -mc.fontRendererObj.getStringWidth(selected.get(i)) / 2f, i * 10, color);
    GlStateManager.popMatrix();
  }
}
