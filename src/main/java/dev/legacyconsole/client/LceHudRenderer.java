package dev.legacyconsole.client;

import dev.legacyconsole.client.ui.ConsoleTheme;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.*;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** Original HUD bitmaps and Hud.as state/slot layout, rendered by Java's native item renderer. */
public final class LceHudRenderer extends Gui {
  private static final LceHudRenderer DRAW = new LceHudRenderer();
  private static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");
  private final Random random = new Random();
  private int lastHealth = 20, flashUntil, lastHorse = -1, lastHorseHealth, horseFlashUntil;

  /** Keep Java's extra health/hardcore/horse/spectator HUD when LCE has no matching assets. */
  public static boolean supported(Minecraft game) {
    return game.player != null
        && !game.playerController.isSpectator()
        && game.player.getMaxHealth() <= 20
        && game.player.getAbsorptionAmount() <= 20
        && !game.world.getWorldInfo().isHardcoreModeEnabled()
        && (!(game.player.getRidingEntity() instanceof EntityLivingBase)
            || game.player.getRidingEntity() instanceof net.minecraft.entity.passive.AbstractHorse);
  }

  public static LceHudLayout layout(ScaledResolution resolution) {
    return new LceHudLayout(
        resolution.getScaledWidth(),
        resolution.getScaledHeight(),
        Minecraft.getMinecraft().displayHeight,
        resolution.getScaleFactor(),
        ClientConfig.hudLift,
        ClientConfig.hudSize);
  }

  public static void render(ScaledResolution resolution, float partial) {
    DRAW.draw(resolution, partial);
  }

  private void image(String name, float x, float y, float w, float h) {
    ConsoleTheme.spriteAt("lce/hud/" + name.toLowerCase(java.util.Locale.ROOT), x, y, w, h);
  }

  private void icon(String name, float x, float y) {
    image(name, x, y, 13.5f, 13.5f);
  }

  private void draw(ScaledResolution resolution, float partial) {
    Minecraft game = Minecraft.getMinecraft();
    EntityPlayer player = game.player;
    LceHudLayout p = layout(resolution);
    if (!game.gameSettings.showDebugInfo) crosshair(game, resolution);
    float barY = p.rootY + 42;
    GlStateManager.pushMatrix();
    GlStateManager.translate(p.x, p.rootY, 0);
    GlStateManager.scale(p.factor, p.factor, 1);
    GlStateManager.translate(-p.x, -p.rootY, 0);
    GlStateManager.disableDepth();
    image("hotbar_item_back", p.x, barY, LceHudLayout.WIDTH, 33);
    image(
        "hotbar_item_selected",
        p.x + player.inventory.currentItem * 30 - 1.5f,
        barY - 1.5f,
        36,
        36);
    GlStateManager.pushMatrix();
    GlStateManager.translate(p.x, barY, 0);
    GlStateManager.scale(1.5f, 1.5f, 1);
    // Offhand is a 1.9 addition: retain its real Java widget and item, adjacent to LCE's bar.
    ItemStack offhand = player.getHeldItemOffhand();
    int offX = player.getPrimaryHand() == EnumHandSide.RIGHT ? -26 : 192;
    if (!offhand.isEmpty()) {
      game.getTextureManager().bindTexture(WIDGETS);
      GlStateManager.color(1, 1, 1, 1);
      drawTexturedModalRect(offX - 3, -1, offX < 0 ? 24 : 53, 22, 29, 24);
    }
    GlStateManager.enableDepth();
    GlStateManager.enableRescaleNormal();
    RenderHelper.enableGUIStandardItemLighting();
    for (int slot = 0; slot < 9; slot++)
      ConsoleTheme.item(player.inventory.mainInventory.get(slot), slot * 20 + 3, 3);
    if (!offhand.isEmpty()) ConsoleTheme.item(offhand, offX, 3);
    RenderHelper.disableStandardItemLighting();
    GlStateManager.disableRescaleNormal();
    GlStateManager.disableDepth();
    GlStateManager.popMatrix();
    if (game.playerController.shouldDrawHUD()) {
      status(game, p);
      boolean jumping =
          player.getRidingEntity() instanceof net.minecraft.entity.passive.AbstractHorse
              && ((net.minecraft.entity.passive.AbstractHorse) player.getRidingEntity()).canJump();
      if (jumping)
        dev.legacyconsole.client.ui.Ps4Riding.jump(game.player.getHorseJumpPower(), p.x, p.rootY);
      else {
        image("experience_bar_empty", p.x, p.rootY + 30.5f, LceHudLayout.WIDTH, 7.5f);
        ConsoleTheme.croppedSprite(
            "lce/hud/experience_bar_full",
            p.x,
            p.rootY + 30.5f,
            LceHudLayout.WIDTH,
            7.5f,
            0,
            0,
            MathHelper.clamp(player.experience, 0, 1),
            1);
      }
      if (!jumping && player.experienceLevel > 0) {
        String label = Integer.toString(player.experienceLevel);
        // ExpBar is at +30; PlayerLevel is at -37 source px, with a +2 px text inset.
        GlStateManager.pushMatrix();
        GlStateManager.translate(p.x + LceHudLayout.WIDTH / 2, p.rootY + 12.5f, 0);
        GlStateManager.scale(1.5f, 1.5f, 1);
        float x = -game.fontRendererObj.getStringWidth(label) / 2f;
        float y = 0;
        game.fontRendererObj.drawString(label, x + 1, y, 0xff000000, false);
        game.fontRendererObj.drawString(label, x - 1, y, 0xff000000, false);
        game.fontRendererObj.drawString(label, x, y + 1, 0xff000000, false);
        game.fontRendererObj.drawString(label, x, y - 1, 0xff000000, false);
        game.fontRendererObj.drawString(label, x, y, 0xff80ff20, false);
        GlStateManager.popMatrix();
      }
    }
    GlStateManager.enableDepth();
    GlStateManager.color(1, 1, 1, 1);
    GlStateManager.popMatrix();
  }

  private void crosshair(Minecraft game, ScaledResolution resolution) {
    if (game.gameSettings.thirdPersonView != 0) return;
    int index = Math.max(0, Math.min(2, ClientConfig.hudSize));
    boolean hd = game.displayHeight >= 1080;
    float width =
        (hd ? new float[] {44, 68, 102} : new float[] {30, 45, 68})[index] / (hd ? 3f : 2f);
    float cx = resolution.getScaledWidth() / 2f, cy = resolution.getScaledHeight() / 2f;
    GlStateManager.enableBlend();
    GlStateManager.enableAlpha();
    GlStateManager.color(1, 1, 1, 1);
    GlStateManager.tryBlendFuncSeparate(775, 769, 1, 0);
    game.getTextureManager()
        .bindTexture(new ResourceLocation("legacyconsole", "textures/lce/hud/hud_crosshair.png"));
    GlStateManager.pushMatrix();
    GlStateManager.translate(cx - width / 2, cy - width / 2, 0);
    GlStateManager.scale(width / 15, width / 15, 1);
    drawModalRectWithCustomSizedTexture(0, 0, 0, 0, 15, 15, 15, 15);
    GlStateManager.popMatrix();
    // Java 1.11's combat cooldown has no LCE asset; retain its native indicator next to the
    // crosshair.
    if (game.gameSettings.attackIndicator == 1) {
      float cooldown = game.player.getCooledAttackStrength(0);
      boolean ready =
          game.pointedEntity instanceof EntityLivingBase
              && cooldown >= 1
              && game.player.getCooldownPeriod() > 5
              && ((EntityLivingBase) game.pointedEntity).isEntityAlive();
      float factor = LceHudLayout.factor(index);
      game.getTextureManager().bindTexture(new ResourceLocation("textures/gui/icons.png"));
      GlStateManager.pushMatrix();
      GlStateManager.translate(cx - 8 * factor, cy + width / 2, 0);
      GlStateManager.scale(factor, factor, 1);
      if (ready) drawTexturedModalRect(0, 0, 68, 94, 16, 16);
      else if (cooldown < 1) {
        drawTexturedModalRect(0, 0, 36, 94, 16, 4);
        drawTexturedModalRect(0, 0, 52, 94, (int) (cooldown * 17), 4);
      }
      GlStateManager.popMatrix();
    }
    GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
  }

  private void status(Minecraft game, LceHudLayout p) {
    EntityPlayer player = game.player;
    int ticks = game.ingameGUI.getUpdateCounter(), health = MathHelper.ceil(player.getHealth());
    if (health != lastHealth && player.hurtResistantTime > 0) flashUntil = ticks + 20;
    lastHealth = health;
    boolean flash = ticks < flashUntil && (flashUntil - ticks) / 3 % 2 == 1;
    boolean poison = player.isPotionActive(MobEffects.POISON);
    boolean wither = player.isPotionActive(MobEffects.WITHER);
    boolean hunger = player.isPotionActive(MobEffects.HUNGER);
    int food = player.getFoodStats().getFoodLevel(), armor = player.getTotalArmorValue();
    random.setSeed(ticks * 312871L);
    int absorption = MathHelper.ceil(player.getAbsorptionAmount());
    int maxAir = 300;
    int fullAir = MathHelper.ceil((player.getAir() - 2) * 10.0 / maxAir);
    int allAir = MathHelper.ceil(player.getAir() * 10.0 / maxAir);
    boolean showAir = player.isInsideOfMaterial(Material.WATER);
    boolean mounted =
        player.getRidingEntity() instanceof net.minecraft.entity.passive.AbstractHorse;
    for (int i = 0; i < 10; i++) {
      float x = p.x + i * 12, right = p.x + LceHudLayout.WIDTH - 13.5f - i * 12;
      float y = p.rootY + 15;
      if (health <= 4) y += random.nextInt(2) * 1.5f;
      if (player.isPotionActive(MobEffects.REGENERATION) && i == ticks % 25) y -= 3;
      icon("Health_Background" + (flash ? "_Flash" : ""), x, y);
      String part = health >= (i + 1) * 2 ? "Full" : health == i * 2 + 1 ? "Half" : null;
      if (part != null)
        icon(
            "Health_"
                + part
                + (poison ? "_Poison" : wither ? "_Wither" : "")
                + (flash ? "_Flash" : ""),
            x,
            y);
      float foodY = p.rootY + 15;
      if (player.getFoodStats().getSaturationLevel() <= 0 && ticks % (food * 3 + 1) == 0)
        foodY += (random.nextInt(3) - 1) * 1.5f;
      if (!mounted) {
        icon("HUD_Food_Background" + (hunger ? "_Poison" : ""), right, foodY);
        part = food >= (i + 1) * 2 ? "Full" : food == i * 2 + 1 ? "Half" : null;
        if (part != null) icon("HUD_Food_" + part + (hunger ? "_Poison" : ""), right, foodY);
      }
      if (armor > 0)
        icon(
            "HUD_Armour_" + (armor >= (i + 1) * 2 ? "Full" : armor == i * 2 + 1 ? "Half" : "Empty"),
            x,
            p.rootY - (absorption > 0 ? 15 : 0));
      if (i * 2 < absorption) {
        icon("Health_Background", x, p.rootY);
        icon(absorption >= (i + 1) * 2 ? "Health_Full_Absorb" : "Health_Half_Absorb", x, p.rootY);
      }
      if (showAir && i < allAir)
        icon(i < fullAir ? "HUD_Air_Bubble" : "HUD_Air_Pop", right, p.rootY);
    }
    if (player.getRidingEntity() instanceof net.minecraft.entity.passive.AbstractHorse) {
      net.minecraft.entity.passive.AbstractHorse horse =
          (net.minecraft.entity.passive.AbstractHorse) player.getRidingEntity();
      int hp = MathHelper.ceil(horse.getHealth());
      if (horse.getEntityId() != lastHorse) {
        lastHorse = horse.getEntityId();
        horseFlashUntil = 0;
      } else if (hp != lastHorseHealth && horse.hurtResistantTime > 0) horseFlashUntil = ticks + 20;
      lastHorseHealth = hp;
      dev.legacyconsole.client.ui.Ps4Riding.health(
          horse, p.x, p.rootY, ticks < horseFlashUntil && (horseFlashUntil - ticks) / 3 % 2 == 1);
    } else lastHorse = -1;
  }
}
