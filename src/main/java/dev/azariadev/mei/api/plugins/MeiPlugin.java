package dev.azariadev.mei.api.plugins;

import dev.azariadev.mei.api.MeiWritableRegistry;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.registry.MeiIngredientConverter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;

public interface MeiPlugin {
  /**
   * This function is called during Step 1: register converters. This method is
   * the only method where calls to
   * {@link MeiWritableRegistry#addIngredientConverter(Class, MeiIngredientConverter)}
   * should be done.
   */
  void registerConverters (MeiWritableRegistry registry, RegistryAccess access);

  /**
   * This function is called during Step 2: register information. This method
   * is the only method where calls to
   * {@link MeiWritableRegistry#addInfoEntry(InfoEntry)},
   * {@link MeiWritableRegistry#addInfoCategory(InfoCategory)} and
   * {@link MeiWritableRegistry#addWorkstation(InfoCategory, ItemStack)} should be done.
   * This function receives an access to the very registry that is being built
   * in the 'provider' parameter.
   */
  void register (MeiWritableRegistry registry, RegistryAccess access);
}
