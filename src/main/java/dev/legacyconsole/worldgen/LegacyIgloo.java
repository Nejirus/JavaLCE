package dev.legacyconsole.worldgen;

import java.util.Map;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.*;
import net.minecraft.world.gen.structure.template.*;
import net.minecraft.world.storage.loot.LootTableList;

/** ScatteredFeaturePieces::Igloo, PS4 1.55 0x4cd070 and 0x4cd280. */
public final class LegacyIgloo extends ComponentScatteredFeaturePieces.Igloo {
  private Rotation rotation = Rotation.NONE;
  private boolean basement;

  public LegacyIgloo() {}

  LegacyIgloo(Random random, EnumFacing facing, int x, int z) {
    scatteredFeatureSizeX = 7;
    scatteredFeatureSizeY = 5;
    scatteredFeatureSizeZ = 8;
    setCoordBaseMode(facing);
    rotation = Rotation.values()[new Random(random.nextInt(4)).nextInt(4)];
    basement = random.nextDouble() < .5;
    boundingBox = new StructureBoundingBox(x - 8, 64, z - 8, x + 7, 68, z + 7);
  }

  @Override
  protected void writeStructureToNBT(NBTTagCompound tag) {
    super.writeStructureToNBT(tag);
    tag.setInteger("Ps4Rotation", rotation.ordinal());
    tag.setBoolean("Ps4Basement", basement);
  }

  @Override
  protected void readStructureFromNBT(NBTTagCompound tag, TemplateManager manager) {
    super.readStructureFromNBT(tag, manager);
    rotation = Rotation.values()[Math.floorMod(tag.getInteger("Ps4Rotation"), 4)];
    basement = tag.getBoolean("Ps4Basement");
  }

  @Override
  public boolean addComponentParts(World world, Random random, StructureBoundingBox clip) {
    if (!offsetToAverageGroundLevel(world, clip, -1)) return false;
    BlockPos origin = new BlockPos(boundingBox.minX, boundingBox.minY, boundingBox.minZ);
    PlacementSettings placement = new PlacementSettings().setRotation(rotation)
        .setReplacedBlock(Blocks.STRUCTURE_VOID).setBoundingBox(clip);
    TemplateManager manager = world.getSaveHandler().getStructureTemplateManager();
    Template top = manager.getTemplate(world.getMinecraftServer(), new ResourceLocation("igloo/igloo_top"));
    top.addBlocksToWorldChunk(world, origin, placement);
    if (!basement) {
      world.setBlockState(origin.add(Template.transformedBlockPos(placement, new BlockPos(3, 0, 5))),
          Blocks.SNOW.getDefaultState(), 3);
      return true;
    }
    Template middle = manager.getTemplate(world.getMinecraftServer(), new ResourceLocation("igloo/igloo_middle"));
    Template bottom = manager.getTemplate(world.getMinecraftServer(), new ResourceLocation("igloo/igloo_bottom"));
    int sections = random.nextInt(8) + 4;
    for (int i = 0; i < sections; i++) {
      BlockPos offset = top.calculateConnectedPos(placement, new BlockPos(3, -1 - i * 3, 5),
          placement, new BlockPos(1, 2, 1));
      middle.addBlocksToWorldChunk(world, origin.add(offset), placement);
    }
    BlockPos bottomOrigin = origin.add(top.calculateConnectedPos(placement,
        new BlockPos(3, -1 - sections * 3, 5), placement, new BlockPos(3, 5, 7)));
    bottom.addBlocksToWorldChunk(world, bottomOrigin, placement);
    for (Map.Entry<BlockPos, String> marker : bottom.getDataBlocks(bottomOrigin, placement).entrySet()) {
      if (!marker.getValue().equals("chest")) continue;
      world.setBlockState(marker.getKey(), Blocks.AIR.getDefaultState(), 3);
      TileEntity tile = world.getTileEntity(marker.getKey().down());
      if (tile instanceof TileEntityChest)
        ((TileEntityChest) tile).setLootTable(LootTableList.CHESTS_IGLOO_CHEST, random.nextInt());
    }
    return true;
  }
}
