package dev.azariadev.mei.plugins.vanilla.comparisons;

import dev.azariadev.mei.api.info.IndexComparison;
import dev.azariadev.mei.api.info.ItemStackResource;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.Map;

public class EnchantedBookIndexComparison implements IndexComparison {
  @Override
  public boolean areEqual (ItemStackResource a, ItemStackResource b) {
    if (a.item() != b.item()) return true;
    if (a.item() != Items.ENCHANTED_BOOK) return true;

    return getEnchantments(a).equals(getEnchantments(b));
  }

  @Override
  public int getHash (ItemStackResource self) {
    if (self.item() != Items.ENCHANTED_BOOK) return 0;

    return getEnchantments(self).hashCode();
  }

  private static Map<Enchantment, Integer> getEnchantments (
    ItemStackResource resource
  ) {
    return EnchantmentHelper.getEnchantments(resource.toVanillaStack());
  }
}
