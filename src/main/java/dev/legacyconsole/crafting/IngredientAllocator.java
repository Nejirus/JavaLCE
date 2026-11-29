package dev.legacyconsole.crafting;

import java.util.ArrayDeque;
import java.util.Arrays;

/** Capacity matching avoids consuming a flexible ingredient needed by a stricter one. */
public final class IngredientAllocator {
  private IngredientAllocator() {}

  public static int[] allocate(boolean[][] matches, int[] quantities) {
    int[] result = partial(matches, quantities);
    for (int slot : result) if (slot < 0) return null;
    return result;
  }

  /** Maximum partial allocation; -1 marks each requirement still missing. */
  public static int[] partial(boolean[][] matches, int[] quantities) {
    int ingredients = matches.length, stacks = quantities.length;
    int source = ingredients + stacks, sink = source + 1, nodes = sink + 1;
    int[][] residual = new int[nodes][nodes];
    for (int i = 0; i < ingredients; i++) {
      if (matches[i].length != stacks)
        throw new IllegalArgumentException("Inconsistent match matrix");
      residual[source][i] = 1;
      for (int j = 0; j < stacks; j++) if (matches[i][j]) residual[i][ingredients + j] = 1;
    }
    for (int j = 0; j < stacks; j++) residual[ingredients + j][sink] = Math.max(0, quantities[j]);
    for (int flow = 0; flow < ingredients; flow++) {
      int[] parent = new int[nodes];
      Arrays.fill(parent, -1);
      parent[source] = source;
      ArrayDeque<Integer> queue = new ArrayDeque<>();
      queue.add(source);
      while (!queue.isEmpty() && parent[sink] == -1) {
        int from = queue.removeFirst();
        for (int to = 0; to < nodes; to++)
          if (residual[from][to] > 0 && parent[to] == -1) {
            parent[to] = from;
            queue.add(to);
          }
      }
      if (parent[sink] == -1) break;
      for (int to = sink; to != source; to = parent[to]) {
        residual[parent[to]][to]--;
        residual[to][parent[to]]++;
      }
    }
    int[] assignment = new int[ingredients];
    for (int i = 0; i < ingredients; i++) {
      assignment[i] = -1;
      for (int j = 0; j < stacks; j++)
        if (residual[ingredients + j][i] > 0) {
          assignment[i] = j;
          break;
        }
    }
    return assignment;
  }
}
