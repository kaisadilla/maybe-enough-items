package dev.azariadev.mei.plugins.vanilla.comparisons;

import dev.azariadev.mei.api.info.IndexComparison;
import dev.azariadev.mei.api.info.ItemStackResource;

public class ItemIndexComparison implements IndexComparison {
  @Override
  public boolean areEqual (ItemStackResource a, ItemStackResource b) {
    return a.item() == b.item();
  }

  @Override
  public int getHash (ItemStackResource self) {
    return self.item() == null ? 0 : System.identityHashCode(self.item());
  }
}
