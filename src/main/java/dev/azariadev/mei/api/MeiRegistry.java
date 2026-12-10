package dev.azariadev.mei.api;

import dev.azariadev.mei.info.InfoCategory;
import dev.azariadev.mei.info.InfoEntry;
import net.minecraft.world.item.ItemStack;

public interface MeiRegistry {
  /**
   * Adds a category. Each category is a different tab in MEI's info panel.
   */
  void addInfoCategory (InfoCategory category);

  /**
   * Adds a workstation associated to the category given. In MEI's info panel,
   * that workstation will be shown in a horizontal bar below.
   */
  void addInfoWorkstation (InfoCategory category, ItemStack workstation);

  /**
   * Adds an info entry to MEI.
   */
  void addInfoEntry (InfoEntry entry);

  /**
   * Computes additional info. This should be called after all available data
   * has been added to the registry.
   */
  void bake ();
}
