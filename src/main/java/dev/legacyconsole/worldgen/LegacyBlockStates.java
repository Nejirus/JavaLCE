package dev.legacyconsole.worldgen;

import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;

/** PS4 tile/meta values translated to the older 1.11.2 registry. */
final class LegacyBlockStates {
  private static final Map<Integer, IBlockState> CACHE =
      new java.util.concurrent.ConcurrentHashMap<>();

  static IBlockState decode(int raw) {
    IBlockState state = CACHE.get(raw);
    if (state == null) {
      int id = raw & 65535;
      // The later PS4 registry split natural pumpkin (257) from carved pumpkin
      // (86). Java 1.11.2 has one faced pumpkin block, ID 86. Keep the facing
      // selected by the translated feature; do not register a post-1.11 block.
      if (id == 257) id = 86;
      Block block = Block.getBlockById(id);
      if (block == null || Block.getIdFromBlock(block) != id)
        throw new IllegalArgumentException("Unsupported 1.11.2 PS4 tile: " + raw);
      state = block.getStateFromMeta(raw >>> 16 & 15);
      CACHE.put(raw, state);
    }
    return state;
  }

  static int encode(IBlockState state) {
    Block block = state.getBlock();
    return Block.getIdFromBlock(block) | (block.getMetaFromState(state) << 16);
  }
}
