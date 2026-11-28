package dev.legacyconsole.client;

import static org.junit.Assert.*;

import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import org.junit.BeforeClass;
import org.junit.Test;

public class LceActionPromptsTest {
  @BeforeClass public static void bootstrap() { Bootstrap.register(); }

  @Test public void containersSayOpenAndWorkstationsSayUse() {
    for (net.minecraft.block.Block block : new net.minecraft.block.Block[] {
        Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.ENDER_CHEST, Blocks.WHITE_SHULKER_BOX})
      assertEquals("Open", LceActionPrompts.blockUse(block, false, false, false));
    for (net.minecraft.block.Block block : new net.minecraft.block.Block[] {
        Blocks.CRAFTING_TABLE, Blocks.FURNACE, Blocks.LIT_FURNACE, Blocks.ANVIL,
        Blocks.ENCHANTING_TABLE, Blocks.BREWING_STAND, Blocks.DISPENSER,
        Blocks.DROPPER, Blocks.HOPPER, Blocks.BEACON, Blocks.OAK_DOOR,
        Blocks.TRAPDOOR, Blocks.OAK_FENCE_GATE, Blocks.STANDING_SIGN})
      assertEquals("Use", LceActionPrompts.blockUse(block, false, false, false));
  }

  @Test public void specialBlocksKeepTheirSourceLabelsAndConditions() {
    assertEquals("Change Pitch", LceActionPrompts.blockUse(Blocks.NOTEBLOCK, false, false, false));
    assertEquals("Sleep", LceActionPrompts.blockUse(Blocks.BED, false, false, false));
    assertEquals("Eat", LceActionPrompts.blockUse(Blocks.CAKE, false, true, false));
    assertNull(LceActionPrompts.blockUse(Blocks.CAKE, false, false, false));
    assertNull(LceActionPrompts.blockUse(Blocks.CAKE, true, true, false));
    assertEquals("Eject", LceActionPrompts.blockUse(Blocks.JUKEBOX, false, false, true));
    assertNull(LceActionPrompts.blockUse(Blocks.JUKEBOX, false, false, false));
    assertNull(LceActionPrompts.blockUse(Blocks.STONE, false, false, false));
    assertNull(LceActionPrompts.blockUse(Blocks.IRON_DOOR, false, false, false));
    assertNull(LceActionPrompts.blockUse(Blocks.IRON_TRAPDOOR, false, false, false));
  }

  @Test public void fishingAndCombatLabelsAreOriginalResourceStrings() {
    assertEquals("Use", LceActionPrompts.label("USE"));
    assertEquals("Mine", LceActionPrompts.label("MINE"));
    assertEquals("Draw", LceActionPrompts.label("DRAW_BOW"));
    assertEquals("Release", LceActionPrompts.label("RELEASE_BOW"));
    assertEquals("Trade", LceActionPrompts.label("TRADE"));
  }
}
