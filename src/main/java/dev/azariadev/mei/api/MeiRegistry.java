package dev.azariadev.mei.api;

import dev.azariadev.mei.api.info.IndexComparison;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.types.LookupMode;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jspecify.annotations.Nullable;

import java.util.List;

public interface MeiRegistry {
  /**
   * Returns all categories registered in the registry.
   */
  List<InfoCategory> categories ();

  /**
   * Returns all index comparisons registered.
   */
  List<IndexComparison> indexComparisons ();

  /**
   * Converts the ingredient given into a MeiIngredient, using registered
   * converters.
   */
  @Nullable MeiResource convert (Ingredient ingredient);

  /**
   * Returns all entries related to the item stack given.
   * @param item The item stack to use as a reference.
   * @param mode The manner in which entries will be selected.
   */
  List<InfoEntry> getEntriesForItem (ItemStack item, LookupMode mode);

  /**
   * Returns all entries that belong to the category given.
   */
  List<InfoEntry> getEntriesForCategory (InfoCategory category);

  /**
   * Returns all items registered as workstations for the info category given.
   */
  List<ItemStack> getWorkstations (InfoCategory category);
}
