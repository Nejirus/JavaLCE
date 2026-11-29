package dev.legacyconsole.client.ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextFormatting;

/** 1.17.1 PS4 attribute whitelist/formatting over 1.11's native string-tooltip API. */
public final class Ps4HotbarTooltip {
  private Ps4HotbarTooltip() {}

  private static final java.util.UUID ATTACK_DAMAGE =
      net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
          Item.class, null, "ATTACK_DAMAGE_MODIFIER", "field_111210_e");

  public static String attribute(String key, double value, int operation) {
    int id;
    switch (key) {
      case "generic.maxHealth":
        id = 0;
        break;
      case "generic.followRange":
        id = 1;
        break;
      case "generic.knockbackResistance":
        id = 2;
        break;
      case "generic.movementSpeed":
        id = 3;
        break;
      case "generic.attackDamage":
        id = 4;
        break;
      case "horse.jumpStrength":
        id = 5;
        break;
      case "zombie.spawnReinforcements":
        id = 6;
        break;
      case "generic.armor":
        id = 8;
        break;
      default:
        return null;
    }
    if (!Double.isFinite(value)) return null;
    String sign = value > 0 ? "+" : value < 0 ? "-" : "";
    String number =
        operation != 0
            ? (int) Math.abs(value) + "%"
            : new BigDecimal(Math.abs(value)).setScale(1, RoundingMode.HALF_EVEN).toPlainString();
    return (value > 0 ? TextFormatting.BLUE : value < 0 ? TextFormatting.RED : TextFormatting.WHITE)
        + sign
        + number
        + " "
        + I18n.format("attribute.name." + key);
  }

  public static List<String> lines(ItemStack stack, EntityPlayer player) {
    if (stack.isEmpty()) return Collections.emptyList();
    int flags = stack.hasTagCompound() ? stack.getTagCompound().getInteger("HideFlags") : 0;
    ItemStack hidden = stack.copy();
    NBTTagCompound tag = hidden.hasTagCompound() ? hidden.getTagCompound() : new NBTTagCompound();
    tag.setInteger("HideFlags", flags | 2);
    hidden.setTagCompound(tag);
    List<String> safe = hidden.getTooltip(player, false),
        nativeLines = player == null ? safe : stack.getTooltip(player, false);
    int insertion = 0;
    while (insertion < safe.size()
        && insertion < nativeLines.size()
        && safe.get(insertion).equals(nativeLines.get(insertion))) insertion++;
    List<String> attributes = new ArrayList<>();
    if ((flags & 2) == 0)
      for (EntityEquipmentSlot slot : EntityEquipmentSlot.values())
        for (Map.Entry<String, AttributeModifier> entry :
            stack.getAttributeModifiers(slot).entries()) {
          AttributeModifier modifier = entry.getValue();
          double amount = modifier.getAmount();
          // This is ItemStack::getTooltip's actual base-damage/enchantment adjustment.
          if (player != null && modifier.getID().equals(ATTACK_DAMAGE))
            amount +=
                player.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getBaseValue()
                    + EnchantmentHelper.getModifierForCreature(
                        stack, EnumCreatureAttribute.UNDEFINED);
          if (modifier.getOperation() != 0) amount *= 100;
          String line = attribute(entry.getKey(), amount, modifier.getOperation());
          if (line != null) attributes.add(line);
        }
    List<String> all = new ArrayList<>(safe);
    all.addAll(Math.min(insertion, all.size()), attributes);
    List<String> result = new ArrayList<>();
    for (String line : all) {
      String plain = TextFormatting.getTextWithoutFormattingCodes(line);
      if (plain != null && !plain.trim().isEmpty()) result.add(line);
    }
    // 1.11 applies tooltip colors in GuiScreen, outside ItemStack.getTooltip.
    // Recreate the styles supplied by 1.17's tooltip Components before drawing.
    for (int i = 0; i < result.size(); i++)
      result.set(i, (i == 0 ? stack.getRarity().rarityColor : TextFormatting.GRAY) + result.get(i));
    if (result.size() >= Ps4InformationLayout.MAX_SELECTED_LINES) {
      result.subList(4, result.size()).clear();
      result.add("...");
    }
    return Collections.unmodifiableList(result);
  }
}
