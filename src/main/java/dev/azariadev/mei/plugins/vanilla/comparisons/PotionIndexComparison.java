package dev.azariadev.mei.plugins.vanilla.comparisons;

import dev.azariadev.mei.api.info.IndexComparison;
import dev.azariadev.mei.api.info.ItemStackResource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import org.jspecify.annotations.Nullable;

public class PotionIndexComparison implements IndexComparison {
  @Override
  public boolean areEqual (ItemStackResource a, ItemStackResource b) {
    if (a.item() != b.item()) return true;
    if (!isPotion(a.item())) return true;

    return getPotion(a) == getPotion(b);
  }

  @Override
  public int getHash (ItemStackResource self) {
    if (!isPotion(self.item())) return 0;

    return System.identityHashCode(getPotion(self));
  }

  private static boolean isPotion (@Nullable Item item) {
    return item != null && (
      item == Items.POTION
      || item == Items.SPLASH_POTION
      || item == Items.LINGERING_POTION
      || item == Items.TIPPED_ARROW
    );
  }

  private static Potion getPotion (ItemStackResource resource) {
    return PotionUtils.getPotion(resource.toVanillaStack());
  }
}
