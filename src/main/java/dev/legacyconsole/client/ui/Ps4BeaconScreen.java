package dev.legacyconsole.client.ui;

import io.netty.buffer.Unpooled;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.CPacketCustomPayload;
import net.minecraft.potion.Potion;

/** UIScene_BeaconMenu: native tiers, selection transitions and FUI button states. */
public final class Ps4BeaconScreen extends Ps4ContainerScreen {
  private final IInventory beacon;
  // 0x0005a320 populates 0x01409c90 from the registered effect objects, in this order.
  private static final Potion[] PRIMARY = {
    MobEffects.SPEED,
    MobEffects.HASTE,
    MobEffects.RESISTANCE,
    MobEffects.JUMP_BOOST,
    MobEffects.STRENGTH
  };
  private static final String[] ICONS = {
    "Speed", "Haste", "Resistance", "Jump_Boost", "Strength", "Regeneration"
  };
  // UIScene_BeaconMenu::_customDrawSlotControl, 0x00a0ef50, cases 0..3.
  // The original four PS4 payment icons, in authored order.
  private static final Item[] PAYMENT = {
    Items.EMERALD, Items.DIAMOND, Items.GOLD_INGOT, Items.IRON_INGOT
  };
  private Potion primary, secondary;
  private int initialPrimary = -1, initialSecondary = -1;
  private boolean initialized;
  private boolean edited;

  public Ps4BeaconScreen(GuiContainer original) {
    super(original, "BeaconMenu");
    beacon = inventorySlots.getSlot(0).inventory;
  }

  @Override
  protected void layoutControls() {
    place(0, "ActivatorSlot");
    for (int i = 0; i < 5; i++) buttonList.add(new EffectButton(i, "Primary_Slot_0" + (i + 1)));
    buttonList.add(new EffectButton(5, "Secondary_Slot_01"));
    buttonList.add(new EffectButton(6, "Secondary_Slot_02"));
    buttonList.add(new EffectButton(7, "ConfirmButton"));
    navigationSlot(0x3a, 0);
    for (GuiButton button : buttonList)
      navigationButton(0x3b + button.id, ((EffectButton) button).bounds);
  }

  @Override
  protected boolean secondaryVisible() {
    return primary != null;
  }

  private static int id(Potion effect) {
    return effect == null ? 0 : Potion.getIdFromPotion(effect);
  }

  @Override
  public void updateScreen() {
    int serverPrimary =
        Potion.getPotionById(beacon.getField(1)) == null
            ? -1
            : id(Potion.getPotionById(beacon.getField(1)));
    int serverSecondary =
        Potion.getPotionById(beacon.getField(2)) == null
            ? -1
            : id(Potion.getPotionById(beacon.getField(2)));
    if (!initialized
        || !edited && (initialPrimary != serverPrimary || initialSecondary != serverSecondary)) {
      initialized = true;
      primary = Potion.getPotionById(beacon.getField(1));
      secondary = Potion.getPotionById(beacon.getField(2));
      initialPrimary = primary == null ? -1 : id(primary);
      initialSecondary = secondary == null ? -1 : id(secondary);
    }
    for (GuiButton b : buttonList) {
      if (b.id < 5) b.enabled = beacon.getField(0) > (b.id < 2 ? 0 : b.id < 4 ? 1 : 2);
      else if (b.id < 7) {
        b.enabled = beacon.getField(0) > 3;
        b.visible = b.id != 6 || primary != null;
      } else
        b.enabled =
            inventorySlots.getSlot(0).getHasStack()
                && (initialPrimary != (primary == null ? -1 : id(primary))
                    || initialSecondary != (secondary == null ? -1 : id(secondary)));
    }
  }

  @Override
  protected void actionPerformed(GuiButton button) {
    updateScreen();
    if (!button.enabled) return;
    edited = true;
    if (button.id < 5) {
      // 0x00a0f9d0: an active level-II secondary follows a newly selected primary.
      boolean follows = secondary == primary && primary != null;
      primary = PRIMARY[button.id];
      if (follows) secondary = primary;
    } else if (button.id == 5) secondary = MobEffects.REGENERATION;
    else if (button.id == 6) secondary = primary;
    else {
      PacketBuffer packet = new PacketBuffer(Unpooled.buffer());
      packet.writeInt(id(primary));
      packet.writeInt(id(secondary));
      mc.player.connection.sendPacket(new CPacketCustomPayload("MC|Beacon", packet));
      mc.player.closeScreen();
    }
  }

  @Override
  protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
    updateScreen();
    art.backgrounds();
    art.insetLabel(Ps4UiArt.text("b3c82373"), "PrimaryPowerLabel", "FJ_SquareRecessedPanel");
    art.insetLabel(Ps4UiArt.text("7b8c1d5d"), "SecondaryPowerLabel", "FJ_SquareRecessedPanel");
    for (int i = 0; i < PAYMENT.length; i++)
      art.item(new ItemStack(PAYMENT[i]), art.cell("ActivatorList", i, 0, PAYMENT.length, 1));
    drawHolders(mx, my);
  }

  @Override
  public void drawScreen(int mx, int my, float partial) {
    super.drawScreen(mx, my, partial);
    for (GuiButton b : buttonList)
      if (b.visible && ((EffectButton) b).bounds.contains(mx, my)) {
        Potion effect = b.id < 5 ? PRIMARY[b.id] : b.id == 5 ? MobEffects.REGENERATION : primary;
        String text =
            b.id == 7
                ? I18n.format("gui.done")
                : effect == null ? "" : I18n.format(effect.getName()) + (b.id == 6 ? " II" : "");
        if (!text.isEmpty()) drawHoveringText(java.util.Collections.singletonList(text), mx, my);
      }
  }

  private final class EffectButton extends GuiButton {
    final Ps4UiArt.Rect bounds;

    EffectButton(int id, String control) {
      this(id, art.control(control, 66, 66));
    }

    private EffectButton(int id, Ps4UiArt.Rect r) {
      super(id, (int) r.x(), (int) r.y(), (int) Math.ceil(r.w()), (int) Math.ceil(r.h()), "");
      bounds = r;
    }

    @Override
    public void drawButton(net.minecraft.client.Minecraft game, int mx, int my) {
      if (!visible) return;
      hovered = bounds.contains(mx, my);
      boolean selected =
          id < 5
              ? primary == PRIMARY[id]
              : id == 5
                  ? secondary == MobEffects.REGENERATION
                  : id == 6 && primary != null && secondary == primary;
      int frame = Ps4MenuLogic.beaconButtonFrame(enabled, selected, hovered);
      String[] holders = {
        "IconHolderInactive_1x1border",
        "IconHolder_1x1border_Off",
        "IconHolderHighlight_1x1border",
        "IconHolder_1x1border"
      };
      art.image(holders[frame], bounds);
      if (id == 7)
        art.image(
            "Beacon_Button_Tick.png",
            new Ps4UiArt.Rect(
                bounds.x() + 5 * art.scale,
                bounds.y() + 5 * art.scale,
                56 * art.scale,
                56 * art.scale));
      else {
        int icon = id < 6 ? id : 0;
        if (id == 6) for (int i = 0; i < 5; i++) if (primary == PRIMARY[i]) icon = i;
        art.image(
            "Potion_Effect_Icon_" + Ps4BeaconScreen.ICONS[icon] + "_Small",
            new Ps4UiArt.Rect(
                bounds.x() + 6 * art.scale,
                bounds.y() + 6 * art.scale,
                54 * art.scale,
                54 * art.scale));
      }
    }
  }
}
